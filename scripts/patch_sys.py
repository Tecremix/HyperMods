import os, re, zipfile, subprocess, shutil, glob

BUILD_TOOLS = sorted(glob.glob(os.path.join(os.environ["ANDROID_HOME"], "build-tools", "*")))[-1]
SMALI_CP = ":".join([j for j in glob.glob("smali_libs/*.jar") if not j.endswith("apktool.jar")])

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

def patch_app_boot(apk_in, candidates, apk_out, stock_settings, optional=False):
    work = apk_in + "_w"
    if os.path.exists(work): shutil.rmtree(work)
    with zipfile.ZipFile(apk_in) as z: z.extractall(work)
    dex_list = sorted(glob.glob(os.path.join(work, "classes*.dex")))
    patched = False
    for dex in dex_list:
        sdir = dex + "_s"
        subprocess.run(["java", "-cp", SMALI_CP, "com.android.tools.smali.baksmali.Main", "d", dex, "-o", sdir], check=True)
        for target_smali in candidates:
            sf = os.path.join(sdir, target_smali)
            if os.path.exists(sf):
                txt = open(sf, encoding="utf-8").read()
                m = re.search(r'\.method [^\n]*\b(onCreate|attachBaseContext)\([^\)]*\)V', txt)
                if m:
                    idx = m.start()
                    ins = txt.find(".locals ", idx)
                    if ins == -1: ins = txt.find(".registers ", idx)
                    line_end = txt.find("\n", ins) + 1
                    hook = "    invoke-static {p0}, Lcom/tecremix/NativeBoot;->init(Landroid/content/Context;)V\n"
                    txt = txt[:line_end] + hook + txt[line_end:]
                    open(sf, "w", encoding="utf-8").write(txt)
                    os.remove(dex)
                    subprocess.run(["java", "-cp", SMALI_CP, "com.android.tools.smali.smali.Main", "a", sdir, "-o", dex], check=True)
                    patched = True
                    print("Patched:", target_smali)
                    break
        shutil.rmtree(sdir)
        if patched: break
    if not patched and not optional:
        raise AssertionError(f"Not found entry in {candidates}")
    if patched:
        next_idx = len(dex_list) + 1
        shutil.copy("build_tmp/tecremix_loader.dex", os.path.join(work, f"classes{next_idx}.dex"))
    repack_with_metainfo(work, stock_settings, apk_out)

def patch_settings_menu(settings_in, settings_out):
    try:
        dec = "build_tmp/settings_dec"
        if os.path.exists(dec): shutil.rmtree(dec)
        subprocess.run(["java", "-jar", "smali_libs/apktool.jar", "d", "-f", "-r", "-s", settings_in, "-o", dec], check=True)
        for root, _, files in os.walk(os.path.join(dec, "res", "xml")):
            for fn in files:
                p = os.path.join(root, fn)
                txt = open(p, encoding="utf-8", errors="ignore").read()
                if "com.xiaomi.aicr" in txt.lower() or "hyper_ai" in txt.lower() or "miui_settings" in fn:
                    if "<PreferenceScreen" in txt and "TecRemix" not in txt:
                        entry = '    <Preference android:title="TecRemix" android:summary="HyperOS 4 Edition • NeoGlass" android:key="tecremix_entry"><intent android:action="com.custom.hypermods.SETTINGS" android:targetPackage="com.custom.hypermods" android:targetClass="com.custom.hypermods.MainActivity" /></Preference>\n'
                        txt = re.sub(r'(<PreferenceScreen[^>]*>\s*)', r'\1' + entry, txt, count=1)
                        open(p, "w", encoding="utf-8").write(txt)
        built = "build_tmp/settings_built.apk"
        subprocess.run(["java", "-jar", "smali_libs/apktool.jar", "b", "--use-aapt2", dec, "-o", built], check=True)
        w = "build_tmp/settings_w"
        if os.path.exists(w): shutil.rmtree(w)
        with zipfile.ZipFile(built) as z: z.extractall(w)
        repack_with_metainfo(w, settings_in, settings_out)
        print("Settings XML patched via apktool")
    except Exception as e:
        print("Apktool Settings fallback to DEX hook:", e)
        patch_app_boot(settings_in, ["com/android/settings/SettingsApplication.smali", "com/android/settings/MiuiSettings.smali"], settings_out, settings_in, optional=True)

os.makedirs("out_rom/system_ext/priv-app/TecRemix", exist_ok=True)
os.makedirs("out_rom/system_ext/priv-app/MiuiSystemUI", exist_ok=True)
os.makedirs("out_rom/system_ext/priv-app/Settings", exist_ok=True)
os.makedirs("out_rom/product/priv-app/MiuiHome", exist_ok=True)
os.makedirs("out_rom/product/overlay", exist_ok=True)

patch_app_boot("base_apks/MiuiSystemUI.apk", ["com/android/systemui/SystemUIApplication.smali"], "out_rom/system_ext/priv-app/MiuiSystemUI/MiuiSystemUI.apk", "base_apks/Settings.apk")
patch_app_boot("base_apks/MiuiHome.apk", ["com/miui/home/MainApplication.smali", "com/miui/home/launcher/Application.smali"], "out_rom/product/priv-app/MiuiHome/MiuiHome.apk", "base_apks/Settings.apk")
patch_settings_menu("base_apks/Settings.apk", "out_rom/system_ext/priv-app/Settings/Settings.apk")

for name, apk_src in [("TecRemix", "app/build/outputs/apk/release/app-release-unsigned.apk"), ("NeoGlassFramework", "build_tmp/neoglass_framework.apk")]:
    wd = f"build_tmp/{name}_w"
    if os.path.exists(wd): shutil.rmtree(wd)
    with zipfile.ZipFile(apk_src) as z: z.extractall(wd)
    dst = "out_rom/system_ext/priv-app/TecRemix/TecRemix.apk" if name == "TecRemix" else f"out_rom/product/overlay/{name}.apk"
    repack_with_metainfo(wd, "base_apks/Settings.apk", dst)
print("ALL_PATCHED_SUCCESSFULLY")
