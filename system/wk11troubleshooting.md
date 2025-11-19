# Week 11 Troubleshooting – SmartFoodTruck Tracker

## Problems

### P1 – Firestore / Authentication and Time Sync on Pi #1 (Sensors Pi)
- **Symptom:** Python uploader occasionally fails with Google auth errors (invalid JWT / credentials), especially after reboots or when the Pi has the wrong date/time.
- **Context:** Pi #1 is responsible for reading I²C sensors (VCNL4040, etc.) and pushing data into Firestore. Time drift or wrong timezone breaks token validation.
- **Impact:** Sensor data is not uploaded reliably; gaps appear in the Firestore `devices/{DEVICE_ID}/samples` collection, which affects any dashboards and the Android app.
- **Evidence:**
    - Error messages about JWT / credentials when the system clock is wrong.
    - Successful uploads once time is corrected and env vars are set correctly.

---

### P2 – Daemonizing the Sensor + Fingerprint Uploaders (systemd)
- **Symptom:** Python scripts work correctly when run manually in a terminal, but fail or misbehave when started at boot with `systemd` (e.g., CHDIR errors, missing env vars, GPIO issues).
- **Context:** Both the sensors Pi and the fingerprint Pi must run headless on boot for the demo. We need clean `systemd` services that use the correct working directory, virtual environment, and credentials.
- **Impact:** If the `systemd` setup is wrong, the system appears “dead” after reboot (no data in Firestore, no fingerprint events) unless someone manually logs in and runs the scripts.
- **Evidence:**
    - `status=200/CHDIR` errors from systemd when WorkingDirectory paths were wrong.
    - Services restarting repeatedly until paths and venv were fixed.

---

### P3 – Fingerprint Pi Continuous Scanning vs. Enrollment UX
- **Symptom:** The fingerprint sensor originally only worked via a blocking text menu (run in Thonny), which is not suitable for a headless demo. We need continuous scanning for matches but still need a way to enroll new fingerprints.
- **Context:** Fingerprint Pi should:
    - Run continuously on boot and log `match` / `no_match` events to Firestore.
    - Allow enrollment from a simple keyboard/terminal menu **without** breaking the daemon setup.
- **Impact:** Without a clear separation between “daemon mode” and “enrollment mode,” enrolling new users is awkward and can conflict with the running service.
- **Evidence:**
    - Old script required manual menu actions (`e/f/d/s/...`) and stopped reading when waiting for input.
    - Newer version with continuous loop needed careful handling of non-blocking input.

---

### P4 – Hardware Integration and BOM Sync
- **Symptom:** Some physical wiring / mounting decisions (e.g., LED indicators, sensor cabling, fingerprint wiring) changed during troubleshooting, and the current `bom.md` does not fully match the actual build.
- **Context:** We’ve iterated on:
    - Which Pi handles which sensors.
    - Which pins are used for indicators.
    - Which modules are actually installed vs. originally planned.
- **Impact:** If `bom.md` is not aligned with the real hardware, the TR will be inconsistent and other team members (or the marker) cannot reproduce the build.
- **Evidence:**
    - Changes to wiring and devices during Week 10–11 troubleshooting.
    - Some items in `bom.md` still reflect earlier design assumptions.

---

### P5 – End-to-End Demo Reliability (From Sensors to Android App)
- **Symptom:** Individually, components (sensors Pi, fingerprint Pi, Firestore writes, Android app reads) work, but we haven’t done enough full “power-on → data in app” long-running tests.
- **Context:** For the final demo, we need:
    - Both Pis to boot and start their services automatically.
    - Firestore collections populated continually.
    - Android app to show up-to-date data without manual intervention.
- **Impact:** A missing step (e.g., wrong credentials on one Pi, app still pointing to old collection, etc.) can make the demo look broken even if each piece works in isolation.
- **Evidence:**
    - Manual tests succeed, but there are few multi-hour integrated tests with everything powered and connected at once.

---

## Solutions

### P1 – Firestore / Authentication and Time Sync on Pi #1

