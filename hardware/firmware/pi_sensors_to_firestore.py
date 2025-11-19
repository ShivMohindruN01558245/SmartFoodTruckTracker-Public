#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Pi Sensors ? Firebase Firestore uploader
Reads: GPS HAT (NMEA over serial), VCNL4040 (I2C), VL6180X (I2C)
Pushes samples to Firestore: devices/{DEVICE_ID}/readings/{auto-id}

Author: (you) Arthur Gaudio - n01582002
Date: 2025-10-29
"""

import os
import time
import json
import datetime as dt
from typing import Optional, Dict, Any

# --- Sensor libs (install via requirements.txt) ---
import board
import busio
import digitalio

# VCNL4040
try:
    import adafruit_vcnl4040
except Exception as e:
    adafruit_vcnl4040 = None

# VL6180X
try:
    import adafruit_vl6180x
except Exception as e:
    adafruit_vl6180x = None

# GPS (NMEA)
try:
    import serial
    import pynmea2
except Exception as e:
    serial = None
    pynmea2 = None

# Firebase Admin SDK (server-side)
from google.cloud import firestore
from google.oauth2 import service_account


def env_or_default(key: str, default: str) -> str:
    v = os.environ.get(key)
    return v if v else default


DEVICE_ID = env_or_default("DEVICE_ID", "pi-smart-truck-01")
GOOGLE_APPLICATION_CREDENTIALS = env_or_default(
    "GOOGLE_APPLICATION_CREDENTIALS",
    "./serviceAccountKey.json",
)
FIREBASE_PROJECT_ID = env_or_default("FIREBASE_PROJECT_ID", "")

# GPS serial settings
GPS_SERIAL_PORT = env_or_default(
    "GPS_SERIAL_PORT",
    "/dev/serial0",  # symlink to the right UART on Pi
)
GPS_BAUD = int(env_or_default("GPS_BAUD", "9600"))

# Sample period seconds
SAMPLE_PERIOD = float(env_or_default("SAMPLE_PERIOD", "10.0"))

# Optional: collection name override
COLLECTION_NAME = env_or_default("COLLECTION_NAME", "readings")

# Status LED pin (BCM17 -> physical pin 11)
STATUS_LED_PIN = board.D17


def make_firestore_client() -> firestore.Client:
    # Prefer explicit credentials path; fall back to ADC if set
    if os.path.exists(GOOGLE_APPLICATION_CREDENTIALS):
        creds = service_account.Credentials.from_service_account_file(
            GOOGLE_APPLICATION_CREDENTIALS
        )
        project_id = (
            FIREBASE_PROJECT_ID
            if FIREBASE_PROJECT_ID
            else json.load(open(GOOGLE_APPLICATION_CREDENTIALS))["project_id"]
        )
        return firestore.Client(project=project_id, credentials=creds)
    else:
        # Application Default Credentials (exported outside)
        if not FIREBASE_PROJECT_ID:
            raise RuntimeError(
                "FIREBASE_PROJECT_ID not set and serviceAccountKey.json not found."
            )
        return firestore.Client(project=FIREBASE_PROJECT_ID)


def init_i2c():
    # Default I2C on Pi
    return busio.I2C(board.SCL, board.SDA)


def init_vcnl4040(i2c):
    if adafruit_vcnl4040 is None:
        return None
    try:
        sensor = adafruit_vcnl4040.VCNL4040(i2c)
        return sensor
    except Exception as e:
        print(f"[WARN] VCNL4040 init failed: {e}")
        return None


def init_vl6180x(i2c):
    if adafruit_vl6180x is None:
        return None
    try:
        sensor = adafruit_vl6180x.VL6180X(i2c)
        return sensor
    except Exception as e:
        print(f"[WARN] VL6180X init failed: {e}")
        return None


def init_gps():
    if serial is None or pynmea2 is None:
        return None
    try:
        ser = serial.Serial(GPS_SERIAL_PORT, GPS_BAUD, timeout=1)
        return ser
    except Exception as e:
        print(f"[WARN] GPS serial open failed ({GPS_SERIAL_PORT}): {e}")
        return None


def init_status_led():
    """Initialize status LED; returns a DigitalInOut or None on failure."""
    try:
        led = digitalio.DigitalInOut(STATUS_LED_PIN)
        led.direction = digitalio.Direction.OUTPUT
        led.value = False  # start OFF
        return led
    except Exception as e:
        print(f"[WARN] Status LED init failed: {e}")
        return None


def read_gps_fix(ser) -> Optional[Dict[str, Any]]:
    """Parse NMEA sentences until we get a valid RMC or GGA with a fix, or timeout quickly."""
    if ser is None or pynmea2 is None:
        return None
    start = time.time()
    while time.time() - start < 0.5:  # non-blocking-ish
        try:
            line = ser.readline().decode(errors="ignore").strip()
            if not line.startswith("$"):
                continue
            msg = pynmea2.parse(line)
            if msg.sentence_type in ("RMC", "GGA"):
                # For RMC: status A=active, V=void
                if hasattr(msg, "status") and msg.status != "A":
                    continue
                lat = getattr(msg, "latitude", None)
                lon = getattr(msg, "longitude", None)
                spd = (
                    getattr(msg, "spd_over_grnd", None)
                    if hasattr(msg, "spd_over_grnd")
                    else None
                )
                crs = (
                    getattr(msg, "true_course", None)
                    if hasattr(msg, "true_course")
                    else None
                )
                # Convert to float if present
                if lat and lon:
                    return {
                        "lat": float(lat),
                        "lon": float(lon),
                        "speed_knots": float(spd) if spd is not None else None,
                        "course": float(crs) if crs is not None else None,
                    }
        except Exception:
            # ignore parse errors
            pass
    return None


def read_vcnl4040(sensor) -> Optional[Dict[str, Any]]:
    if sensor is None:
        return None
    try:
        return {
            "proximity": int(sensor.proximity),   # unitless (0-65535)
            "als_lux": float(sensor.lux),         # ambient light (lux)
            "white": int(sensor.white),           # unitless
        }
    except Exception as e:
        print(f"[WARN] VCNL4040 read failed: {e}")
        return None


def read_vl6180x(sensor) -> Optional[Dict[str, Any]]:
    if sensor is None:
        return None
    try:
        rng = int(sensor.range)   # mm
        lux = None
        # Some releases expose .lux, others don't; handle both gracefully
        if hasattr(sensor, "lux"):
            try:
                lux = float(sensor.lux)
            except Exception:
                lux = None
        # Build dict only with available fields
        data = {"range_mm": rng}
        if lux is not None:
            data["als_lux"] = lux
        return data
    except Exception as e:
        print(f"[WARN] VL6180X read failed: {e}")
        return None


def assemble_sample(gps, vcnl, vl) -> Dict[str, Any]:
    sample = {
        "device_id": DEVICE_ID,
        "timestamp": dt.datetime.utcnow().isoformat(timespec="seconds") + "Z",
    }
    if gps:
        sample["gps"] = gps
    if vcnl:
        sample["vcnl4040"] = vcnl
    if vl:
        sample["vl6180x"] = vl
    return sample


def main():
    print("Pi Sensors ? Firestore uploader starting...")
    print(f"DEVICE_ID={DEVICE_ID}")

    led = None
    try:
        db = make_firestore_client()
        print("Firestore client initialized.")

        i2c = init_i2c()
        vcnl = init_vcnl4040(i2c)
        vl = init_vl6180x(i2c)
        ser = init_gps()

        if vcnl:
            print("VCNL4040 OK")
        else:
            print("VCNL4040 not detected (continuing).")

        if vl:
            print("VL6180X OK")
        else:
            print("VL6180X not detected (continuing).")

        if ser:
            print(f"GPS OK on {GPS_SERIAL_PORT}")
        else:
            print("GPS not available (continuing).")

        path = f"devices/{DEVICE_ID}/{COLLECTION_NAME}"
        print(f"Writing samples to: {path}")

        # Initialize status LED and turn it ON while the loop is running
        led = init_status_led()
        if led:
            print("Status LED initialized on GPIO17 (pin 11).")
            led.value = True

        # Basic loop with light backoff on upload errors
        backoff = 1.0
        while True:
            try:
                gps = read_gps_fix(ser)
                vcnl_data = read_vcnl4040(vcnl)
                vl_data = read_vl6180x(vl)

                sample = assemble_sample(gps, vcnl_data, vl_data)
                # Only write if we have at least one sensor reading
                if any(k in sample for k in ("gps", "vcnl4040", "vl6180x")):
                    db.collection("devices").document(DEVICE_ID).collection(
                        COLLECTION_NAME
                    ).add(sample)
                    print(f"[{sample['timestamp']}] Uploaded sample")
                    backoff = 1.0  # reset backoff on success
                else:
                    print(f"[{sample['timestamp']}] No sensor data available")

            except Exception as e:
                print(f"[ERROR] Upload failed: {e}")
                time.sleep(backoff)
                backoff = min(backoff * 2, 60)  # cap at 60s

            time.sleep(SAMPLE_PERIOD)

    finally:
        # Turn LED OFF when exiting (normal or error)
        if led:
            try:
                led.value = False
                led.deinit()
            except Exception:
                pass


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("Exiting...")
