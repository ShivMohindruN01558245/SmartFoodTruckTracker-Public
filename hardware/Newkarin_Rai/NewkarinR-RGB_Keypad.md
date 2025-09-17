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

The Raspberry Pi 4 is a Broadcom based development platform widely used in embedded systems and Internet of Things projects to this capable processing power and support of GPIO. This project demonstrates how to integrate an Adafruit RGB Matrix Driver[^2] and a 4x4 Button Keypad with a Raspberry Pi 4, adding functionality to control an RGB matrix using button inputs. The Sense Hat was included as a potential expansion modulle for additional sensing capabilities. Although the original design was intended to mount components on a custom PCB, hardware issues led to directly connecting the devices to the Raspberry Pi, bypassing the PCB.
[^2]: Adafruit RGB Driver: Industries, A. (n.d.). Adafruit NeoTrellis RGB driver PCB for 4x4 Keypad. adafruit industries blog RSS. https://www.adafruit.com/product/3954 

Adafruit RGB Matrix Driver
The Adafruit RGB Matrix Driver is a hardware module designed to simplify controlling RGB LED matrices. It communicates with a host device like the Raspberry Pi over GPIO or I2C. This enables easy programming of colorful and dynamic visual displays without complex circuit design.

4x4 Button Keypad
The 4x4 Button Keypad is a compact input device featuring 16 buttons arranged in a grid. It connects to a microcontroller or Raspberry Pi through GPIO pins and is often used for numeric entry, custom controls, or menu navigation in projects. Its small size and straightforward integration make it ideal for interactive systems. 

![Alt text](https://github.com/PrototypeZone/hardwareproject-NewkarinRai/blob/main/media/IMG_1817.jpg)



## 2.0 Added functionality   

This project integrates an RGB Matrix Driver and a 4x4 Button Keypad with the Raspberry Pi 4, enabling control of the driver through user input. These additions enhance the Raspberry Pi's interactivity and visual feedback capabilities, making it suitable for simple applications like display systems or input driven games. 

![RGB Driver](https://github.com/PrototypeZone/hardwareproject-NewkarinRai/blob/main/media/RGB%20driver.jpg)

![Button Keypad](https://github.com/PrototypeZone/hardwareproject-NewkarinRai/blob/main/media/button%20keypad.jpg)

### 2.1 Sensor/Effector purchase   

The key components purchased for this project are: 

[DigiKey](https://github.com/PrototypeZone/hardwareproject-NewkarinRai/blob/main/media/DigiKey.csv)

Adafruit RGB Matrix Driver[^5]
[^5]: Industries, A. (n.d.-a). Adafruit NeoTrellis RGB driver PCB for 4x4 Keypad. adafruit industries blog RSS. https://www.adafruit.com/product/3954 
Used to control RGB matrices.

4x4 Button Keypad [^6]
[^6]: Industries, A. (n.d.-b). Silicone elastomer 4x4 button keypad - for 3mm LEDs. adafruit industries blog RSS. https://www.adafruit.com/product/1611 
Enables user interaction by sending input signals to the Raspberry Pi.

STEMMA Cable - 4 pin JST-PH 2mm Cable-Female/Female - 150mm/6" Long: Industries, A. (n.d.-c). Stemma cable[^4]
[^4]: STEMMA Cable - 4 pin JST-PH 2mm Cable-Female/Female - 150mm/6" Long: Industries, A. (n.d.-c). Stemma cable - 4 pin JST-ph 2mm cable–female/female. adafruit industries blog RSS. https://www.adafruit.com/product/3568 

Cable needed to connect to the Matrix Driver to the PCB. 

These components were selected due to their compatibility with the Raspberry Pi GPIO interface and their support for Python based libraries.

### 2.2 PCB design and soldering   

A custom PCB was designed to conect the Raspberry Pi 4, the RGB Matrix Driver, and the 4x4 Keypad which connects to the RGB Matrix Driver. A stacker is used to connect the Raspberry Pi 4 at the very bottom and stacker to connect to the PCB and then Sense Hat at the top.

The PCB was manufactured and assembled with the following steps:

1. Schematic Design: Created using KiCad Software.
2. PCB Layout: LED, QWIC connector, 2.2k Resistor, 220 Resistor, 2N4124 Connector, Stacker
3. Soldering: Componens were soldered manually using a soldering Iron.
4. Verification: All connections were tested with a multimeter.

Here's the KiCad [file](pcb/):

![PCB](https://github.com/PrototypeZone/hardwareproject-NewkarinRai/blob/main/media/PCB.png)

### 2.3 Case design and assembly   

A 3D printed case was designed to house the Raspberry Pi, PCB, RGB Matrix Driver, and 4x4 Button Keypad

Case features: 

1. Ventilation: Spaces were made to prevent overheating of the Raspberry Pi.
2. Access Ports: Openings for power, HDMI, and USB connections
3. Mounting Points: Screw holes aligned with the PCB mounting points.

Due to hardware issues with the PCB, the case assembly was simplified, and the components were mounted directly onto the Raspberry Pi.[^3]
[^3]: Ada, Lady. (n.d.). Adafruit Neotrellis. Adafruit Learning System. https://learn.adafruit.com/adafruit-neotrellis 

### 2.4 Firmware development and use   

The firmware was developed in Python, courtesy of Adafruit Projects. Libraries provided by Adafrut for GPIO and matrix control. 

Key functionalities: 
1. Matrix Control: Sending data to the RGB driver to light up specific LEDs.
2. Keypad Input Handling: Detecting button presses and translating them into commands for the RGB matrix.

Only change made to the Python firmware was the detection of which button is pressed to the terminal.

print("event.number");

RGB Matrix Driver address is 0x2e. Means the driver is functional and connected.

![I2C Detect](https://github.com/PrototypeZone/hardwareproject-NewkarinRai/blob/main/media/i2c%20detect.png)



Libraries installed system wide.

pip3 install adafruit-circuitpython-neotrellis

## 3.0 Testing and Results   

The system was tested for the following:

* Button Inputs: All 16 keys on the keypad were tested, confirming the input detection works.
* RGB Output: The RGB matrix displayed the expected patterns corresponding to button inputs.
  
* In the code, it is possible to change colors of the RGB Matrix and confirm that it works.
RED = (255, 0, 0)
YELLOW = (255, 150, 0)
GREEN = (0, 255, 0)
CYAN = (0, 255, 255)
BLUE = (0, 0, 255)
PURPLE = (180, 0, 255)

The following are the color options. 

The original goal of integrating the PCB failed due to design errors, but the project achieved full functionality through direct connections.

![Terminal](https://github.com/PrototypeZone/hardwareproject-NewkarinRai/blob/main/media/Terminal.png)

## 4.0 References   
 
