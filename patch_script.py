import re

with open(r"D:\App Factory\apps\shot-dial\generate_i18n.py", "r", encoding="utf-8") as f:
    code = f.read()

old = '    "fr": {\n        "title": "ShotDial : Espresso & Pour-Over",'
new = '    "fr": {\n        "title": "ShotDial : Café & Espresso",'

assert old in code, "old not found"
code = code.replace(old, new)

with open(r"D:\App Factory\apps\shot-dial\generate_i18n.py", "w", encoding="utf-8") as f:
    f.write(code)
print("Successfully updated generate_i18n.py via write_file script")
