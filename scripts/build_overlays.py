import os, subprocess, shutil, zipfile

AAPT2 = os.environ.get("AAPT2_PATH", "aapt2")
ANDROID_JAR = os.environ.get("ANDROID_JAR", "")
OUT_DIR = "build_overlays"
os.makedirs(OUT_DIR, exist_ok=True)

# Векторные пути для стилей Wi-Fi и Сигнала (Kai, Victor, Sam, Aurora, iOS, AOSP)
WIFI_PATHS = {
    "aosp": [
        "M12,4C7.31,4 3.07,5.9 0,8.98L12,21L24,8.98C20.93,5.9 16.69,4 12,4Z",
        "M12,4C7.31,4 3.07,5.9 0,8.98L12,21L24,8.98C20.93,5.9 16.69,4 12,4Z",
        "M12,8C8.6,8 5.5,9.3 3.2,11.5L12,20.3L20.8,11.5C18.5,9.3 15.4,8 12,8Z",
        "M12,11C9.5,11 7.2,12 5.6,13.6L12,20L18.4,13.6C16.8,12 14.5,11 12,11Z",
        "M12,4C7.31,4 3.07,5.9 0,8.98L12,21L24,8.98C20.93,5.9 16.69,4 12,4Z"
    ],
    "kai": [
        "M12,4.5C7.5,4.5 3.4,6.3 0.5,9.2L12,20.7L23.5,9.2C20.6,6.3 16.5,4.5 12,4.5ZM12,6.5C15.8,6.5 19.3,8 21.8,10.5L12,20.3L2.2,10.5C4.7,8 8.2,6.5 12,6.5Z",
        "M12,14.5L7.5,10C8.8,8.9 10.3,8.3 12,8.3C13.7,8.3 15.2,8.9 16.5,10L12,14.5Z",
        "M12,16.5L5.5,10C7.3,8.5 9.6,7.5 12,7.5C14.4,7.5 16.7,8.5 18.5,10L12,16.5Z",
        "M12,18.5L3.5,10C5.8,8.1 8.8,6.8 12,6.8C15.2,6.8 18.2,8.1 20.5,10L12,18.5Z",
        "M12,4.5C7.5,4.5 3.4,6.3 0.5,9.2L12,20.7L23.5,9.2C20.6,6.3 16.5,4.5 12,4.5Z"
    ],
    "victor": [
        "M12,5L2,15L4,17L12,9L20,17L22,15L12,5Z",
        "M12,15L9,18L12,21L15,18L12,15Z",
        "M12,11L6,17L8,19L12,15L16,19L18,17L12,11Z",
        "M12,8L4,16L6,18L12,12L18,18L20,16L12,8Z",
        "M12,5L2,15L4,17L12,9L20,17L22,15L12,5ZM12,11L6,17L8,19L12,15L16,19L18,17L12,11ZM12,16L10,18L12,20L14,18L12,16Z"
    ],
    "sam": [
        "M2,9C7.5,4 16.5,4 22,9L20.5,10.5C15.8,6.2 8.2,6.2 3.5,10.5L2,9Z",
        "M9.5,16.5C11,15.2 13,15.2 14.5,16.5L12,19L9.5,16.5Z",
        "M7,14C9.8,11.5 14.2,11.5 17,14L15.5,15.5C13.5,13.7 10.5,13.7 8.5,15.5L7,14Z",
        "M4.5,11.5C8.6,7.8 15.4,7.8 19.5,11.5L18,13C14.7,10 9.3,10 6,13L4.5,11.5Z",
        "M2,9C7.5,4 16.5,4 22,9L20.5,10.5C15.8,6.2 8.2,6.2 3.5,10.5L2,9ZM4.5,11.5C8.6,7.8 15.4,7.8 19.5,11.5L18,13C14.7,10 9.3,10 6,13L4.5,11.5ZM7,14C9.8,11.5 14.2,11.5 17,14L15.5,15.5C13.5,13.7 10.5,13.7 8.5,15.5L7,14ZM9.5,16.5C11,15.2 13,15.2 14.5,16.5L12,19L9.5,16.5Z"
    ],
    "ios": [
        "M12,5C7.6,5 3.6,6.8 0.7,9.7L2.3,11.3C4.8,8.8 8.2,7.3 12,7.3C15.8,7.3 19.2,8.8 21.7,11.3L23.3,9.7C20.4,6.8 16.4,5 12,5Z",
        "M12,15.5C10.6,15.5 9.4,16.1 8.5,17L12,20.5L15.5,17C14.6,16.1 13.4,15.5 12,15.5Z",
        "M12,12C9.6,12 7.5,13 5.9,14.5L7.5,16.1C8.7,15 10.3,14.3 12,14.3C13.7,14.3 15.3,15 16.5,16.1L18.1,14.5C16.5,13 14.4,12 12,12Z",
        "M12,8.5C8.6,8.5 5.5,9.9 3.3,12.1L4.9,13.7C6.7,11.9 9.2,10.8 12,10.8C14.8,10.8 17.3,11.9 19.1,13.7L20.7,12.1C18.5,9.9 15.4,8.5 12,8.5Z",
        "M12,5C7.6,5 3.6,6.8 0.7,9.7L2.3,11.3C4.8,8.8 8.2,7.3 12,7.3C15.8,7.3 19.2,8.8 21.7,11.3L23.3,9.7C20.4,6.8 16.4,5 12,5ZM12,8.5C8.6,8.5 5.5,9.9 3.3,12.1L4.9,13.7C6.7,11.9 9.2,10.8 12,10.8C14.8,10.8 17.3,11.9 19.1,13.7L20.7,12.1C18.5,9.9 15.4,8.5 12,8.5ZM12,12C9.6,12 7.5,13 5.9,14.5L7.5,16.1C8.7,15 10.3,14.3 12,14.3C13.7,14.3 15.3,15 16.5,16.1L18.1,14.5C16.5,13 14.4,12 12,12ZM12,15.5C10.6,15.5 9.4,16.1 8.5,17L12,20.5L15.5,17C14.6,16.1 13.4,15.5 12,15.5Z"
    ]
}

