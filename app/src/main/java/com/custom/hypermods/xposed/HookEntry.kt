package com.custom.hypermods.xposed

import android.animation.ValueAnimator
import android.app.*
import android.content.*
import android.content.res.Configuration
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.provider.Settings
import android.view.*
import android.view.animation.OvershootInterpolator
import android.widget.*
import de.robv.android.xposed.*
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.text.SimpleDateFormat
import java.util.*

class HookEntry : IXposedHookLoadPackage {
    private fun sysInt(c: Context?, k: String, d: Int): Int =
        if (c == null) d else try { Settings.System.getInt(c.contentResolver, k, d) } catch (_: Throwable) { d }

    override fun handleLoadPackage(lpp: XC_LoadPackage.LoadPackageParam) {
        if (lpp.packageName == "com.custom.hypermods") {
            try {
                XposedHelpers.findAndHookMethod("com.custom.hypermods.PrefsHelper", lpp.classLoader, "isXposedActive", XC_MethodReplacement.returnConstant(true))
            } catch (_: Throwable) {}
            return
        }
        hookWindows(lpp)
        if (lpp.packageName == "android") hookSystemServer(lpp)
        if (lpp.packageName == "com.android.systemui") hookSystemUI(lpp)
        if (lpp.packageName == "com.miui.home") hookMiuiHome(lpp)
    }

    private fun makeGlassBg(c: Context, alpha: Int, radius: Float, material: Int): GradientDrawable {
        val dark = (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val base = when (material) {
            1 -> Color.argb(alpha, 18, 22, 32)      // Мягкое стекло тёмное
            2 -> Color.argb(alpha, 245, 248, 255)   // Лёд светлое
            3 -> Color.argb(alpha, 30, 55, 95)      // Сапфир HOS 4
            else -> if (dark) Color.argb(alpha, 22, 24, 30) else Color.argb(alpha, 250, 252, 255)
        }
        return GradientDrawable().apply {
            setColor(base)
            cornerRadius = radius
            setStroke(2, Color.argb(85, 255, 255, 255))
        }
    }

    private fun hookWindows(lpp: XC_LoadPackage.LoadPackageParam) {
        try {
            XposedHelpers.findAndHookMethod(Window::class.java, "setFlags", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, object : XC_MethodHook() {
                override fun beforeHookedMethod(p: MethodHookParam) {
                    val w = p.thisObject as? Window ?: return
                    val flags = p.args[0] as Int; val mask = p.args[1] as Int
                    if ((mask and WindowManager.LayoutParams.FLAG_SECURE) != 0 && sysInt(w.context, "alpha_disable_secure_flag", 0) == 1) {
                        p.args[0] = flags and WindowManager.LayoutParams.FLAG_SECURE.inv()
                    }
                }
            })
        } catch (_: Throwable) {}

        try {
            XposedHelpers.findAndHookMethod(Dialog::class.java, "onStart", object : XC_MethodHook() {
                override fun afterHookedMethod(p: MethodHookParam) {
                    val d = p.thisObject as? Dialog ?: return
                    val w = d.window ?: return; val c = d.context ?: return
                    val tr = sysInt(c, "alpha_menu_transparency", 0)
                    val bl = sysInt(c, "alpha_dialog_blur", 1) == 1
                    val mat = sysInt(c, "neoglass_material", 0)
                    if (tr > 0 || bl) {
                        val a = when (tr) { 1 -> 220; 2 -> 185; 3 -> 140; 4 -> 95; else -> 230 }
                        w.setBackgroundDrawable(makeGlassBg(c, a, 52f, mat))
                        if (bl && Build.VERSION.SDK_INT >= 31) {
                            w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                            w.attributes.blurBehindRadius = 45; w.setBackgroundBlurRadius(65)
                        }
                    }
                }
            })
        } catch (_: Throwable) {}
    }

    private fun hookSystemServer(lpp: XC_LoadPackage.LoadPackageParam) {
        try {
            val wms = XposedHelpers.findClassIfExists("com.android.server.wm.WindowManagerService", lpp.classLoader) ?: return
            XposedBridge.hookAllMethods(wms, "isSecureLocked", object : XC_MethodHook() {
                override fun beforeHookedMethod(p: MethodHookParam) {
                    val c = XposedHelpers.getObjectField(p.thisObject, "mContext") as? Context
                    if (sysInt(c, "alpha_disable_secure_flag", 0) == 1) p.result = false
                }
            })
        } catch (_: Throwable) {}
    }

    private fun hookSystemUI(lpp: XC_LoadPackage.LoadPackageParam) {
        // 1. Часы, секунды и дата
        try {
            val clk = XposedHelpers.findClassIfExists("com.android.systemui.statusbar.policy.Clock", lpp.classLoader)
            if (clk != null) XposedBridge.hookAllMethods(clk, "getSmallTime", object : XC_MethodHook() {
                override fun afterHookedMethod(p: MethodHookParam) {
                    val v = p.thisObject as? TextView ?: return; val c = v.context ?: return
                    if (sysInt(c, "alpha_clock_position", 0) == 3) { v.visibility = View.GONE; return }
                    v.visibility = View.VISIBLE
                    var t = p.result?.toString() ?: return
                    val sec = try { Settings.Secure.getInt(c.contentResolver, "clock_seconds", 0) == 1 } catch (_: Throwable) { false }
                    if (sec && t.count { it == ':' } == 1) t = "$t:${SimpleDateFormat("ss", Locale.getDefault()).format(Date())}"
                    val ds = sysInt(c, "alpha_clock_date_style", 0)
                    if (ds > 0) {
                        val pat = when (ds) { 1 -> "dd.MM"; 2 -> "EEE, d MMM"; else -> "d MMM yyyy" }
                        val dStr = SimpleDateFormat(pat, Locale.getDefault()).format(Date())
                        t = if (sysInt(c, "alpha_clock_date_position", 0) == 0) "$dStr  $t" else "$t  $dStr"
                    }
                    p.result = t
                }
            })
        } catch (_: Throwable) {}

        // 2. Super Island HOS 4 + Battery Bar + Двойной тап для сна на статус-баре
        try {
            val sb = XposedHelpers.findClassIfExists("com.android.systemui.statusbar.phone.MiuiPhoneStatusBarView", lpp.classLoader)
            if (sb != null) XposedBridge.hookAllMethods(sb, "onFinishInflate", object : XC_MethodHook() {
                override fun afterHookedMethod(p: MethodHookParam) {
                    val v = p.thisObject as? ViewGroup ?: return; val c = v.context ?: return
                    val gd = GestureDetector(c, object : GestureDetector.SimpleOnGestureListener() {
                        override fun onDoubleTap(e: MotionEvent): Boolean {
                            if (sysInt(c, "double_tap_sleep_gesture", 0) == 1) {
                                try { XposedHelpers.callMethod(c.getSystemService(Context.POWER_SERVICE), "goToSleep", SystemClock.uptimeMillis()) } catch (_: Throwable) {}
                                return true
                            }
                            return false
                        }
                    })
                    v.setOnTouchListener { _, ev -> gd.onTouchEvent(ev); false }
                    attachSuperIslandAndBatteryBar(v, c)
                }
            })
        } catch (_: Throwable) {}
    }

    private fun attachSuperIslandAndBatteryBar(root: ViewGroup, c: Context) {
        if (root.findViewWithTag<View>("tecremix_island") != null) return
        val container = FrameLayout(c).apply { tag = "tecremix_island" }

        // Battery Bar (градиентная полоса заряда сверху/снизу статус-бара)
        val barMode = sysInt(c, "alpha_battery_bar", 0)
        if (barMode > 0) {
            val bm = c.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(1, 100) ?: 100
            val bar = View(c).apply {
                background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(Color.parseColor("#00E5FF"), Color.parseColor("#7C4DFF"), Color.parseColor("#FF4081")))
            }
            val lp = FrameLayout.LayoutParams((c.resources.displayMetrics.widthPixels * (pct / 100f)).toInt(), 6).apply {
                gravity = if (barMode == 1) Gravity.TOP else Gravity.BOTTOM
            }
            container.addView(bar, lp)
        }

        // Super Island HOS 4 (живая капсула вокруг фронтальной камеры)
        if (sysInt(c, "hos4_super_island", 1) == 1) {
            val pill = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(28, 6, 28, 6)
                background = GradientDrawable().apply {
                    setColor(Color.argb(235, 10, 10, 14))
                    cornerRadius = 40f
                    setStroke(2, Color.argb(90, 120, 180, 255))
                }
                visibility = View.GONE
            }
            val label = TextView(c).apply {
                setTextColor(Color.WHITE)
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
            }
            pill.addView(label)
            val pillLp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                topMargin = 10
            }
            container.addView(pill, pillLp)

