import sys
import time
import select
from datetime import datetime

import warnings
warnings.filterwarnings("ignore", category=FutureWarning, module="google.api_core")

import serial
import adafruit_fingerprint

import firebase_admin
from firebase_admin import credentials, firestore

# ---------- CONFIG ----------
DEVICE_ID = "pi-smart-truck"
KEY_PATH  = "/home/pi/firebase-key.json"   # service account JSON
UART_PORT = "/dev/ttyS0"                   # change if needed

SCAN_SLEEP = 0.5                           # seconds between scans
# -----------------------------

# ---------- Firebase ----------
if not firebase_admin._apps:
    cred = credentials.Certificate(KEY_PATH)
    firebase_admin.initialize_app(cred)
db = firestore.client()


def now_iso():
    # Same format as the I2C Pi: 2025-11-19T18:20:35Z (UTC)
    return datetime.utcnow().isoformat(timespec="seconds") + "Z"


def send_event(payload: dict):
    payload = {
        "device": DEVICE_ID,
        "iso": now_iso(),
        "ts": firestore.SERVER_TIMESTAMP,
        **payload,
    }
    db.collection("devices").document(DEVICE_ID).collection("fingerprint-read").add(
        payload
    )


# ---------- Fingerprint sensor ----------
uart = serial.Serial(UART_PORT, baudrate=57600, timeout=1)
finger = adafruit_fingerprint.Adafruit_Fingerprint(uart)


# ---------- Scan helpers ----------
def scan_once():
    """Try one scan; return (status, finger_id, confidence)."""
    i = finger.get_image()
    if i == adafruit_fingerprint.NOFINGER:
        return "no_finger", None, None
    if i != adafruit_fingerprint.OK:
        return "image_error", None, None

    i = finger.image_2_tz(1)
    if i != adafruit_fingerprint.OK:
        return "feature_error", None, None

    i = finger.finger_fast_search()
    if i == adafruit_fingerprint.OK:
        return "match", finger.finger_id, finger.confidence
    if i == adafruit_fingerprint.NOTFOUND:
        return "no_match", None, None
    return "search_error", None, None


def wait_for_finger_lift(timeout: float = 3.0):
    """Wait until the finger is lifted or timeout so we don't get stuck."""
    print("Remove finger...")
    start = time.time()
    while True:
        i = finger.get_image()
        if i == adafruit_fingerprint.NOFINGER:
            print("Finger removed.")
            break
        if time.time() - start > timeout:
            print("Timeout waiting for finger lift, continuing.")
            break
        time.sleep(0.1)


# ---------- Enroll ----------
def enroll_finger(location: int):
    for img_idx in (1, 2):
        while True:
            i = finger.get_image()
            if i == adafruit_fingerprint.OK:
                break
            if i == adafruit_fingerprint.NOFINGER:
                time.sleep(0.2)
                continue
            print("Image error during enroll")
            return False, "IMAGEFAIL"

        i = finger.image_2_tz(img_idx)
        if i != adafruit_fingerprint.OK:
            print("Feature error during enroll")
            return False, "FEATUREFAIL"

        if img_idx == 1:
            wait_for_finger_lift()
            print("Place same finger again...")

    if finger.create_model() != adafruit_fingerprint.OK:
        print("Enroll mismatch")
        return False, "ENROLLMISMATCH"
    if finger.store_model(location) != adafruit_fingerprint.OK:
        print("Store failed")
        return False, "STOREFAIL"
    return True, "STORED"


def get_num(max_number):
    while True:
        try:
            v = int(input(f"Enter ID # from 0-{max_number - 1}: "))
            if 0 <= v <= max_number - 1:
                return v
        except ValueError:
            pass


# ---------- Non-blocking keyboard ----------
HAS_TTY = sys.stdin.isatty()


def read_menu_command():
    if not HAS_TTY:
        return None
    try:
        r, _, _ = select.select([sys.stdin], [], [], 0)
        if r:
            return sys.stdin.readline().strip().lower()
    except (OSError, ValueError):
        return None
    return None


# ---------- Main ----------
def main():
    send_event({"type": "startup", "status": "ok", "port": UART_PORT})

    print("Fingerprint daemon running.")
    print("It continuously scans for matches.")
    print("Menu (only when run in a terminal):")
    print("  e = enroll new fingerprint")
    print("  q = quit")
    print("Place a finger at any time; matches / no-matches are logged.\n")

    while True:
        # 1) Continuous scanning
        status, fid, conf = scan_once()

        if status == "match":
            print(f"[MATCH] ID #{fid} confidence={conf}")
            send_event(
                {
                    "type": "match",
                    "finger_id": int(fid),
                    "confidence": int(conf),
                    "status": "ok",
                }
            )
            wait_for_finger_lift()

        elif status == "no_match":
            print("[NO MATCH] Finger not recognized")
            send_event(
                {"type": "match", "result": "NOTFOUND", "status": "no_match"}
            )
            wait_for_finger_lift()

        # no_finger / errors are ignored for logging, to avoid spam

        # 2) Check for menu commands (non-blocking)
        cmd = read_menu_command()
        if cmd == "e":
            print("\n[ENROLL MODE]")
            if finger.read_sysparam() == adafruit_fingerprint.OK:
                print("Library size:", finger.library_size)
            if finger.count_templates() == adafruit_fingerprint.OK:
                print("Template count:", finger.template_count)
            if finger.read_templates() == adafruit_fingerprint.OK:
                print("Templates:", finger.templates)

            loc = get_num(finger.library_size)
            ok, res = enroll_finger(loc)
            print("Enroll result:", res)
            send_event(
                {
                    "type": "enroll",
                    "location": loc,
                    "result": res,
                    "status": "ok" if ok else "fail",
                }
            )
            print("[ENROLL DONE]\n")

        elif cmd == "q":
            print("\n[EXIT]")
            send_event({"type": "exit", "status": "ok"})
            break

        time.sleep(SCAN_SLEEP)


if __name__ == "__main__":
    main()
