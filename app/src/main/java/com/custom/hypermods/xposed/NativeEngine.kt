package com.custom.hypermods.xposed

import android.content.Context
import de.robv.android.xposed.callbacks.XC_LoadPackage
import top.canyie.pine.PineConfig
import top.canyie.pine.xposed.PineXposed

object NativeEngine {
    @Volatile private var initialized = false

    @JvmStatic
    fun init(context: Context) {
        if (initialized) return
        initialized = true
        try {
            PineConfig.debug = false
            PineConfig.debuggable = false
            PineXposed.init()
            val param = XC_LoadPackage.LoadPackageParam(PineXposed.getLoadPackageParamCallbacks()).apply {
                packageName = context.packageName
                processName = context.packageName
                classLoader = context.classLoader
                appInfo = context.applicationInfo
                isFirstApplication = true
            }
            HookEntry().handleLoadPackage(param)
        } catch (t: Throwable) {
            t.printStackTrace()
        }
    }
}
