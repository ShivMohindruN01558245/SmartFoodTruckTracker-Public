# Brief CENG Capstone Project Charter
-  [x] Select Project area:
1. [x] :bike: Facilities: e.g. Bicycle Rental/Parking Lot/Vision System
2. [ ] :factory: Building Automation: e.g. Greenhouse/SolarPanel/Home
3. [ ] :movie_camera: Consumer: e.g. Entertainment Protocol DMX/Baby Monitoring Project
4. [ ] :mortar_board: Education: e.g. Robust Hackable Educational Project
5. [ ] :robot: Robotics: e.g. Control/Navigation/Dashboard
6. [ ] :ski: Health and Wellness: e.g. Wearable
####  Project Title: 
SmartFoodTruck Tracker

####  Executive Summary/Description of the Project (75 to 100 words): 
SmartFoodTruck Tracker is a low-cost IoT system for real-time visibility of a food truck’s location and operating status. A Raspberry Pi gathers GPS, proximity/light, and short-range distance data, authenticates the operator by fingerprint, and publishes securely to Firebase. Cloud Functions manage geofences and push notifications, while the Android app displays map position, status, and controls. The prototype targets campus Wi-Fi and includes safety limits (≤20 W, ≤45 VDC) and a first-pass PCB.

####  Has this project been approved by all parties for posting (Y/N)?
-  [x] Yes
-  [ ] No
<details><summary>Optional Collaborator fields for sponsored projects</summary>

#### Sponsoring Industry and Personnel: 
#### Hours contributed: 
#### Number of full-time employees, year established, private or not-for-profit: 
#### Value of equipment or access to equipment provided: 
#### FAST contribution: 
</details>

####  List of Names of Students Involved in Project (first and last names and separate members by a comma):
Arthur Gaudio, Ron Dagaev, Shiv Mohindru, Newkarin Rai

####  Planned contact email for the [Expo submission form](https://appliedtechnology.humber.ca/shows/past-shows/advanced-manufacturing-projects/advanced-manufacturing-student-submission-form.html)
shiv.mohindru@gmail.com

####  For each individual student state whether they have a complete parts kit, a multimeter, what development platform they have, what sensors/effectors they have along with system Requirements (List what sensors/effectors are to do), functionalty of prototype/describe any unsoldered connections.
Student A: Arthur Gaudio
- [x] Complete parts kit
- [ ] Multimeter
- Development platform: Broadcom single board computer
- Sensor/effector 1:
  - Device name: VCNL 4040 - Proximity and Lux Sensor
  - Product page (e.g. Sparkfun, Adafruit, etc.): https://www.digikey.ca/en/products/detail/adafruit-industries-llc/4161/10385108
  - Purchase page (e.g. DigiKey): https://www.digikey.ca/en/products/detail/adafruit-industries-llc/4161/10385108
  - I2C address: 0x60
  - DEV_ID: 0x01
  - Additional device specific components: None strictly required
  - Additional device specific connections in addition to or instead of Qwiic cable: Can be connected directly via I²C pins (SDA, SCL, VIN, GND).
  - Current hardware operational status: Perfect State

Student B: Ron Dagaev
- [x] Complete parts kit
- [ ] Multimeter
- Development platform: Broadcom single board computer
- Sensor/effector 2:
  - Device name: Adafruit VL6180X Time-of-Flight Micro LIDAR Distance Sensor (short-range ranging sensor)
  - Product page (e.g. Sparkfun, Adafruit, etc.): https://www.adafruit.com/product/3316
  - Purchase page (e.g. DigiKey): https://www.amazon.ca/dp/B01N0ODI3Q?ref=ppx_yo2ov_dt_b_fed_asin_title
  - I2C address: 0x29
  - DEV_ID: 0xB4
  - Additional device specific components: Pull-up resistors for I²C (often already included on the breakout board). 3.3 V or 5 V supply (the breakout has onboard regulator + level shifting, so it works with both).
  - Additional device specific connections in addition to or instead of Qwiic cable: Solder connections directly
  - Current hardware operational status: Perfect State

