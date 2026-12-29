import os, zipfile, subprocess, shutil, glob, re

BUILD_TOOLS = sorted(glob.glob(os.path.join(os.environ["ANDROID_HOME"], "build-tools", "*")))[-1]
ANDROID_JAR = os.path.join(os.environ["ANDROID_HOME"], "platforms", "android-35", "android.jar")

def repack_with_metainfo(src_dir, metainfo_apk, out_apk):
    meta_dir = src_dir + "_meta"
    if os.path.exists(meta_dir): shutil.rmtree(meta_dir)
    with zipfile.ZipFile(metainfo_apk) as zm:
        for item in zm.namelist():
            if item.startswith("META-INF/"):
                zm.extract(item, meta_dir)
    dst_meta = os.path.join(src_dir, "META-INF")
    if os.path.exists(dst_meta): shutil.rmtree(dst_meta)
    shutil.copytree(os.path.join(meta_dir, "META-INF"), dst_meta)
    raw_zip = out_apk + ".raw"
    with zipfile.ZipFile(raw_zip, "w", zipfile.ZIP_DEFLATED) as zout:
        for root, _, files in os.walk(src_dir):
            for fn in sorted(files):
                full = os.path.join(root, fn)
                rel = os.path.relpath(full, src_dir)
                comp = zipfile.ZIP_STORED if rel.endswith((".arsc", ".so", ".dex")) else zipfile.ZIP_DEFLATED
                zout.write(full, rel, compress_type=comp)
    subprocess.run([os.path.join(BUILD_TOOLS, "zipalign"), "-f", "-p", "4", raw_zip, out_apk], check=True)
    os.remove(raw_zip)

subprocess.run(["java", "-jar", "smali_libs/apktool.jar", "d", "-f", "-s", "base_apks/Settings.apk", "-o", "build_tmp/settings_dec"], check=True)
hdr_path = "build_tmp/settings_dec/res/xml/settings_headers.xml"
with open(hdr_path, "r", encoding="utf-8") as f:
    xml = f.read()

xml = re.sub(r'@\+?([a-z]+)/', r'@*com.android.settings:\1/', xml)

entry = (
    '    <header android:icon="@*com.android.settings:drawable/ic_system_apps_updater" '
    'android:id="@+id/tecremix_settings" '
    'android:title="TecRemix">\n'
    '        <intent android:targetPackage="com.custom.hypermods" '
    'android:targetClass="com.custom.hypermods.MainActivity" />\n'
    '    </header>\n'
)

if "hyperai" in xml.lower():
    xml = re.sub(r'(\s*<header[^>]*hyperai[^>]*>)', '\n' + entry + r'\1', xml, count=1, flags=re.IGNORECASE)
else:
    xml = xml.replace("</preference-headers>", entry + "</preference-headers>")

os.makedirs("overlays/tecremix_settings/res/xml", exist_ok=True)
os.makedirs("overlays/tecremix_settings/res/values", exist_ok=True)
with open("overlays/tecremix_settings/res/xml/settings_headers.xml", "w", encoding="utf-8") as f:
    f.write(xml)
with open("overlays/tecremix_settings/res/values/ids.xml", "w", encoding="utf-8") as f:
    f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <item type="id" name="tecremix_settings" />\n</resources>\n')

subprocess.run([os.path.join(BUILD_TOOLS, "aapt2"), "compile", "--dir", "overlays/tecremix_settings/res", "-o", "build_tmp/settings_rro_res.zip"], check=True)
subprocess.run([os.path.join(BUILD_TOOLS, "aapt2"), "link", "-o", "build_tmp/tecremix_settings.apk", "-I", ANDROID_JAR, "-I", "base_apks/Settings.apk", "--manifest", "overlays/tecremix_settings/AndroidManifest.xml", "build_tmp/settings_rro_res.zip"], check=True)

os.makedirs("out_rom/system_ext/priv-app/TecRemix/lib/arm64", exist_ok=True)
os.makedirs("out_rom/product/overlay", exist_ok=True)

targets = [
    ("TecRemix", "app/build/outputs/apk/release/app-release-unsigned.apk"),
    ("NeoGlassFramework", "build_tmp/neoglass_framework.apk"),
    ("NeoGlassSettings", "build_tmp/tecremix_settings.apk"),
]

for name, apk_src in targets:
    wd = f"build_tmp/{name}_w"
    if os.path.exists(wd): shutil.rmtree(wd)
    with zipfile.ZipFile(apk_src) as z: z.extractall(wd)
    if name == "TecRemix":
        for so in glob.glob(os.path.join(wd, "lib", "arm64-v8a", "*.so")):
            shutil.copy(so, "out_rom/system_ext/priv-app/TecRemix/lib/arm64/")
    dst = "out_rom/system_ext/priv-app/TecRemix/TecRemix.apk" if name == "TecRemix" else f"out_rom/product/overlay/{name}.apk"
    repack_with_metainfo(wd, "base_apks/Settings.apk", dst)
print("CLEAN_ROM_PACKAGED_OK")
