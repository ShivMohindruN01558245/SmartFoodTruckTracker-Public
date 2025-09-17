# -*- coding: utf-8 -*-
import time
import board
import busio
import adafruit_vcnl4040
import RPi.GPIO as GPIO
from sense_hat import SenseHat

# === LED GPIO ===
LED_GPIO = 17
GPIO.setmode(GPIO.BCM)
GPIO.setup(LED_GPIO, GPIO.OUT)
GPIO.output(LED_GPIO, GPIO.LOW)

# === Sensor (VNCL4040) ===
i2c = busio.I2C(board.SCL, board.SDA)
sensor = adafruit_vcnl4040.VCNL4040(i2c)

# === Sense HAT ===
sense = SenseHat()
sense.set_rotation(180)  # Flip the display upside down
sense.clear()

# === Fixed Proximity Threshold (for bar scaling only) ===
THRESHOLD = 170

# Display config
BAR_X = 3            # x-position for the bar (two-pixel wide)
BAR_WIDTH = 2
MATRIX_SIZE = 8

# Colors
WHITE = (255, 255, 255)
RED = (255, 0, 0)

# Place the visual threshold as a double red line lower (about 62.5% up)
LINE_FRACTION = 0.625
THRESH_Y = int((1.0 - LINE_FRACTION) * (MATRIX_SIZE - 1))  # primary line

# Convert the red line y-position to the equivalent bar level count.
# y=7 is bottom (1 level), y=6 is 2 levels, ..., y=0 is 8 levels.
VISUAL_THRESHOLD_LEVELS = (MATRIX_SIZE - THRESH_Y2)

def clamp(v, lo, hi):
    return max(lo, min(hi, v))

def value_to_levels(value, full_scale):
    """Map value [0..full_scale] to 0..8 LED rows (bottom-up)."""
    if full_scale <= 0:
        return 0
    frac = clamp(value / float(full_scale), 0.0, 1.0)
    return int(round(frac * MATRIX_SIZE))

def draw_bar_and_threshold(levels):
    sense.clear()

    # Draw white bar from bottom up
    for x in range(BAR_X, BAR_X + BAR_WIDTH):
        for i in range(levels):
            y = (MATRIX_SIZE - 1) - i  # bottom-up
            if 0 <= x < MATRIX_SIZE and 0 <= y < MATRIX_SIZE:
                sense.set_pixel(x, y, WHITE)

    # Draw two horizontal red lines for the visual threshold
    for x in range(MATRIX_SIZE):
        sense.set_pixel(x, THRESH_Y, RED)

print("VNCL4040 -> Sense HAT (white bar, red line threshold, rotated 180)")
print(f"Visual threshold lines at rows y={THRESH_Y} and y={THRESH_Y2}; LED turns ON when levels >= {VISUAL_THRESHOLD_LEVELS}")

try:
    while True:
        prox = sensor.proximity
        levels = value_to_levels(prox, THRESHOLD)

        # LED logic — turns ON when bar crosses the double red line
        led_on = levels >= VISUAL_THRESHOLD_LEVELS
        GPIO.output(LED_GPIO, GPIO.HIGH if led_on else GPIO.LOW)

        draw_bar_and_threshold(levels)

        print(f"Proximity: {prox:5d} | Levels: {levels}/8 | LED: {'ON' if led_on else 'off'}")
        time.sleep(0.1)

except KeyboardInterrupt:
    print("Stopping...")

finally:
    GPIO.output(LED_GPIO, GPIO.LOW)
    GPIO.cleanup()
    sense.clear()
