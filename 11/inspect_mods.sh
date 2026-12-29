#!/data/data/com.termux/files/usr/bin/bash
ROOT="/data/data/com.termux/files/home/HyperMods"
SRC="$ROOT/work/sys_src"
OUT="$ROOT/11"

{
  echo "=== КОД SergSettingsHelper.smali ==="
  find "$SRC/MiuiHome" -name "SergSettingsHelper.smali" -exec cat {} +
  echo "=== ВСЕ СТРОКОВЫЕ КЛЮЧИ В com/kx/home И com/mods/center ==="
  find "$SRC/MiuiHome" \( -path "*/com/kx/home/*" -o -path "*/com/mods/center/*" \) -name "*.smali" -exec grep -h 'const-string' {} + | grep -E '"[a-zA-Z0-9_.-]{4,}"' | sed -E 's/.*"([^"]+)".*/\1/' | sort -u
} > "$OUT/home_helpers.txt"

echo "--- Строк в home_helpers.txt: $(wc -l < "$OUT/home_helpers.txt") ---"
head -n 45 "$OUT/home_helpers.txt"
