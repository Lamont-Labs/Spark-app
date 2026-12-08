"""Exercise the offline affirmation and journal flows on an Android emulator."""

import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.lamontlabs.spark.preview.daily"
OUTPUT = Path(__file__).resolve().parents[1] / "app/build/outputs/spark-screens"
OUTPUT.mkdir(parents=True, exist_ok=True)


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=30)


def nodes():
    path = "/sdcard/spark-window.xml"
    for _ in range(4):
        adb("shell", "rm", "-f", path)
        subprocess.run(["adb", "shell", "uiautomator", "dump", path], capture_output=True, timeout=30)
        try:
            xml = subprocess.run(["adb", "exec-out", "cat", path], capture_output=True, timeout=10).stdout
            hierarchy = tuple(ET.fromstring(xml).iter("node"))
            if hierarchy:
                return hierarchy
        except ET.ParseError:
            pass
        time.sleep(0.4)
    return ()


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


def tap_node(node):
    x0, y0, x1, y1 = map(int, re.findall(r"\d+", node.get("bounds")))
    adb("shell", "input", "tap", str((x1+x0)//2), str((y1+y0)//2))
    time.sleep(.6)


def press(label, scroll=False):
    tap_node(locate(label, scroll))


def start():
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/com.lamontlabs.spark.MainActivity")


def restart():
    adb("shell", "am", "force-stop", PACKAGE)
    start()
    locate("Write a reflection")


def enter_text(text, append=False):
    field = next(node for node in nodes() if node.get("class") == "android.widget.EditText")
    tap_node(field)
    if append:
        adb("shell", "input", "keyevent", "KEYCODE_MOVE_END")
    adb("shell", "input", "text", text.replace(" ", "%s"))
    adb("shell", "input", "keyevent", "KEYCODE_BACK")


if __name__ == "__main__":
    adb("shell", "pm", "clear", PACKAGE)
    start()
    locate("Skip introduction")
    snapshot("01-welcome")
    press("Skip introduction")
    locate("Write a reflection")
    snapshot("02-today")
    press("Affirm")
    locate("Next affirmation")
    snapshot("03-affirmations")
    press("Next affirmation")
    locate("Return to today’s card", scroll=True)
    press("Save affirmation")
    locate("Remove saved affirmation")
    press("Explore")
    press("Calm")
    locate("I can put something down before I pick something up.")
    snapshot("04-explore")
    press("Saved")
    locate("Remove saved affirmation")
    snapshot("05-saved")
    restart()
    press("Affirm")
    locate("Affirmations")
    press("Saved")
    locate("Remove saved affirmation")
    press("Today")
    press("Read affirmations", scroll=True)
    locate("TODAY’S AFFIRMATION", scroll=True)
    press("Journal")
    locate("Your first page")
    snapshot("06-journal")
    press("Write a reflection")
    press("Write gratitude")
    locate("Your reflection")
    snapshot("07-editor")
    journal_text = "Evening light on the water"
    enter_text(journal_text)
    press("Save to journal", scroll=True)
    locate(journal_text, scroll=True)
    press("Reflection options", scroll=True)
    press("Edit reflection")
    enter_text(" after dinner", append=True)
    press("Save changes", scroll=True)
    revised = journal_text + " after dinner"
    locate(revised, scroll=True)
    restart()
    press("Journal")
    locate(revised, scroll=True)
    snapshot("08-saved-reflection")
    press("You")
    locate("Privacy & preferences")
    snapshot("09-progress")
    press("Privacy & preferences")
    locate("Daily reminder", scroll=True)
    snapshot("10-privacy")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    press("Journal")
    press("Reflection options", scroll=True)
    press("Delete reflection")
    locate("Delete this reflection?")
    press("Delete")
    locate("Your first page", scroll=True)
    assert adb("shell", "pidof", PACKAGE).strip()

    font_scale = adb("shell", "settings", "get", "system", "font_scale").decode().strip()
    try:
        adb("shell", "settings", "put", "system", "font_scale", "1.45")
        restart()
        press("Affirm")
        locate("Next affirmation")
        locate("Save affirmation")
        snapshot("11-affirmations-large-text")
        press("Today")
        press("Write a reflection", scroll=True)
        locate("Save to journal")
        snapshot("12-editor-large-text")
    finally:
        if font_scale == "null":
            adb("shell", "settings", "delete", "system", "font_scale")
        else:
            adb("shell", "settings", "put", "system", "font_scale", font_scale)
