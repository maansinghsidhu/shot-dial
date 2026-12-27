import os

path = r"D:\App Factory\apps\shot-dial\generate_i18n.py"
with open(path, "r", encoding="utf-8") as f:
    text = f.read()

# Let's inspect where 'fr' is
idx = text.find('"fr": {')
if idx != -1:
    print("Found 'fr' at index", idx)
    print(text[idx:idx+200])
else:
    print("'fr' not found")
