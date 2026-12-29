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
            val headerCls = Class.forName("android.preference.PreferenceActivity\$Header")
            val idF = headerCls.getField("id")
            val titleF = headerCls.getField("title")
            val summaryF = headerCls.getField("summary")
            val iconF = headerCls.getField("iconRes")
            val intentF = headerCls.getField("intent")

            fun makeHeader(): Any {
                val res = ctx.resources
                var hid = res.getIdentifier("manufacturer_settings", "id", "com.android.settings")
                if (hid == 0) hid = res.getIdentifier("operator_settings", "id", "com.android.settings")
                if (hid == 0) hid = 0x7f0a0001
                var icon = res.getIdentifier("ic_settings_development", "drawable", "com.android.settings")
                if (icon == 0) icon = res.getIdentifier("ic_settings_about", "drawable", "com.android.settings")
                val h = headerCls.getConstructor().newInstance()
                idF.setLong(h, hid.toLong())
                titleF.set(h, "TecRemix")
                summaryF.set(h, "HyperOS 4 Edition • NeoGlass & Tweaks")
                if (icon != 0) iconF.setInt(h, icon)
                intentF.set(h, Intent().apply {
                    component = ComponentName("com.custom.hypermods", "com.custom.hypermods.MainActivity")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                return h
            }

            fun injectToList(list: MutableList<Any>, src: String) {
                if (list.any { titleF.get(it)?.toString() == "TecRemix" }) return
                val idx = (list.size / 2).coerceIn(0, list.size)
                list.add(idx, makeHeader())
                Log.i(TAG, "Injected TecRemix header via $src at $idx/${list.size}")
            }

            val miuiSettings = runCatching { Class.forName("com.android.settings.MiuiSettings") }.getOrNull()
            val updM = miuiSettings?.declaredMethods?.firstOrNull {
                it.name == "updateHeaderList" && it.parameterTypes.size == 1 && List::class.java.isAssignableFrom(it.parameterTypes[0])
            }
            if (updM != null) {
                Pine.hook(updM, object : MethodHook() {
                    override fun afterCall(cf: Pine.CallFrame) {
                        @Suppress("UNCHECKED_CAST")
                        val list = cf.args[0] as? MutableList<Any> ?: return
                        injectToList(list, "updateHeaderList")
                    }
                })
                Log.i(TAG, "Hooked MiuiSettings.updateHeaderList")
            } else {
                val paCls = Class.forName("android.preference.PreferenceActivity")
                val loadM = paCls.getDeclaredMethod("loadHeadersFromResource", Int::class.javaPrimitiveType, List::class.java)
                Pine.hook(loadM, object : MethodHook() {
                    override fun afterCall(cf: Pine.CallFrame) {
                        @Suppress("UNCHECKED_CAST")
                        val list = cf.args[1] as? MutableList<Any> ?: return
                        injectToList(list, "loadHeadersFromResource")
                    }
                })
                Log.i(TAG, "Hooked PreferenceActivity.loadHeadersFromResource")
            }
        }.onFailure { Log.e(TAG, "Settings hook error", it) }
    }
}
