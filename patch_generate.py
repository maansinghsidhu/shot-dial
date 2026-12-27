path = r"D:\App Factory\apps\shot-dial\generate_i18n.py"
with open(path, "r", encoding="utf-8") as f:
    text = f.read()

old = '''    "fr": {
        "app_name": "ShotDial",
        "hud_subtitle": "Laboratoire d'Extraction Darkroom &amp; Microns",'''

new = '''    "fr": {
        "app_name": "ShotDial",
        "hud_subtitle": "Laboratoire d'Extraction Café &amp; Microns",'''

assert old in text, "old not found"
text = text.replace(old, new, 1)

# Also let's fix fr title if it's there
old_title = '"title": "ShotDial : Espresso & Pour-Over"'
new_title = '"title": "ShotDial : Espresso & Filtre"'
if old_title in text:
    text = text.replace(old_title, new_title)

with open(path, "w", encoding="utf-8") as f:
    f.write(text)

print("Successfully patched generate_i18n.py!")
