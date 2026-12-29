#!/data/data/com.termux/files/usr/bin/bash
ROOT="/data/data/com.termux/files/home/HyperMods"
WORK="$ROOT/work"
SRC="$WORK/sys_src/MiuiSystemUI"
ORIG="$WORK/sys_orig/MiuiSystemUI.apk"
APKED="/data/data/com.termux/files/usr/share/apktool/APKEditor.jar"
MOD="/data/adb/modules/tecremix_customizer/system_ext/priv-app/MiuiSystemUI"

# 1. Создаём класс-хелпер com/tecremix/sysui/ClockHelper.smali + Runnable для секунд
HELPER_DIR="$SRC/smali/classes3/com/tecremix/sysui"
mkdir -p "$HELPER_DIR"

cat << 'SMALI' > "$HELPER_DIR/ClockHelper$TickRunnable.smali"
.class public Lcom/tecremix/sysui/ClockHelper$TickRunnable;
.super Ljava/lang/Object;
.source "ClockHelper.java"
.implements Ljava/lang/Runnable;

.field private final mView:Landroid/widget/TextView;

.method public constructor <init>(Landroid/widget/TextView;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lcom/tecremix/sysui/ClockHelper$TickRunnable;->mView:Landroid/widget/TextView;
    return-void
.end method

.method public run()V
    .locals 3
    iget-object v0, p0, Lcom/tecremix/sysui/ClockHelper$TickRunnable;->mView:Landroid/widget/TextView;
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z
    move-result v1
    if-eqz v1, :cond_end
    instance-of v1, v0, Lcom/android/systemui/statusbar/views/MiuiClock;
    if-eqz v1, :cond_end
    move-object v1, v0
    check-cast v1, Lcom/android/systemui/statusbar/views/MiuiClock;
    invoke-virtual {v1}, Lcom/android/systemui/statusbar/views/MiuiClock;->updateTime()V
    :cond_end
    return-void
.end method
SMALI

cat << 'SMALI' > "$HELPER_DIR/ClockHelper.smali"
.class public Lcom/tecremix/sysui/ClockHelper;
.super Ljava/lang/Object;
.source "ClockHelper.java"

.method public static formatClock(Landroid/widget/TextView;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    .locals 8
    .param p0, "tv"
    .param p1, "orig"

    :try_start_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-virtual {v0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object v1

    # 1. Проверяем clock_seconds (Settings.Secure)
    const-string v2, "clock_seconds"
    const/4 v3, 0x0
    invoke-static {v1, v2, v3}, Landroid/provider/Settings$Secure;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result v2

    new-instance v4, Ljava/util/Date;
    invoke-direct {v4}, Ljava/util/Date;-><init>()V

    if-eqz v2, :cond_no_sec
    invoke-static {v0}, Landroid/text/format/DateFormat;->is24HourFormat(Landroid/content/Context;)Z
    move-result v5
    if-eqz v5, :cond_12h
    const-string v5, "HH:mm:ss"
    goto :goto_fmt_time
    :cond_12h
    const-string v5, "h:mm:ss a"
    :goto_fmt_time
    new-instance v6, Ljava/text/SimpleDateFormat;
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;
    move-result-object v7
    invoke-direct {v6, v5, v7}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V
    invoke-virtual {v6, v4}, Ljava/text/DateFormat;->format(Ljava/util/Date;)Ljava/lang/String;
    move-result-object v5

    # Планируем следующий тик через (1000 - ms % 1000) мс
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v6
    new-instance v3, Lcom/tecremix/sysui/ClockHelper$TickRunnable;
    invoke-direct {v3, p0}, Lcom/tecremix/sysui/ClockHelper$TickRunnable;-><init>(Landroid/widget/TextView;)V
    invoke-virtual {p0, v3}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z
    const-wide/16 v6, 0x3e8
    invoke-virtual {p0, v3, v6, v7}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
    goto :goto_date

    :cond_no_sec
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;
    move-result-object v5

    :goto_date
    # 2. Проверяем alpha_clock_date_style (Settings.System)
    const-string v2, "alpha_clock_date_style"
    const/4 v3, 0x0
    invoke-static {v1, v2, v3}, Landroid/provider/Settings$System;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result v2

    if-lez v2, :cond_ret_time

    const/4 v3, 0x1
    if-ne v2, v3, :cond_d2
    const-string v3, "dd.MM"
    goto :goto_fmt_date
    :cond_d2
    const/4 v3, 0x2
    if-ne v2, v3, :cond_d3
    const-string v3, "EEE, d MMM"
    goto :goto_fmt_date
    :cond_d3
    const-string v3, "d MMM yyyy"

    :goto_fmt_date
    new-instance v6, Ljava/text/SimpleDateFormat;
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;
    move-result-object v7
    invoke-direct {v6, v3, v7}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V
    invoke-virtual {v6, v4}, Ljava/text/DateFormat;->format(Ljava/util/Date;)Ljava/lang/String;
    move-result-object v3

    # 3. Проверяем alpha_clock_date_position (0 = слева, 1 = справа)
    const-string v2, "alpha_clock_date_position"
    const/4 v6, 0x0
    invoke-static {v1, v2, v6}, Landroid/provider/Settings$System;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result v2

    new-instance v6, Ljava/lang/StringBuilder;
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    if-nez v2, :cond_date_right
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    const-string v7, "  "
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    return-object v0

    :cond_date_right
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    const-string v7, "  "
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    return-object v0

    :cond_ret_time
    return-object v5
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-object p1
.end method
SMALI

# 2. Патчим MiuiClock.smali (вставляем вызов ClockHelper перед setText)
python3 - << 'PY'
path = "/data/data/com.termux/files/home/HyperMods/work/sys_src/MiuiSystemUI/smali/classes2/com/android/systemui/statusbar/views/MiuiClock.smali"
txt = open(path).read()
hook = "    invoke-static {p0, v0}, Lcom/tecremix/sysui/ClockHelper;->formatClock(Landroid/widget/TextView;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;\n    move-result-object v0\n\n"
target = "    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"

if "ClockHelper;->formatClock" not in txt:
    assert target in txt, "Target setText not found!"
    txt = txt.replace(target, hook + target)
    open(path, "w").write(txt)
    print("MiuiClock.smali успешно пропатчен!")
else:
    print("MiuiClock.smali уже содержит патч.")
PY

# 3. Сборка MiuiSystemUI.apk с сохранением оригинальной META-INF
echo "Сборка MiuiSystemUI.apk..."
rm -f "$WORK/sysui_unsigned.apk" "$WORK/sysui_aligned.apk"
java -jar "$APKED" b -i "$SRC" -o "$WORK/sysui_unsigned.apk"

rm -rf "$WORK/tmp_meta" && mkdir -p "$WORK/tmp_meta"
unzip -q "$ORIG" "META-INF/*" -d "$WORK/tmp_meta"
(cd "$WORK/tmp_meta" && zip -qr "$WORK/sysui_unsigned.apk" META-INF/)
zipalign -f -p 4 "$WORK/sysui_unsigned.apk" "$WORK/sysui_aligned.apk"

su -c "mkdir -p $MOD && cp $WORK/sysui_aligned.apk $MOD/MiuiSystemUI.apk && chmod 644 $MOD/MiuiSystemUI.apk"
rm -rf "$WORK/tmp_meta" "$WORK/sysui_unsigned.apk" "$WORK/sysui_aligned.apk"
echo "=== ГОТОВО! MiuiSystemUI.apk установлен в модуль KernelSU ==="
