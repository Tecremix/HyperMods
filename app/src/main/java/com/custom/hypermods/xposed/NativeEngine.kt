package com.custom.hypermods.xposed

import android.content.Context
import android.util.Log
import de.robv.android.xposed.callbacks.XC_LoadPackage
import top.canyie.pine.PineConfig

object NativeEngine {
    @Volatile private var initialized = false

    @JvmStatic
    fun init(context: Context) {
        if (initialized) return
        initialized = true
        try {
            PineConfig.debug = false
            PineConfig.debuggable = false
            Log.i("TecRemixNative", "Initializing Pine engine in ${context.packageName}")
            val ctor = XC_LoadPackage.LoadPackageParam::class.java.declaredConstructors.firstOrNull()
            ctor?.isAccessible = true
            val args = arrayOfNulls<Any>(ctor?.parameterCount ?: 0)
            val param = ctor?.newInstance(*args) as? XC_LoadPackage.LoadPackageParam ?: return
            param.packageName = context.packageName
            param.processName = context.packageName
            param.classLoader = context.classLoader
            param.appInfo = context.applicationInfo
            param.isFirstApplication = true
            HookEntry().handleLoadPackage(param)
            Log.i("TecRemixNative", "Pine hooks active in ${context.packageName}")
        } catch (t: Throwable) {
            Log.e("TecRemixNative", "NativeEngine failed in ${context.packageName}", t)
        }
    }
}
