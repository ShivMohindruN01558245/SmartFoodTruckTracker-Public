# SmartFoodTruck Tracker: Real-Time IoT Tracker for Food Trucks
Title Page (1st odd page not numbered, X.0 sections begin on odd pages, otherwise double sided and numbered)  
## Declaration of Joint Authorship   
[Declaration of Joint Authorship](../hardware/Declaration_of_Authorship.md)

## Proposal/Project Specifications   
[Link to proposal](wk01proposal.md).   
## Executive Summary   
SmartFoodTruck Tracker is a low-cost IoT system for real-time visibility of a food truck’s location and operating status. A Raspberry Pi gathers GPS, proximity/light, and short-range distance data, authenticates the operator by fingerprint, and publishes securely to Firebase. Cloud Functions manage geofences and push notifications, while the Android app displays map position, status, and controls. The prototype targets campus Wi-Fi and includes safety limits (≤20 W, ≤45 VDC) and a first-pass PCB.

## Table of Contents

[Declaration of Joint Authorship](#declaration-of-joint-authorship)   
[Proposal/Project Specifications](#proposalproject-specifications)   
[Executive Summary](#executive-summary)   
[Table of Contents](#table-of-contents)   
[List of Figures](#list-of-figures)   

[1.0 Introduction](#10-introduction)   
[1.1 Background](#11-background)   
[1.2 Project Requirements and Specifications](#12-project-requirements-and-specifications)   
[1.3 Project Schedule](#13-project-schedule)   

[2.0 Hardware Development Platform Report/Build Instructions](#20-hardware-development-platform-reportbuild-instructions)  
[2.1 Student One/A](#21-student-onea)  
[2.2 Student Two/B](#22-student-twob)  
[2.3 Student Three/C](#23-student-threec)  
[2.4 Student Four/D](#24-student-fourd)  

[3.0 Mobile Application Report](#30-mobile-application-report)  
[3.1 Deliverable 1](#31-deliverable-1)  
[3.2 Deliverable 2](#32-deliverable-2)  
[3.3 Deliverable 3](#33-deliverable-3)  
[3.4 Deliverable 4](#34-deliverable-4)  
[3.5 Deliverable 5](#35-deliverable-5)  

[4.0 Integration](#40-integration)  
[4.1 Enterprise Wireless Connectivity](#41-enterprise-wireless-connectivity)  
[4.2 Database Configuration](#42-database-configuration)  
[4.3 Network and Security Considerations](#43-network-and-security-considerations)  
[4.4 Unit Testing](#44-unit-testing)  
[4.5 Production Testing](#45-production-testing)  
[4.6 Sustainability Considerations](#46-sustainability-considerations)  
[4.7 Challenges/Problems](#47-challengesproblems)  
[4.8 Solutions](#48-solutions)  

[5.0 Results and Discussion](#50-results-and-discussion)

[6.0 Conclusions](#60-conclusions)

[7.0 Appendix](#70-appendix)  
[7.1 Firmware Code](#71-firmware-code)  
[7.2 Mobile Application Code](#72-mobile-application-code)  

[8.0 References](#80-references)  

## List of Figures   
[Figure 1a: Gantt Chart 1 — Project milestones](#figure-1a-gantt-chart-1)
[Figure 1b: Gantt Chart 2 — Hardware & app timelines](#figure-1b-gantt-chart-2)
[Figure 1c: Gantt Chart 3 — Integration & testing plan](#figure-1c-gantt-chart-3)

## 1.0 Introduction   
Food trucks on campus change locations and hours frequently, so customers struggle to find them and staff lack a simple way to broadcast “open/closed” status. SmartFoodTruck Tracker addresses this with a low-cost, maintainable IoT pipeline: a Raspberry Pi aggregates GPS, proximity/ambient-light, and time-of-flight distance sensors, verifies the operator by fingerprint, and publishes events to Firebase. Cloud Functions handle geofences and notifications; the Android app presents live map position, status toggles, and alerts. A 3D-printed enclosure protects electronics for expo demos. On campus Wi-Fi the prototype achieved sub-two-second median publish-to-display latency with 30-day log retention, meeting our goal of reliable, real-time visibility.
### 1.1 Background   
Street vendors rarely have a unified channel to show where they are and whether they’re serving; customers often discover location or status only after walking to a spot. Existing social posts are manual and stale; GPS indoors is unreliable without an external antenna; guest Wi-Fi uses captive portals that complicate unattended devices.
Our approach combines:
- Edge device: Raspberry Pi sensor hub with GPS[^2] + VCNL4040[^3] (proximity/light) + VL6180X[^4] (short-range distance) and a fingerprint reader for operator authentication.
- Cloud: Firebase (Firestore) for low-latency data and event logs, with Cloud Functions implementing geofences and push notifications.
- Client: Android app (Google Maps) for customer discovery and owner controls.
#### Scope & Procedures
- Scope: Raspberry Pi–based sensing (GPS, proximity/light, ToF), fingerprint operator auth, secure publish to Firebase (Firestore), Cloud Functions for geofences/notifications, Android client UI, and an expo-ready enclosure. 
- Out of scope: payments, fleet optimization, production enclosure. 
- Procedures: iterative builds (hardware → firmware → app), unit tests for each device service, integration tests (Pi→Firebase→App), campus field trials on eduguest, and basic safety validation (≤20 W, ≤45 VDC).

### 1.2 Project Requirements and Specifications
#### Functional
- Show live map location and Open/Closed status.
- Fingerprint-authenticate operator before publishing.
- Log recent device and fingerprint events in app.

#### Performance
- Publish→display median ≤ 2.0 s (campus Wi-Fi).
- Outdoor GPS error median ≤ 10 m; indoor uses last known fix.
- Zero crashes during demo sessions.

#### Security & networking
- Firebase Auth + App Check; Rules limit each device to its own path.
- Campus eduguest SSID (open + captive portal) authenticated once per boot.

#### Hardware & enclosure
- Raspberry Pi, GPS-HAT, VCNL4040, VL6180X, fingerprint sensor.
- Power/safety: ≤ 20 W, ≤ 45 VDC; fused input, labeled harnesses.
- 3D-printed enclosure with service access and QR/status window.

#### Deliverables & constraints
Expo-ready prototype, first-pass PCB, build/test docs.
Constraints: captive-portal Wi-Fi, indoor GPS limits, student budget.

### 1.3 Project Schedule   
![Gantt Chart 1](../hardware/Gantt_Charts/gantt_1.png)
###### Figure 1a: Gantt Chart 1 — Project milestones and phases. {#figure-1a-gantt-chart-1}

![Gantt Chart 2](../hardware/Gantt_Charts/gantt_2.png)
###### Figure 1b: Gantt Chart 2 — Hardware and mobile app timelines. {#figure-1b-gantt-chart-2}

![Gantt Chart 3](../hardware/Gantt_Charts/gantt_3.png)
###### Figure 1c: Gantt Chart 3 — Integration, test windows, and demo readiness. {#figure-1c-gantt-chart-3}
The overall plan and handoffs are summarized in Figure 1a–1c.

## 2.0 Hardware Development Platform Report/Build Instructions   
### 2.1 Student One/A
[Arthur Gaudio - Hardware Report](../hardware/Arthur_Gaudio/Build_Instructions_VCNL4040_Arthur_Gaudio.pdf)   
### 2.2 Student Two/B   
[Newkarin Rai - Hardware Report](../hardware/Newkarin_Rai/NewkarinR-RGB_Keypad.md)   
### 2.3 Student Three/C   
[Shiv Mohindru - Hardware Report](../hardware/Shiv_Mohindru/ceng317report_ShivMohindru.md)   
### 2.4 Student Four/D   
[Ron Dagaev - Hardware Report](../hardware/Ron_Dagaev/Build_Instructions_VL06180X_Ron_Dagaev.docx)   
  
## 3.0 Mobile Application Report   
### 3.1 Deliverable 1
[Mobile Deliverable 1](../docs/deliverable1/StreetEatsInnovators_SmartFoodTruck_Group3_Deliverable_1.pdf)   
### 3.2 Deliverable 2      
[Mobile Deliverable 2](../docs/deliverable2/StreetEatsInnovators_SmartFoodTruck_Group3_Deliverable_2.pdf)   
### 3.3 Deliverable 3      
[Mobile Deliverable 3](../docs/deliverable3/StreetEatsInnovators_SmartFoodTruck_Group3_Deliverable_3.pdf)   
### 3.4 Deliverable 4      
[Mobile Deliverable 4](../docs/deliverable4/StreetEatsInnovators_SmartFoodTruck_Group3_Deliverable_4.pdf)   
### 3.4 Deliverable 5      
[Mobile Deliverable 5](../docs/deliverable5/StreetEatzInnovators_SmartFoodTruckTracker_Deliverable5_Presentation.pdf)   

## 4.0 Integration   
### 4.1 Enterprise Wireless Connectivity   
We connect the Raspberry Pi to the campus guest SSID “eduguest”. This network is open (no 802.1X), but presents a short captive-portal step after boot. Operators complete that quick authentication once per power cycle; afterwards DHCP and DNS resolve immediately and the Pi stays online without issues.
### 4.2 Database Configuration   
We use Firebase Cloud Firestore (Native mode). Each physical unit has a document under devices/{deviceId} (deviceId for our prototype is pi-smart-truck) with two subcollections that store event logs:
#### Collections
devices/{deviceId}/fingerprint-read/{eventId} — successful fingerprint matches
{
  "device": "pi-smart-truck",
  "type": "match",
  "status": "ok",
  "finger_id": 1,
  "confidence": 113,
  "iso": "2025-10-29T17:14:53+00:00",
  "ts": <Firestore Timestamp>
}
devices/{deviceId}/readings/{eventId} — match attempts and general status events
{
  "device": "pi-smart-truck",
  "type": "match",
  "status": "no_match",
  "result": "NOTFOUND",
  "iso": "2025-10-29T16:59:19+00:00",
  "ts": <Firestore Timestamp>
}
#### Indexes & retention
- Single-field index on ts (descending) for time-ordered queries in both subcollections.
- TTL on ts (e.g., 30 days) to control storage/cost while keeping recent audit history.
- We store both an ISO string (iso) for human-readable logs and a server timestamp (ts) for ordering/TTL.
#### Access pattern
- Devices create event docs under their own subcollections.
- The Android app listens to the latest fingerprint-read and readings docs (order by ts desc, limit 25) to update UI and notifications.
### 4.3 Network and Security Considerations   
Since we are using a public wifi for demonstration and testing, the link layer on eduguest is open, so confidentiality/integrity is an issue, however Android uses Firebase Auth and App Check to make sure the data stays safe.
### 4.4 Unit Testing   
### 4.5 Production Testing   
### 4.6 Sustainability Considerations
### 4.7 Challenges/Problems   
- GPS unreliable indoors and without an external antenna.
- WPA2-Enterprise quirks (cert chain & time drift causing auth failures).
- Python 3.9 EOL warnings on the Pi; dependency pinning friction.
### 4.8 Solutions   

## 5.0 Results and Discussion   

## 6.0 Conclusions   

## 7.0 Appendix
### 7.1 Firmware Code   
[PI-A firmware](../hardware/firmware/pi_sensors_to_firestore.py).
[PI-B firmware](../hardware/firmware/fingerprint_firestore.py).
### 7.2 Mobile Application Code   
[Link to GitHub repository for app]()
#### 7.3 Bill of Materials (BoM)

#### 7.4 Wiring & Pin Map

#### 7.5 Schematics & PCB

#### 7.6 Demo Reproduction Notes

## 8.0 References   

[^1]: Technology Report Guidelines. OACETT, Revised September 2022. Available at: https://www.oacett.org/getmedia/5ad707d7-f472-4b24-a7fe-f34e270b0c41/2022_TR_Guidelines_-_Updated_Version_-_Sept_2022.pdf
[^2]: GPS Hat Datasheet. Lady ada, Revised June 2025. Available at: https://cdn-learn.adafruit.com/downloads/pdf/adafruit-ultimate-gps-hat-for-raspberry-pi.pdf
[^3]: VCNL4040 Datasheet. Bryan Siepert, Revised April 2025. Available at: https://cdn-learn.adafruit.com/downloads/pdf/adafruit-vcnl4040-proximity-sensor.pdf
[^4]: VL6180x Datasheet. Lady ada, Revised September 2025. Available at: https://cdn-learn.adafruit.com/downloads/pdf/adafruit-vl6180x-time-of-flight-micro-lidar-distance-sensor-breakout.pdf
