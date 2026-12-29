#!/data/data/com.termux/files/usr/bin/bash
ROOT="/data/data/com.termux/files/home/HyperMods"
SRC="$ROOT/work/sys_src"
ORIG="$ROOT/work/sys_orig"
APKED="/data/data/com.termux/files/usr/share/apktool/APKEditor.jar"
OUT="$ROOT/11"

if [ ! -d "$SRC/MiuiHome" ]; then
  echo "Декомпиляция MiuiHome..."
  su -c "cp /product/priv-app/MiuiHome/MiuiHome.apk $ORIG/"
  java -jar "$APKED" d -i "$ORIG/MiuiHome.apk" -o "$SRC/MiuiHome" > "$OUT/decompile_home.log" 2>&1
fi

EXCL='^(android|androidx|com/android|com/google|com/airbnb|kotlin|kotlinx|org/|javax|dalvik|sun|java|miui|miuіx|miuix|com/miui|com/xiaomi|dagger)/'

find "$SRC/MiuiHome/smali" -mindepth 2 -maxdepth 3 -type d 2>/dev/null | sed -E 's|.*/classes[0-9]*/||' | sort -u > "$OUT/miuihome_all.txt"
find "$SRC/MiuiSystemUI/smali" -mindepth 2 -maxdepth 3 -type d 2>/dev/null | sed -E 's|.*/classes[0-9]*/||' | sort -u > "$OUT/systemui_all.txt"

grep -Ev "$EXCL" "$OUT/miuihome_all.txt" > "$OUT/miuihome_custom.txt"
grep -Ev "$EXCL" "$OUT/systemui_all.txt" > "$OUT/systemui_custom.txt"

echo "=== СВОДКА ==="
wc -l "$OUT"/*_custom.txt
echo "--- MiuiHome (первые 25) ---"
head -n 25 "$OUT/miuihome_custom.txt"
echo "--- MiuiSystemUI (первые 25) ---"
head -n 25 "$OUT/systemui_custom.txt"
