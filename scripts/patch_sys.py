import os, re, zipfile, subprocess, shutil, glob

build_tools = sorted(glob.glob(os.path.join(os.environ["ANDROID_HOME"], "build-tools", "*")))[-1]
cp = "app/build/smali/*"

def patch_apk(apk_in, target_smali, next_dex_num, apk_out):
    work = apk_in + "_w"
    if os.path.exists(work): shutil.rmtree(work)
    os.makedirs(work)
    with zipfile.ZipFile(apk_in) as z:
        z.extractall(work)
    patched = False
    for dex in sorted(glob.glob(os.path.join(work, "classes*.dex"))):
        sdir = dex + "_smali"
        subprocess.run(["java", "-cp", cp, "com.android.tools.smali.baksmali.Main", "d", dex, "-o", sdir], check=True)
        sf = os.path.join(sdir, target_smali)
        if os.path.exists(sf):
            txt = open(sf).read()
            m = re.search(r'\.method [^\n]*\bonCreate\(\)V', txt)
            if m:
                idx = m.start()
                ins_pos = txt.find(".locals ", idx)
                if ins_pos == -1:
                    ins_pos = txt.find(".registers ", idx)
                line_end = txt.find("\n", ins_pos) + 1
                hook = "    invoke-static {p0}, Lcom/tecremix/NativeBoot;->init(Landroid/content/Context;)V\n"
                txt = txt[:line_end] + hook + txt[line_end:]
                open(sf, "w").write(txt)
                os.remove(dex)
                subprocess.run(["java", "-cp", cp, "com.android.tools.smali.smali.Main", "a", sdir, "-o", dex], check=True)
                patched = True
                print("Patched:", sf, "method:", m.group(0))
        shutil.rmtree(sdir)
        if patched:
            break
    assert patched, f"Failed to patch {target_smali}"
    shutil.copy("signed_rro/tecremix_loader.dex", os.path.join(work, f"classes{next_dex_num}.dex"))
    raw_zip = apk_out + ".raw"
    with zipfile.ZipFile(raw_zip, "w", zipfile.ZIP_DEFLATED) as zout:
        for root, _, files in os.walk(work):
            for fn in sorted(files):
                full = os.path.join(root, fn)
                rel = os.path.relpath(full, work)
                comp = zipfile.ZIP_STORED if rel.endswith((".arsc", ".so")) else zipfile.ZIP_DEFLATED
                zout.write(full, rel, compress_type=comp)
    subprocess.run([os.path.join(build_tools, "zipalign"), "-f", "-p", "4", raw_zip, apk_out], check=True)

patch_apk("sys_patch/MiuiSystemUI.apk", "com/android/systemui/SystemUIApplication.smali", 5, "sys_patch/out/MiuiSystemUI.apk")
patch_apk("sys_patch/MiuiHome.apk", "com/miui/home/MainApplication.smali", 4, "sys_patch/out/MiuiHome.apk")