Student C: Newkarin Rai
- [x] Complete parts kit
- [ ] Multimeter
- Development platform: Broadcom single board computer
- Sensor/effector 3:
  - Device name: BOARD GPS HAT PI A+/B+/PI 2
  - Product page (e.g. Sparkfun, Adafruit, etc.): https://www.digikey.ca/en/products/detail/adafruit-industries-llc/2324/5356876
  - Purchase page (e.g. DigiKey): https://www.digikey.ca/en/products/detail/adafruit-industries-llc/2324/5356876
  - I2C address: Not applicable
  - DEV_ID: Not applicable
  - Additional device specific components: CR1220 coin-cell battery for RTC, optional external antenna via u.FL connector
  - Additional device specific connections in addition to or instead of Qwiic cable: 2×20 GPIO header soldering required, UART serial interface (TX/RX), PPS on GPIO4, Fix status LED
  - Current hardware operational status: 

Student D: Shiv Mohindru
- [x] Complete parts kit
- [ ] Multimeter
- Development platform: Broadcom single board computer
- Sensor/effector 4:
  - Device name: Basic Fingerprint Sensor With Socket Header Cable
  - Product page (e.g. Sparkfun, Adafruit, etc.): https://www.adafruit.com/product/4690
  - Purchase page (e.g. DigiKey): https://www.adafruit.com/product/4690
  - I2C address: N/A (serial communication, no I²C device ID)
  - DEV_ID: N/A (serial communication, no I²C device ID)
  - Additional device specific components: Socket header cable included (for easy connection), high-powered DSP chip for on-board image processing; no extra parts required 
  - Additional device specific connections in addition to or instead of Qwiic cable: Connect via TTL serial (RX/TX and power), typically uses 4 wires (power, ground, TX, RX)
  - Current hardware operational status: Perfect State

####  GitHub repository link(s):
[SmartFoodTruck Tracker Repository](https://github.com/ShivMohindruN01558245/SmartFoodTruckTracker/tree/master)

####  Google Play App download link:
[SmartFoodTruck Tracker App Download](https://play.google.com/store/apps/details?id=ca.ezlock.it.ezpark&pli=1)

#### Hours per student:
$14\*3=42$ in class hours, $14\*3=42+$ outside of class.

#### Supervising Faculty: 
Kris Medri   

####  Hours per faculty: 
$14\frac{3}{20}\*3=6.3$ in class, $14\frac{1.05+1.49}{20}\*3=5.334+$ outside of class.

####  Scope:
Creation of a Prototype that is not to be left powered unattended. Keeping safety and Z462 in mind, the highest AC voltage that is to be used is 16Vrms from a wall adapter from which +/- 15V or as high as 45 VDC can be obtained. Maximum power consumption is to be 20 Watts. In alignment with the space below the tray in the Humber North Campus Electronics Parts kit the overall project maximum dimensions are 12 13/16" x 5 ¹/₂" x 2 ³/₄" = 32.5cm x 14cm x 7cm. If your PCB doesn’t work or you need to switch sensors/effectors, it is recommended that you use the SparkFun Qwiic system: https://www.sparkfun.com/products/15945

####  Design approach:
```mermaid
flowchart LR
  %% Design approach: Smart Food Truck Tracker

  subgraph Truck [Food Truck]
    RPi[Raspberry Pi]
    GPS[GPS Sensor]
    PROX[Prox/Lux Sensor]
    FP[Fingerprint Sensor]
    ToF[Time of Flight Sensor]
    LCD[Optional 240x320 LCD]
    NET[LTE/5G or Wi-Fi]
    GPS --> RPi
    PROX --> RPi
    FP --> RPi
    ToF --> RPi
    RPi --> LCD
    NET --- RPi
  end

  subgraph Firebase [Firebase Cloud]
    Auth[Auth]
    DB[Firestore or Realtime DB]
    Funcs[Cloud Functions]
    FCM[Cloud Messaging]
    Auth --> DB
    DB --> Funcs
    Funcs --> FCM
  end

  subgraph App [Android App]
    AppNode[Smart Food Truck App]
    Maps[Google Maps SDK]
    AppNode --> Maps
  end

  %% Data flows
  RPi -->|upload location + status| DB
  AppNode <--> |read/write| DB
  FCM --> AppNode
  AppNode -->|sign in| Auth
  Funcs -. geofence or alerts .-> DB
```
####  Mandate: 
Self funded (unless a sponsor has contractually agreed to contribute).
