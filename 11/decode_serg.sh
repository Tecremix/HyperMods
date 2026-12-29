#!/data/data/com.termux/files/usr/bin/bash
ROOT="/data/data/com.termux/files/home/HyperMods"
SRC="$ROOT/work/sys_src"
OUT="$ROOT/11"

echo "=== ВСЕ КЛЮЧИ kx_ В БАЗЕ ПРОШИВКИ ==="
grep -hiE 'kx_|serg|mods' "$OUT/sys_settings.txt" "$OUT/glob_settings.txt" "$OUT/sec_settings.txt" | sort -u

echo "=== ПОИСК КЛЮЧЕЙ В MiuiSystemUI ==="
find "$SRC/MiuiSystemUI" -name "*.smali" -exec grep -h 'const-string' {} + | grep -iE '"(kx_|mod_|serg|aosp_|custom_|sb_|qs_|ls_|clock_|battery_|net_|icon_)[a-z0-9_]+"' | sed -E 's/.*"([^"]+)".*/\1/' | sort -u > "$OUT/sysui_mod_keys.txt"
echo "Найдено кандидатов в MiuiSystemUI: $(wc -l < "$OUT/sysui_mod_keys.txt")"
head -n 30 "$OUT/sysui_mod_keys.txt"
