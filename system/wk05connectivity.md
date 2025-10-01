# Hardware Connectivity Status Update
## Recent and current progress
- Verified the Pi is on 2.4 GHz-capable Wi-Fi and can obtain an IP address on campus. The network used is eduguest for the connectivity between the database and the raspberrypi.
- Currently the connection between the database and the sensors in the pi is not fully completed yet, but the group is currently working on this fix right now.
- Android App prep + Firebase test: we will use Rai's android phone for the demo.
- Enclosure being designed this week: using AutoDesk Inventor Professional for the 3D print design
## Problems and hyperlinks/urls to potential solutions
- Too-many I²C pull-ups (stiff bus, no ACK): keep one set only (see plan above).
- UART conflict (GPS + Fingerprint): dedicate /dev/ttyAMA0 to GPS; use USB-to-TTL for Fingerprint or reassign mini-UART.
- TLS failures to Firebase due to bad time: run timedatectl set-ntp true.
- eduroam/captive portal issues: use MAC registration or phone hotspot for first-run.
- **Helpful docs:**
  - Firebase Admin (Python): https://firebase.google.com/docs/admin/setup
  - VCNL4040: https://learn.adafruit.com/adafruit-vcnl4040
  - VL6180X: https://learn.adafruit.com/adafruit-vl6180x-time-of-flight-micro-lidar-distance-sensor
  - Adafruit Ultimate GPS HAT: https://learn.adafruit.com/adafruit-ultimate-gps-hat-for-raspberry-pi
  - Fingerprint (Adafruit lib): https://learn.adafruit.com/adafruit-optical-fingerprint-sensor
## Financial
### Expenditures since previous report
- **GPS HAT** — **$43.63 CAD**  
  https://www.digikey.ca/en/products/detail/adafruit-industries-llc/2324/5356876  
- **ANALOG TO DIGITAL (ADC)** — **$14.50 CAD**  
  https://www.digikey.ca/en/products/detail/adafruit-industries-llc/1083/4990763  
- **Sensors (fingerprint, proximity, ToF, GPS)** — **~$132 CAD**  
- **Raspberry Pi 4 + SD + power** — **~$120 CAD**  
- **Misc. electronics (breadboards, wiring, headers)** — **~$25 CAD**

### Planned future expenses
- **GeeekPi 40-pin GPIO 1 to 2 Expansion Board** — **~$20 CAD**
- **Parts kits (x4)** — ~**$400 CAD** (≈$100 each)
- **Extra sensors for redundancy/testing** — ~**$100 CAD**
- **Misc. components** — ~**$50 CAD**
- **Cloud costs** (Firebase Blaze, based on usage) — **$25–50/month**
- **Google Maps API usage** — small monthly cost after free credits
- **Stripe processing fees** — ~**2.9% + $0.30**/transaction
- **Google Play developer account** (one-time) — **$25 USD**
- **Domain + small landing page** — **$20–30 CAD/year**
- **Android test device** (if needed) — **$150–250 CAD** one-time
