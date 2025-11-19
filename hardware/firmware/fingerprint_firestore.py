import os, time, json, socket, serial
from datetime import datetime, timezone

import warnings
warnings.filterwarnings("ignore", category=FutureWarning, module="google.api_core")

import adafruit_fingerprint

import firebase_admin
from firebase_admin import credentials, firestore, storage

# ---------- CONFIG ----------
DEVICE_ID = "pi-smart-truck"
KEY_PATH  = "/home/pi/firebase-key.json"  # <— service account JSON path
BUCKET    = "smartfoodtrucktracker-a2473.appspot.com"
UART_PORT = "/dev/ttyS0"   # change to "/dev/ttyAMA0" if that's your wiring
# ----------------------------

# ---------- Firebase Admin init ----------
if not firebase_admin._apps:
    cred = credentials.Certificate(KEY_PATH)
    firebase_admin.initialize_app(cred, {"storageBucket": BUCKET})
db = firestore.client()
bucket = storage.bucket()

def now_iso():
    return datetime.now(timezone.utc).isoformat(timespec="seconds")

def send_event(payload: dict):
    payload = {
        "device": DEVICE_ID,
        "iso": now_iso(),
        "ts": firestore.SERVER_TIMESTAMP,
        **payload
    }
    db.collection("devices").document(DEVICE_ID).collection("fingerprint-read").add(payload)

# ---------- Fingerprint sensor init ----------
uart = serial.Serial(UART_PORT, baudrate=57600, timeout=1)
finger = adafruit_fingerprint.Adafruit_Fingerprint(uart)

# ---------- Helpers ----------
def get_fingerprint_detail():
    i = finger.get_image()
    if i != adafruit_fingerprint.OK:
        return False, "NOIMAGE", None, None

    i = finger.image_2_tz(1)
    if i != adafruit_fingerprint.OK:
        return False, "BADFEATURES", None, None

    i = finger.finger_fast_search()
    if i == adafruit_fingerprint.OK:
        return True, "MATCH", finger.finger_id, finger.confidence
    elif i == adafruit_fingerprint.NOTFOUND:
        return False, "NOTFOUND", None, None
    else:
        return False, "OTHER", None, None

def enroll_finger(location: int):
    for img_idx in (1, 2):
        # wait for finger
        while True:
            i = finger.get_image()
            if i == adafruit_fingerprint.OK:
                break
            if i == adafruit_fingerprint.NOFINGER:
                time.sleep(0.2)
                continue
            return False, "IMAGEFAIL"

        # convert
        i = finger.image_2_tz(img_idx)
        if i != adafruit_fingerprint.OK:
            return False, "FEATUREFAIL"

        if img_idx == 1:
            print("Remove finger...")
            time.sleep(1)
            while finger.get_image() != adafruit_fingerprint.NOFINGER:
                time.sleep(0.1)

    # create and store
    if finger.create_model() != adafruit_fingerprint.OK:
        return False, "ENROLLMISMATCH"
    if finger.store_model(location) != adafruit_fingerprint.OK:
        return False, "STOREFAIL"
    return True, "STORED"

def save_fingerprint_image(local_path: str) -> bool:
    # capture
    while finger.get_image():
        pass

    try:
        from PIL import Image
    except ImportError:
        import subprocess, sys
        subprocess.check_call([sys.executable, "-m", "pip", "install", "pillow"])
        from PIL import Image

    img = Image.new("L", (256, 288), "white")
    px = img.load()
    mask = 0b00001111
    data = finger.get_fpdata(sensorbuffer="image")
    x = y = 0
    for b in data:
        px[x, y] = (int(b) >> 4) * 17
        x += 1
        px[x, y] = (int(b) & mask) * 17
        if x == 255:
            x = 0; y += 1
        else:
            x += 1
    img.save(local_path)
    return True

def upload_image(local_path: str, remote_path: str):
    blob = bucket.blob(remote_path)
    blob.upload_from_filename(local_path)
    return f"gs://{BUCKET}/{remote_path}"

def get_num(max_number):
    while True:
        try:
            v = int(input(f"Enter ID # from 0-{max_number - 1}: "))
            if 0 <= v <= max_number - 1:
                return v
        except ValueError:
            pass

# ---------- Main ----------
def main():
    send_event({"type": "startup", "status": "ok", "port": UART_PORT})
    while True:
        print("----------------")
        if finger.read_templates() != adafruit_fingerprint.OK:
            raise RuntimeError("Failed to read templates")
        print("Templates:", finger.templates)
        if finger.count_templates() != adafruit_fingerprint.OK:
            raise RuntimeError("Failed to count templates")
        print("Count:", finger.template_count)
        if finger.read_sysparam() != adafruit_fingerprint.OK:
            raise RuntimeError("Failed to sysparam")
        print("Library size:", finger.library_size)

        print("e) enroll   f) find   d) delete   s) save image   r) reset   q) quit")
        c = input("> ").strip().lower()

        if c == "e":
            loc = get_num(finger.library_size)
            ok, msg = enroll_finger(loc)
            print("Enroll:", msg)
            send_event({"type": "enroll", "location": loc, "result": msg, "status": "ok" if ok else "fail"})

        elif c == "f":
            ok, msg, fid, conf = get_fingerprint_detail()
            if ok:
                print(f"Match #{fid} conf {conf}")
                send_event({"type": "match", "finger_id": int(fid), "confidence": int(conf), "status": "ok"})
            else:
                print(f"No match ({msg})")
                send_event({"type": "match", "result": msg, "status": "no_match"})

        elif c == "d":
            loc = get_num(finger.library_size)
            ok = (finger.delete_model(loc) == adafruit_fingerprint.OK)
            print("Deleted" if ok else "Delete failed")
            send_event({"type": "delete", "location": loc, "status": "ok" if ok else "fail"})

        elif c == "s":
            ts = datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%S")
            local = f"/home/pi/fingerprint_{ts}.png"
            saved = save_fingerprint_image(local)
            remote = f"devices/{DEVICE_ID}/images/{ts}.png" if saved else None
            url = upload_image(local, remote) if saved else None
            print("Image saved & uploaded" if saved else "Save failed")
            send_event({
                "type": "image",
                "local_path": local,
                "remote_path": remote,
                "gcs_uri": url,
                "status": "ok" if saved else "fail"
            })

        elif c == "r":
            ok = (finger.empty_library() == adafruit_fingerprint.OK)
            print("Library reset" if ok else "Reset failed")
            send_event({"type": "reset_library", "status": "ok" if ok else "fail"})

        elif c == "q":
            send_event({"type": "exit", "status": "ok"})
            print("Bye")
            break

        else:
            print("Unknown option")

if __name__ == "__main__":
    main()