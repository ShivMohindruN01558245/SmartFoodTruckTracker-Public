# SmartFoodTruck Tracker: Real-Time IoT Tracker for Food Trucks
Title Page (1st odd page not numbered, X.0 sections begin on odd pages, otherwise double sided and numbered)  
## Declaration of Joint Authorship   
[Declaration of Joint Authorship](../hardware/Declaration_of_Authorship.md)
[^1]: Technology Report Guidelines. OACETT, Revised September 2022. Available at: https://www.oacett.org/getmedia/5ad707d7-f472-4b24-a7fe-f34e270b0c41/2022_TR_Guidelines_-_Updated_Version_-_Sept_2022.pdf
## Proposal/Project Specifications   
[Link to proposal](wk01proposal.md).   
## Executive Summary   
SmartFoodTruck Tracker is a low-cost IoT system that lets customers and staff see a food truck’s live location and operating status in real time. A Raspberry Pi collects GPS, proximity/light, and short-range distance data and authenticates the operator by fingerprint, then publishes to Firebase. Cloud Functions manage geofences and push notifications, and the Android app shows map position, status, and basic controls. The project will deliver an expo-ready prototype with documented safety limits (≤20 W, ≤45 VDC) and a first-pass PCB. Demos target campus Wi-Fi with the app running on a physical phone.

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
[Figure 1: Gantt Chart](#figure-1-gantt-chart)  

## 1.0 Introduction   
### 1.1 Background   
### 1.2 Project Requirements and Specifications   
### 1.3 Project Schedule   
![Gantt Chart 1](../hardware/Gantt_Charts/gantt_1.png)
![Gantt Chart 2](../hardware/Gantt_Charts/gantt_2.png)
![Gantt Chart 3](../hardware/Gantt_Charts/gantt_3.png)
###### Figure 1: Gantt Chart     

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
[Link to firmware](../hardware/firmware).
### 7.2 Mobile Application Code   
[Link to GitHub repository for app]()

## 8.0 References   
