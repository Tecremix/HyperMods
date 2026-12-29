#!/data/data/com.termux/files/usr/bin/bash
ROOT="/data/data/com.termux/files/home/HyperMods"
SRC="$ROOT/work/sys_src"
OUT="$ROOT/11"

{
  echo "=== СТРУКТУРА MiuiSystemUI ==="
  ls -la "$SRC/MiuiSystemUI"
  echo "=== КЛЮЧИ НАСТРОЕК В com/kx/home И com/mods/center ==="
  grep -rn 'const-string' "$SRC/MiuiHome/smali"/*/com/kx/home/ "$SRC/MiuiHome/smali"/*/com/mods/center/ 2>/dev/null | grep -E '"[a-z0-9_]{4,}"' | sed -E 's/.*"([a-z0-9_]+)".*/\1/' | sort -u
} > "$OUT/kx_keys.txt"

echo "Всего уникальных ключей найдено: $(wc -l < "$OUT/kx_keys.txt")"
head -n 45 "$OUT/kx_keys.txt"