- **Solution Approach:**
    - Force the Pi to use the correct timezone (`America/Toronto`) and enable NTP so the clock stays accurate.
    - Store credentials in a fixed path (e.g., `/home/pi/sensors/serviceAccountKey.json`) and reference it via env vars or constants.
    - Use a single `venv` (`~/venvs/firebase`) with all Google libraries installed, and ensure the `systemd` service calls that interpreter directly.
- **Timeline:**
    - **Week 11:** Lock down time configuration + env variables and confirm no more JWT errors.
    - **Week 12:** Run longer tests after reboots to confirm stability.
- **Current Status:**
    - Time and timezone corrected; Python uploader works consistently when run manually.
    - `systemd` service for the sensors Pi is configured and being tested for stability.

---

### P2 – Daemonizing the Uploaders (systemd)

- **Solution Approach:**
    - For each Pi, create a dedicated service file with:
        - Correct `WorkingDirectory` (actual folder where the script lives).
        - `ExecStart` pointing to `/home/pi/venvs/firebase/bin/python` with the full script path.
        - Needed environment variables defined in the service (project ID, credentials path, device ID, sample period).
    - Use `journalctl` to debug any remaining startup issues and keep services on `Restart=on-failure`.
- **Timeline:**
    - **Week 11:** Finalize and test both `pi-sensors.service` and `fingerprint.service` on reboot.
    - **Week 12:** Burn-in testing (multiple reboots and multi-hour runs).
- **Current Status:**
    - Services start on boot and scripts execute correctly.
    - Continuing to verify no hidden edge cases (e.g., network not ready, permission issues).

---

### P3 – Fingerprint Pi Continuous Scanning and Enrollment UX

- **Solution Approach:**
    - Use a single Python script that:
        - Runs a continuous scan loop (non-blocking) to log `match` / `no_match` events to Firestore.
        - Listens for non-blocking keyboard input only when a TTY is present:
            - `e` → switch into enrollment flow (prompt for ID, capture two images).
            - `q` → gracefully exit.
    - For headless mode (boot via systemd), treat the script as a daemon that just scans and logs events; for enrollment, stop the service and run the script manually in a terminal with a keyboard.
- **Timeline:**
    - **Week 11:** Implement and test the continuous scan + non-blocking menu version (already done).
    - **Week 12:** Add any extra logging fields needed for the TR and demo.
- **Current Status:**
    - Continuous scanning + Firestore logging works.
    - Enrollment menu works when run manually on the Pi (monitor + keyboard), with clear procedure: stop service → enroll → restart service.

---

### P4 – Hardware Integration and BOM Sync

- **Solution Approach:**
    - Do a full hardware walkthrough with the actual build on the bench and update:
        - `bom.md` to match the **exact** boards, sensors, connectors, and power components in use.
        - Any wiring diagrams / pin tables in the report.
    - Mark any “nice-to-have but not installed” components as future work instead of leaving them in the main BOM.
- **Timeline:**
    - **Week 11:** Initial pass to bring `bom.md` fully up-to-date.
    - **Week 12:** Final review after all hardware changes are frozen.
- **Current Status:**
    - Main components are identified; some details (exact connector types, final LED usage, etc.) still need to be updated in `bom.md`.
    - Plan to finalize BOM right after the current troubleshooting round.

---

### P5 – End-to-End Demo Reliability

- **Solution Approach:**
    - Define a repeatable “demo boot sequence”:
        1. Power on both Pis and any other hardware.
        2. Confirm both `systemd` services are running (`systemctl status`).
        3. Verify data is arriving in Firestore (sensor samples + fingerprint events).
        4. Open the Android app and confirm it reads the correct collections.
    - Run multi-hour tests with everything connected to check stability (network, power, Firestore write frequency).
- **Timeline:**
    - **Week 11:** Short integrated tests (15–30 minutes) after each major fix.
    - **Week 12:** Longer tests (1–2 hours) and final demo rehearsal.
- **Current Status:**
    - Individual components pass their tests.
    - Starting to run combined tests; documenting any failures and feeding them back into `wk11troubleshooting.md` and future updates.