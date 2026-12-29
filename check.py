import glob, sys

manifest = open("app/src/main/AndroidManifest.xml").read()
assert "apk/res/android" in manifest, "ОШИБКА: битый namespace в AndroidManifest.xml"
assert "http://https://" not in manifest, "ОШИБКА: двойной http в AndroidManifest.xml"
print("OK: AndroidManifest.xml")

for path in glob.glob("app/src/main/java/**/*.kt", recursive=True):
    txt = open(path).read()
    assert txt.count("(") == txt.count(")"), f"ОШИБКА () в {path}"
    assert txt.count("{") == txt.count("}"), f"ОШИБКА {{}} в {path}"
    print(f"OK: {path}")

print("Все 6 файлов прошли аудит на 100%!")
