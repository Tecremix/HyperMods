import os, zipfile, subprocess, shutil, glob

BUILD_TOOLS = sorted(glob.glob(os.path.join(os.environ["ANDROID_HOME"], "build-tools", "*")))[-1]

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

os.makedirs("out_rom/system_ext/priv-app/TecRemix/lib/arm64", exist_ok=True)
os.makedirs("out_rom/product/overlay", exist_ok=True)

for name, apk_src in [("TecRemix", "app/build/outputs/apk/release/app-release-unsigned.apk"), ("NeoGlassFramework", "build_tmp/neoglass_framework.apk")]:
    wd = f"build_tmp/{name}_w"
    if os.path.exists(wd): shutil.rmtree(wd)
    with zipfile.ZipFile(apk_src) as z: z.extractall(wd)
    if name == "TecRemix":
        for so in glob.glob(os.path.join(wd, "lib", "arm64-v8a", "*.so")):
            shutil.copy(so, "out_rom/system_ext/priv-app/TecRemix/lib/arm64/")
    dst = "out_rom/system_ext/priv-app/TecRemix/TecRemix.apk" if name == "TecRemix" else f"out_rom/product/overlay/{name}.apk"
    repack_with_metainfo(wd, "base_apks/Settings.apk", dst)
print("CLEAN_ROM_PACKAGED_OK")
