package com.custom.hypermods

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

object PrefsHelper {
    fun getSystemInt(c: Context, k: String, d: Int): Int =
        try { Settings.System.getInt(c.contentResolver, k, d) } catch (_: Exception) { d }

    fun putSystemInt(c: Context, k: String, v: Int) {
        try { Settings.System.putInt(c.contentResolver, k, v) } catch (_: Exception) {}
    }

    fun getGlobalInt(c: Context, k: String, d: Int): Int =
        try { Settings.Global.getInt(c.contentResolver, k, d) } catch (_: Exception) { d }

    fun putGlobalInt(c: Context, k: String, v: Int) {
        try { Settings.Global.putInt(c.contentResolver, k, v) } catch (_: Exception) {}
    }

    fun getGlobalFloat(c: Context, k: String, d: Float): Float =
        try { Settings.Global.getFloat(c.contentResolver, k, d) } catch (_: Exception) { d }

    fun putGlobalFloat(c: Context, k: String, v: Float) {
        try { Settings.Global.putFloat(c.contentResolver, k, v) } catch (_: Exception) {}
    }

    fun getSecureInt(c: Context, k: String, d: Int): Int =
        try { Settings.Secure.getInt(c.contentResolver, k, d) } catch (_: Exception) { d }

    fun putSecureInt(c: Context, k: String, v: Int) {
        try { Settings.Secure.putInt(c.contentResolver, k, v) } catch (_: Exception) {}
    }

    fun getSecureString(c: Context, k: String): String =
        try { Settings.Secure.getString(c.contentResolver, k) ?: "" } catch (_: Exception) { "" }

    fun putSecureString(c: Context, k: String, v: String) {
        try { Settings.Secure.putString(c.contentResolver, k, v) } catch (_: Exception) {}
    }

    fun runShell(cmd: String, context: Context) {
        try {
            Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
            Toast.makeText(context, "Выполнено", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openComponent(context: Context, pkg: String, cls: String) {
        try {
            val intent = Intent().apply {
                component = ComponentName(pkg, cls)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Меню недоступно в этой сборке", Toast.LENGTH_SHORT).show()
        }
    }
}