            val hideRunnable = Runnable {
                pill.animate().scaleX(0.6f).scaleY(0.6f).alpha(0f).setDuration(250).withEndAction { pill.visibility = View.GONE }.start()
            }
            fun showIsland(msg: String) {
                pill.removeCallbacks(hideRunnable)
                label.text = msg
                if (pill.visibility != View.VISIBLE) {
                    pill.scaleX = 0.6f; pill.scaleY = 0.6f; pill.alpha = 0f; pill.visibility = View.VISIBLE
                    pill.animate().scaleX(1f).scaleY(1f).alpha(1f).setInterpolator(OvershootInterpolator(1.2f)).setDuration(320).start()
                }
                pill.postDelayed(hideRunnable, 3800)
            }

            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction("android.media.RINGER_MODE_CHANGED")
                addAction("com.tecremix.ISLAND_TEST")
            }
            try {
                if (Build.VERSION.SDK_INT >= 33) c.registerReceiver(object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, intent: Intent?) {
                        when (intent?.action) {
                            Intent.ACTION_POWER_CONNECTED -> {
                                val bm = c.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
                                val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 0
                                showIsland("⚡ Зарядка • $pct%")
                            }
                            "android.media.RINGER_MODE_CHANGED" -> showIsland("🔔 Режим звука изменён")
                            "com.tecremix.ISLAND_TEST" -> showIsland("✦ TecRemix Super Island HOS 4")
                        }
                    }
                }, filter, Context.RECEIVER_EXPORTED)
            } catch (_: Throwable) {}
        }
        root.addView(container, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }

    private fun hookMiuiHome(lpp: XC_LoadPackage.LoadPackageParam) {
        try {
            XposedHelpers.findAndHookMethod(Activity::class.java, "onResume", object : XC_MethodHook() {
                override fun afterHookedMethod(p: MethodHookParam) {
                    val a = p.thisObject as? Activity ?: return
                    if (sysInt(a, "neoglass_launcher_enabled", 0) == 1 && Build.VERSION.SDK_INT >= 31) {
                        a.window?.setBackgroundBlurRadius(sysInt(a, "neoglass_launcher_blur", 36))
                    }
                }
            })
        } catch (_: Throwable) {}
    }
}
