#!/data/data/com.termux/files/usr/bin/bash
ROOT="/data/data/com.termux/files/home/HyperMods"
SRC="$ROOT/work/sys_src"
OUT="$ROOT/11"

python3 - << 'PY' > "$OUT/kx_decoded.txt"
import glob, re

files = glob.glob(f"{SRC}/MiuiHome/**/SergSettingsHelper.smali", recursive=True) + \
        glob.glob(f"{SRC}/MiuiHome/**/Kx*.smali", recursive=True) + \
        glob.glob(f"{SRC}/MiuiHome/**/CachedSettings*.smali", recursive=True)

for f in files:
    txt = open(f, errors="ignore").read()
    arrs = re.findall(r':array_\w+\s+\.array-data 2\s+(.*?)\.end array-data', txt, re.S)
    xors = [int(x, 16) for x in re.findall(r'xor-int/lit16\s+\w+,\s*\w+,\s*(0x[0-9a-fA-F]+)', txt)]
    if arrs:
        print(f"FILE: {f.split('/smali')[-1]}")
        for a in arrs:
            vals = [int(v.rstrip('S'), 16) for v in re.findall(r'0x[0-9a-fA-F]+S', a)]
            for key in (xors if xors else [0x75a]):
                s = "".join(chr(v ^ key) for v in vals if 32 <= (v ^ key) < 127)
                if len(s) >= 4:
                    print(f"  [xor {hex(key)}] {s}")
PY

echo "=== РАСШИФРОВАННЫЕ КЛЮЧИ ЛАУНЧЕРА ==="
head -n 35 "$OUT/kx_decoded.txt"
echo "=== ПАПКИ В work/ (ищем исходники Tecremix) ==="
ls -la "$ROOT/work"