SIGNAL_PATHS = {
    "aosp": [
        "M2,22H22V2L2,22Z",
        "M2,22H9V15L2,22Z",
        "M2,22H13V11L2,22Z",
        "M2,22H17V7L2,22Z",
        "M2,22H22V2L2,22Z"
    ],
    "kai": [
        "M3,18H6V21H3V18ZM8,15H11V21H8V15ZM13,11H16V21H13V11ZM18,6H21V21H18V6Z",
        "M3,18H6V21H3V18Z",
        "M3,18H6V21H3V18ZM8,15H11V21H8V15Z",
        "M3,18H6V21H3V18ZM8,15H11V21H8V15ZM13,11H16V21H13V11Z",
        "M3,18H6V21H3V18ZM8,15H11V21H8V15ZM13,11H16V21H13V11ZM18,6H21V21H18V6Z"
    ],
    "victor": [
        "M2,20H5V22H2V20ZM7,16H10V22H7V16ZM12,12H15V22H12V12ZM17,7H20V22H17V7Z",
        "M2,17H5V22H2V17Z",
        "M2,17H5V22H2V17ZM7,14H10V22H7V14Z",
        "M2,17H5V22H2V17ZM7,14H10V22H7V14ZM12,10H15V22H12V10Z",
        "M2,17H5V22H2V17ZM7,14H10V22H7V14ZM12,10H15V22H12V10ZM17,5H20V22H17V5Z"
    ],
    "ios": [
        "M3,16C3,15.4 3.4,15 4,15H5C5.6,15 6,15.4 6,16V20C6,20.6 5.6,21 5,21H4C3.4,21 3,20.6 3,20V16Z",
        "M3,15C3,14.4 3.4,14 4,14H5C5.6,14 6,14.4 6,15V20C6,20.6 5.6,21 5,21H4C3.4,21 3,20.6 3,20V15Z",
        "M3,15H6V21H3V15ZM8,12H11V21H8V12Z",
        "M3,15H6V21H3V15ZM8,12H11V21H8V12ZM13,9H16V21H13V9Z",
        "M3,15H6V21H3V15ZM8,12H11V21H8V12ZM13,9H16V21H13V9ZM18,5H21V21H18V5Z"
    ]
}

