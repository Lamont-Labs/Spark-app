"""Open the signed-in-free Spark journey on a connected emulator and capture its screens."""

import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.lamontlabs.spark.preview.afterglow"
OUTPUT = Path(__file__).resolve().parents[1] / "app/build/outputs/spark-screens"
OUTPUT.mkdir(parents=True, exist_ok=True)


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=30)


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/spark-window.xml")
    return tuple(ET.fromstring(adb("exec-out", "cat", "/sdcard/spark-window.xml")).iter("node"))


def snapshot(name):
    png = adb("exec-out", "screencap", "-p")
    assert png.startswith(b"\x89PNG\r\n\x1a\n")
    (OUTPUT / (name + ".png")).write_bytes(png)


def locate(label, scroll=False):
    for attempt in range(10):
        tree = nodes()
        for node in reversed(tree):
            labels = (node.get("text", ""), node.get("content-desc", ""))
            if node.get("package") == PACKAGE and any(label.casefold() == line.casefold() for value in labels for line in value.splitlines()):
                return node
        if scroll and attempt >= 1:
            screen = next((x for x in tree if x.get("package") == PACKAGE), None)
            if screen is not None:
                x0, y0, x1, y1 = map(int, re.findall(r"\d+", screen.get("bounds", "")))
                x = str((x1 + x0) // 2)
                adb("shell", "input", "swipe", x, str(y0 + (y1-y0)*3//4), x, str(y0 + (y1-y0)//4), "280")
        time.sleep(.5)
    snapshot("unexpected-screen")
    raise AssertionError(f"Spark did not display {label!r}")


def press(label, scroll=False):
    x0, y0, x1, y1 = map(int, re.findall(r"\d+", locate(label, scroll).get("bounds")))
    adb("shell", "input", "tap", str((x1+x0)//2), str((y1+y0)//2))
    time.sleep(.6)


if __name__ == "__main__":
    adb("shell", "pm", "clear", PACKAGE)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/com.lamontlabs.spark.MainActivity")
    time.sleep(2)
    snapshot("01-welcome")
    press("Skip introduction", scroll=True)
    locate("Affirm")
    snapshot("02-today")
    press("Affirm")
    locate("Next affirmation", scroll=True)
    snapshot("03-affirmations")
    press("Next affirmation")
    locate("Previous affirmation")
    snapshot("04-next-card")
    press("Journal")
    snapshot("05-journal")
    press("You")
    snapshot("06-progress")
    assert adb("shell", "pidof", PACKAGE).strip()
