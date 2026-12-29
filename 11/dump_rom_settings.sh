#!/data/data/com.termux/files/usr/bin/bash
OUT="/data/data/com.termux/files/home/HyperMods/11"

su -c "settings list system" > "$OUT/sys_settings.txt"
su -c "settings list global" > "$OUT/glob_settings.txt"
su -c "settings list secure" > "$OUT/sec_settings.txt"

echo "=== МОДОВЫЕ КЛЮЧИ В SYSTEM (kx / mod / serg / custom / hyper / aosp) ==="
grep -iE '^(kx_|mod_|serg|custom|hyper|aosp|status_bar|qs_|lockscreen|home_|launcher_|recents_|dock_|blur_|icon_|anim_)' "$OUT/sys_settings.txt" | head -n 45
echo "--- Всего строк: system=$(wc -l < "$OUT/sys_settings.txt"), global=$(wc -l < "$OUT/glob_settings.txt"), secure=$(wc -l < "$OUT/sec_settings.txt") ---"
