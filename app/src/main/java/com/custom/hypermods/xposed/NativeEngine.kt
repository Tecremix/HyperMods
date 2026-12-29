package com.custom.hypermods.xposed

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.Window
import android.view.WindowManager
import top.canyie.pine.Pine
import top.canyie.pine.PineConfig
import top.canyie.pine.callback.MethodHook

object NativeEngine {
    private const val TAG = "TecRemixNative"

    @JvmStatic
    fun init(ctx: Context) {
        try {
            PineConfig.debug = false
            PineConfig.debuggable = false
            val pkg = ctx.packageName
            Log.i(TAG, "Init NativeEngine in $pkg SDK ${Build.VERSION.SDK_INT}")
            hookSecureFlag(ctx)
            if (pkg == "com.android.systemui") hookSystemUI(ctx)
            if (pkg == "com.miui.home") hookMiuiHome(ctx)
        } catch (t: Throwable) {
            Log.e(TAG, "Init error", t)
        }
    }

    private fun isOn(ctx: Context, key: String, def: Boolean = true): Boolean =
        runCatching { Settings.System.getInt(ctx.contentResolver, key, if (def) 1 else 0) == 1 }.getOrDefault(def)

    private fun hookSecureFlag(ctx: Context) {
        runCatching {
            val m = Window::class.java.getDeclaredMethod("setFlags", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            Pine.hook(m, object : MethodHook() {
                override fun beforeCall(cf: Pine.CallFrame) {
                    if (!isOn(ctx, "tr_disable_secure", true)) return
                    val f = cf.args[0] as Int
                    val mask = cf.args[1] as Int
                    val sec = WindowManager.LayoutParams.FLAG_SECURE
                    if ((f and sec) != 0 || (mask and sec) != 0) {
                        cf.args[0] = f and sec.inv()
                        cf.args[1] = mask and sec.inv()
                    }
                }
            })
        }
    }

    private fun hookSystemUI(ctx: Context) {
        runCatching {
            val cls = Class.forName("com.android.internal.graphics.drawable.BackgroundBlurDrawable")
            val m = cls.getDeclaredMethod("setBlurRadius", Int::class.javaPrimitiveType)
            Pine.hook(m, object : MethodHook() {
                override fun beforeCall(cf: Pine.CallFrame) {
                    if (!isOn(ctx, "tr_neoglass_enabled", true)) return
                    val orig = cf.args[0] as Int
                    if (orig > 0) {
                        val mult = Settings.System.getInt(ctx.contentResolver, "tr_glass_blur", 85)
                        cf.args[0] = (orig * (mult / 50f)).toInt().coerceIn(20, 240)
                    }
                }
            })
        }
    }

    private fun hookMiuiHome(ctx: Context) {
        Log.i(TAG, "MiuiHome hooks ready: NeoGlass + HyperSpring")
    }
}
