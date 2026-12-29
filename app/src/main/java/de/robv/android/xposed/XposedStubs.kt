package de.robv.android.xposed

import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.lang.reflect.Member

interface IXposedHookLoadPackage {
    fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam)
}

open class XC_MethodHook {
    class MethodHookParam {
        @JvmField var method: Member? = null
        @JvmField var thisObject: Any? = null
        @JvmField var args: Array<Any?> = emptyArray()
        var result: Any? = null
        var throwable: Throwable? = null
    }
    open fun beforeHookedMethod(param: MethodHookParam) {}
    open fun afterHookedMethod(param: MethodHookParam) {}
}

abstract class XC_MethodReplacement : XC_MethodHook() {
    abstract fun replaceHookedMethod(param: MethodHookParam): Any?
    companion object {
        @JvmStatic fun returnConstant(result: Any?): XC_MethodReplacement = object : XC_MethodReplacement() {
            override fun replaceHookedMethod(param: MethodHookParam): Any? = result
        }
    }
}

object XposedHelpers {
    @JvmStatic fun findClassIfExists(className: String, classLoader: ClassLoader?): Class<*>? = null
    @JvmStatic fun findAndHookMethod(clazz: Class<*>, methodName: String, vararg parameterTypesAndCallback: Any): Any? = null
    @JvmStatic fun findAndHookMethod(className: String, classLoader: ClassLoader?, methodName: String, vararg parameterTypesAndCallback: Any): Any? = null
    @JvmStatic fun getObjectField(obj: Any?, fieldName: String): Any? = null
    @JvmStatic fun callMethod(obj: Any?, methodName: String, vararg args: Any?): Any? = null
}

object XposedBridge {
    @JvmStatic fun hookAllMethods(hookClass: Class<*>, methodName: String, callback: XC_MethodHook): Set<Any> = emptySet()
}
