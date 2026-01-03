# SmartFoodTruckTracker 🍔🚚

**SmartFoodTruckTracker** is a full-stack Android application that enables users to discover, track, and interact with food trucks in real time. The system supports both **food truck owners** and **customers**, providing live location tracking, account-based features, and dynamic content powered by Firebase.

---

## 👨‍💻 Team & Roles
- **Shiv Mohindru** — *Group Lead / Software Developer / Hardware Designer*  
- Newkarin Rai — Software Developer / Hardware Designer
- Renz Jubran Abdul Baki — Software Developer  
- Arya Ketankumar Patel — Software Developer  

> As Group Lead, I **led development of the App and Hardware experience**, designing and implementing the majority of the **customer UI, navigation flow, and Firebase-backed backend logic**. I also contributed to key components of the **food truck owner interface**, system integration, and overall application architecture, while coordinating development efforts and documentation across the team.

---

## 📱 Key Features

### Customer Features
- Browse nearby food trucks using real-time data  
- View truck details including status and availability  
- User authentication and profile management  
- Favorites, referrals, promotions, and feedback submission  

### Food Truck Owner Features
- Owner dashboard for managing truck presence  
- Live status updates  
- Navigation drawer with role-specific controls  

---

## 🛠 Tech Stack
- **Platform:** Android  
- **Languages:** Java, Kotlin, XML
- **Backend:** Firebase Realtime Database  
- **Architecture:** Fragment-based Android app  
- **Tools:** Android Studio, GitHub, Gradle  

---

## 🧠 Hardware & Embedded Systems Integration

While SmartFoodTruckTracker is primarily an Android application, the project was designed as a **hybrid software–hardware system** to simulate real-world food truck operations. The `hardware/` directory contains **embedded system artifacts, sensor integration code, and supporting documentation** used to connect physical devices to the mobile application.

### 🔧 Purpose of the Hardware Layer
The hardware component demonstrates how real-world inputs such as authentication and sensor data, can be captured at the food truck level and transmitted to the backend system for use by the mobile application. This reflects real IoT-style architectures commonly used in smart logistics and location-based services.

---

### 📦 Additional Hardware Assets
- **Bill of Materials (BOM)** for required hardware components  
- **3D design files** (`.ipt`, `.stl`) for a food truck enclosure and physical casing  

---

## 🔗 Hardware–Software Integration Flow
- Embedded devices simulate food truck–side operations  
- Sensor and authentication data is transmitted to Firebase  
- The Android application consumes this data for real-time interaction  


---

## 🎥 Demo Video
▶️ [Watch the full demo on YouTube](https://www.youtube.com/watch?v=0WB-8Io4J9o)    <---------------

---

## 📸 Screenshots

### App Launch & Authentication
![Splash Screen](screenshots/splash_screen.png)
![Login Screen](screenshots/login_screeen.png)

### Food Truck Owner View
![Owner Dashboard](screenshots/food_truck_owner.png)
![Owner Navigation Drawer](screenshots/owner_nav_drawer.png)

### Customer View
![Customer Home](screenshots/main_page.png)
![Customer Profile](screenshots/customer_profile.png)
![Customer Feedback](screenshots/customer_feedback.png)
![Payment Method](screenshots/customer_payment_method.png)
![Friend Referral](screenshots/friend_referral.png)
![Promotions](screenshots/promotions.png)

![SmartFoodTruckTracker Logo](screenshots/smart_food_truck_tracker.png)

---

## 📌 Project Context
This project was developed as part of a **Computer Engineering Technology Advanced Diploma**, emphasizing:
- Mobile application development  
- Embedded systems and hardware integration  
- Real-time databases  
- Team-based software engineering  
- Clean UI/UX and modular design  

---
