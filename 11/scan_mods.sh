#!/data/data/com.termux/files/usr/bin/bash
ROOT="/data/data/com.termux/files/home/HyperMods"
SRC="$ROOT/work/sys_src"
OUT="$ROOT/11"

{
  echo "=== ХВОСТ MiuiHome ==="
  tail -n +26 "$OUT/miuihome_custom.txt"
  echo "=== КЛАССЫ В МОДАХ MiuiHome ==="
  find "$SRC/MiuiHome/smali" -type f \( -path "*/com/mods/*" -o -path "*/com/aios/*" -o -path "*/com/example/*" -o -path "*/com/github/*" -o -path "*/com/kx/*" \) | sed -E 's|.*/classes[0-9]*/||' | sort
  echo "=== ПОДПАПКИ В MiuiSystemUI ==="
  find "$SRC/MiuiSystemUI/smali" -type d | sed -E 's|.*/classes[0-9]*/||' | grep -E '^(com|ru|org|net|io|me|dev|app|mod|hyper|custom)/' | grep -Ev '^(com/(android|google|miui|xiaomi|airbnb|tencent|bytedance|qualcomm|mediatek)|org/(intellij|jetbrains|w3c|xmlpull|json|apache))(/|$)' | cut -d'/' -f1-3 | sort -u
} > "$OUT/mods_found.txt"

head -n 45 "$OUT/mods_found.txt"
echo "--- Всего строк: $(wc -l < "$OUT/mods_found.txt") ---"
