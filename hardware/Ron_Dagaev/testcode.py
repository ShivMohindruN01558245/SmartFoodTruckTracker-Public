import time
import threading
import board
import busio
import adafruit_vl6180x
from gpiozero import LED
from sense_hat import SenseHat

# --------------------
# Global Setup
# --------------------

led = LED(17)
blinking = True
running = True
distance_mm = 0  # Shared sensor value
lock = threading.Lock()

# Sense HAT setup
sense = SenseHat()
sense.set_rotation(180)

TANK_DEPTH_MM = 100  # Max tank height in mm

GREEN = (0, 255, 0)
YELLOW = (255, 255, 0)
RED = (255, 0, 0)
BLACK = (0, 0, 0)

# --------------------
# LED Blinking Thread
# --------------------
def led_blink_thread():
    while blinking:
        led.on()
        time.sleep(0.5)
        led.off()
        time.sleep(0.5)
    led.off()

# --------------------
# Sensor Reading Thread
# --------------------
def sensor_read_thread(sensor):
    global distance_mm, running
    while running:
        try:
            dist = sensor.range
            with lock:
                distance_mm = dist
        except Exception as e:
            print(f"Sensor error: {e}")
        time.sleep(0.5)

# --------------------
# Sense HAT Drawing Thread
# --------------------
def draw_water_bar_thread():
    while running:
        with lock:
            dist = distance_mm
        level = max(0, min(8, int(((TANK_DEPTH_MM - dist) / TANK_DEPTH_MM) * 8)))
        if level >= 6:
            color = GREEN
        elif level >= 3:
            color = YELLOW
        else:
            color = RED
        sense.clear()
        for y in range(8):
            if y >= 8 - level:
                sense.set_pixel(3, y, color)
            else:
                sense.set_pixel(3, y, BLACK)
        time.sleep(0.5)

# --------------------
# Init Sensor
# --------------------
i2c = busio.I2C(board.SCL, board.SDA)
try:
    sensor = adafruit_vl6180x.VL6180X(i2c)
    print("VL6180X sensor initialized")
except Exception as e:
    print("Failed to initialize VL6180X sensor:", e)
    led.off()
    exit(1)

# --------------------
# Start Threads
# --------------------
led_thread = threading.Thread(target=led_blink_thread)
sensor_thread = threading.Thread(target=sensor_read_thread, args=(sensor,))
sensehat_thread = threading.Thread(target=draw_water_bar_thread)

led_thread.start()
sensor_thread.start()
sensehat_thread.start()

# --------------------
# Main Loop (or Idle Wait)
# --------------------
try:
    while True:
        with lock:
            print(f"Distance: {distance_mm} mm")
        time.sleep(1)

except KeyboardInterrupt:
    print("\nStopped by user.")

finally:
    # Stop all threads
    blinking = False
    running = False
    led_thread.join()
    sensor_thread.join()
    sensehat_thread.join()
    led.off()
    sense.clear()
    print("Clean exit. LED and Sense HAT off.")


