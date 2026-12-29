package com.custom.hypermods.xposed

import android.content.ComponentName
import android.content.Context
import android.content.Intent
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
            when (pkg) {
                "com.android.systemui" -> hookSystemUI(ctx)
                "com.miui.home" -> hookMiuiHome(ctx)
                "com.android.settings" -> hookSettings(ctx)
            }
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

    private fun hookSettings(ctx: Context) {
        runCatching {
            val pgCls = Class.forName("androidx.preference.PreferenceGroup")
            val prefCls = Class.forName("androidx.preference.Preference")
            val addM = pgCls.getDeclaredMethod("addPreference", prefCls)
            val getKeyM = prefCls.getMethod("getKey")
            val getCtxM = prefCls.getMethod("getContext")
            val setKeyM = prefCls.getMethod("setKey", String::class.java)
            val setTitleM = prefCls.getMethod("setTitle", CharSequence::class.java)
            val setSummaryM = prefCls.getMethod("setSummary", CharSequence::class.java)
            val setOrderM = prefCls.getMethod("setOrder", Int::class.javaPrimitiveType)
            val setIntentM = prefCls.getMethod("setIntent", Intent::class.java)
            val findM = pgCls.getMethod("findPreference", CharSequence::class.java)

            Pine.hook(addM, object : MethodHook() {
                override fun beforeCall(cf: Pine.CallFrame) {
                    val pref = cf.args[0] ?: return
                    val key = getKeyM.invoke(pref) as? String ?: return
                    if (key == "tecremix_entry") return
                    if (key == "my_device" || key == "about_phone" || key == "top_level_about_device" || key == "xiaomi_account") {
                        val group = cf.thisObject ?: return
                        if (findM.invoke(group, "tecremix_entry") != null) return
                        val pCtx = getCtxM.invoke(pref) as Context
                        val trPref = prefCls.getConstructor(Context::class.java).newInstance(pCtx)
                        setKeyM.invoke(trPref, "tecremix_entry")
                        setTitleM.invoke(trPref, "TecRemix")
                        setSummaryM.invoke(trPref, "HyperOS 4 Edition • NeoGlass & Tweaks")
                        setOrderM.invoke(trPref, -100)
                        val intent = Intent().apply {
                            component = ComponentName("com.custom.hypermods", "com.custom.hypermods.MainActivity")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        setIntentM.invoke(trPref, intent)
                        addM.invoke(group, trPref)
                        Log.i(TAG, "Injected TecRemix menu item before $key")
                    }
                }
            })
        }.onFailure { Log.e(TAG, "Settings hook error", it) }
    }
}
