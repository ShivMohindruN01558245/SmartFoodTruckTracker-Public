# Hardware report/Build instructions
Your target audience is a Computer Engineering Technology student from a different college that would like to recreate your project. Guidelines for next semester's CENG 355 Report are available.[^1]
[^1]: Technology Report Guidelines. OACETT, Revised September 2022. Available at: https://www.oacett.org/getmedia/5ad707d7-f472-4b24-a7fe-f34e270b0c41/2022_TR_Guidelines_-_Updated_Version_-_Sept_2022.pdf
## Table of Contents
[1.0 Introduction](#10-introduce-the-broadcom-development-platform-and-exisiting-functionality)   
[2.0 Body](#20-added-functionality)   
[2.1 Sensor/Effector purchase](#21-sensor-effector-purchase)   
[2.2 PCB design and soldering](#22-pcb-design-and-soldering)   
[2.3 Case design and assembly](#23-case-design-and-assembly)   
[2.4 Firmware development and use](#24-firmware-development-and-use)   
[3.0 Testing and Results](#30-testing-and-results)   
[4.0 References](#40-references)  

## 1.0 Introduce the Broadcom development platform and exisiting functionality   

In this project, we are using the Broadcom development platform initially based around a Raspberry Pi and Sense Hat. Although we weren't able to utilize the Sense HAT in the current setup the plan includes significant enhancements in the next semester by modifying the existing framework by adding a port to the printed circuit board (PCB). This modification will enable the integration of the Sense HAT there by expanding our system by adding LEDS and environmental sensors.  

![Case](https://github.com/PrototypeZone/hardwareproject-ShivMohindruN01558245/blob/main/media/case.png)

## 2.0 Added functionality   

This project uses the Raspberry Pi with a fingerprint scanner[^2] to create a functional and reliable biometric system. This sensor allows features such as fingerprint enrollment, identification and deletion, making it suitable for alot of applications requiring secure access control. The Raspberry Pi serves as the processing unit, managing communication and data handling while the fingerprint scanner provides biometric recognition.  
[^2]: Core Electronics. "Fingerprint Scanner with Raspberry Pi." [Core Electronics Guide](https://core-electronics.com.au/guides/raspberry-pi/fingerprint-scanner-raspberry-pi/)

The project adds the following capabilities to the Raspberry Pi:

- Fingerprint enrollment, search, and deletion using a fingerprint sensor.
- User interaction with detailed error handling during fingerprint operations.
- A custom PCB to manage connections efficiently.
- A case to house and protect the hardware components.

### 2.1 Sensor/Effector purchase   

The fingerprint sensor was purchased[^3] based on its compatibility with the Raspberry Pi platform. Challenges included the lack of Eagle files for drill spots or mounting points, requiring an alternative approach (double-sided tape) for securing the sensor to the case. 
[^3]: DigiKey fingerprint https://www.digikey.ca/en/products/detail/adafruit-industries-llc/4690/13170958 

Libraries Used:
- Adafruit CircuitPython Fingerprint
- PyFingerprint

Key Features:
- Fingerprint enrollment and template storage.
- Search for stored fingerprints with error reporting.

![fingerprint](https://github.com/PrototypeZone/hardwareproject-ShivMohindruN01558245/blob/main/media/fingerprint.jpg)

### 2.2 PCB design and soldering   

The PCB was designed to manage connections between the fingerprint sensor, led, qwiic port and Raspberry Pi. Key challenges during the design and assembly included:
- Burnt copper traces that required manual fixing.
- Reworking the VAs to ensure stable connections.
Despite these issues, the overall PCB stack was implemented successfully.

[KICAD PCB](https://github.com/PrototypeZone/hardwareproject-ShivMohindruN01558245/blob/main/hardware/pcb/ShivMohindru2024-09-23(new).zip)
![KICAD](https://github.com/PrototypeZone/hardwareproject-ShivMohindruN01558245/blob/main/media/kicad.png)
![fingerprint](https://github.com/PrototypeZone/hardwareproject-ShivMohindruN01558245/blob/main/media/custom%20pcb.png)

### 2.3 Case design and assembly   

The case was designed to encase the Raspberry Pi fingerprint sensor and pcb. However the fingerprint sensor lacked mounting points or design files, so I had to use double-sided tape for attachment. Aside from this the case design process was straightforward.   

### 2.4 Firmware development and use   

Firmware was developed using Python libraries to enable key functionalities[^4]:
- Fingerprint Enrollment: Guides the user to scan and save fingerprints to specific memory locations.
- Fingerprint Search: Captures and compares fingerprints to the stored database.
- Error Handling: Provides detailed feedback for issues such as imaging failure or unregistered fingerprints.

[^4]:[Core Electronics Fingerprint Scanner Set Up with Raspberry Pi](https://www.youtube.com/watch?v=-IUae_-LqR4)

Setup involved installing required libraries using:
(sudo pip3 install adafruit-circuitpython-fingerprint pyfingerprint)

Key functions include:
- enroll_finger(location): Stores a new fingerprint template.
- get_fingerprint(): Searches for a fingerprint match.
- delete_model(ID): Deletes a stored fingerprint template.

[Code I used](https://github.com/PrototypeZone/hardwareproject-ShivMohindruN01558245/blob/main/hardware/firmware/fingerprint_simpletest_rpi.py)

## 3.0 Testing and Results   

The project was tested by enrolling fingerprints, searching for matches and deleting records. with minor issues through firmware debugging and hardware rework. The case and PCB secured the components, ensuring stable operation.

![code3](https://github.com/PrototypeZone/hardwareproject-ShivMohindruN01558245/blob/main/media/code3.png)

## 4.0 References   
