# Mobile Status Update
## Recent and current progress

Our group has discussed enclosure updates such that the case design could accommodate all sensors/effectors. The enclosure will be drafted in either Adobe Illustrator or InkScape so that mounting holes, ports, and dimensions align with the VL6180X distance sensor, GPS HAT, fingerprint scanner, and VCNL4040 proximity/lux sensor. This ensures the design is universal across all modules. We also started preliminary redesign of the PCB in KiCad, planning for a layout that centralizes the Raspberry Pi and connects to each sensor via I2C. This will reduce wiring complexity and help keep the prototype organized inside the enclosure. On the software side, hardware to mobile integration continues. As reported earlier, all major sensors (fingerprint, GPS, time-of-flight, proximity/lux) are working on the Raspberry Pi wk02hardware. Data will be streamed to Firebase and displayed in the Android app with real-time status when we are done.

## Problems and hyperlinks/urls to potential solutions

The key issue remains related to hardware substitution. As noted in the hardware update, the RGB keypad was replaced with a GPS tracker module, since the keypad did not fit the project’s functionality. The GPS board (Adafruit GPS HAT PI A+/B+/PI 2) requires testing for consistent signal lock and correct UART wiring. [GPS product page](https://www.digikey.ca/en/products/detail/adafruit-industries-llc/2324/5356876) DigiKey Adafruit GPS HAT Other than this, the main problems are mechanical such as ensuring the enclosure fits all sensors without interference and that the PCB redesign accounts for voltage regulation and I2C pull-ups. These will be handled during enclosure and PCB prototyping.

## Financial
### Expenditures since previous report

Parts kits (x4): ~$400 CAD (Approx. $100 Each)   
Sensors (fingerprint, proximity, time-of-flight, gps): ~$132 CAD   
Miscellaneous components: ~$50 CAD   

### Planned future expenses
GPS tracker module: ~$45 CAD   
Materials for food truck replica (presentation/demo): ~$100 CAD   
PCB prototyping and enclosure printing costs: TBD (likely under $100 CAD combined)   