def make_vector(path_data, alpha="1.0"):
    return f'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF" android:fillAlpha="{alpha}" android:pathData="{path_data}"/>
</vector>'''

def build_rro(pkg_name, target_pkg, res_files):
    base = os.path.join("tmp_rro", pkg_name)
    if os.path.exists(base): shutil.rmtree(base)
    os.makedirs(os.path.join(base, "res"), exist_ok=True)
    manifest = f'''<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="{pkg_name}">
    <overlay android:targetPackage="{target_pkg}" android:isStatic="false" android:priority="999"/>
    <application android:hasCode="false"/>
</manifest>'''
    with open(os.path.join(base, "AndroidManifest.xml"), "w") as f:
        f.write(manifest)
    for rel_path, content in res_files.items():
        full = os.path.join(base, "res", rel_path)
        os.makedirs(os.path.dirname(full), exist_ok=True)
        with open(full, "w") as f:
            f.write(content)
    flat_zip = os.path.join(base, "res.zip")
    subprocess.run([AAPT2, "compile", "--dir", os.path.join(base, "res"), "-o", flat_zip], check=True)
    apk_out = os.path.join(OUT_DIR, f"{pkg_name}.apk")
    cmd = [AAPT2, "link", "--min-sdk-version", "34", "--target-sdk-version", "36", "-o", apk_out, "--manifest", os.path.join(base, "AndroidManifest.xml"), flat_zip]
    if ANDROID_JAR and os.path.exists(ANDROID_JAR):
        cmd.extend(["-I", ANDROID_JAR])
    subprocess.run(cmd, check=True)
    print(f"Built RRO: {apk_out}")

# 1. Собираем Wi-Fi оверлеи
for style, paths in WIFI_PATHS.items():
    files = {}
    for lvl in range(5):
        alpha = "0.35" if lvl == 0 else "1.0"
        xml = make_vector(paths[lvl], alpha)
        files[f"drawable/stat_sys_wifi_signal_{lvl}.xml"] = xml
        files[f"drawable/ic_wifi_signal_{lvl}.xml"] = xml
    build_rro(f"com.tecremix.overlay.wifi.{style}", "com.android.systemui", files)

# 2. Собираем Signal оверлеи
for style, paths in SIGNAL_PATHS.items():
    files = {}
    for lvl in range(5):
        alpha = "0.35" if lvl == 0 else "1.0"
        xml = make_vector(paths[lvl], alpha)
        files[f"drawable/stat_sys_signal_{lvl}.xml"] = xml
        files[f"drawable/stat_sys_signal_{lvl}_fully.xml"] = xml
    build_rro(f"com.tecremix.overlay.signal.{style}", "com.android.systemui", files)

# 3. Собираем Glass UI для Settings
glass_colors = '''<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="settingslib_surface_light">#B3FFFFFF</color>
    <color name="settingslib_surface_dark">#B3141418</color>
    <color name="settingslib_background_light">#99F5F5F7</color>
    <color name="settingslib_background_dark">#990E0E12</color>
</resources>'''
build_rro("com.tecremix.overlay.settings.glass", "com.android.settings", {"values/colors.xml": glass_colors})

# Упаковываем все RRO в единый архив
with zipfile.ZipFile("tecremix-rro-overlays.zip", "w", zipfile.ZIP_DEFLATED) as zf:
    for fn in sorted(os.listdir(OUT_DIR)):
        zf.write(os.path.join(OUT_DIR, fn), fn)
print("All RRO overlays packaged into tecremix-rro-overlays.zip")
