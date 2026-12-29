package com.custom.hypermods

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.widget.Toast

data class IconPackInfo(val packageName: String, val label: String, val icon: Drawable)

object PrefsHelper {
    fun isXposedActive(): Boolean = false

    fun getSystemInt(c: Context, k: String, d: Int): Int = try { Settings.System.getInt(c.contentResolver, k, d) } catch (_: Exception) { d }
    fun putSystemInt(c: Context, k: String, v: Int) { try { Settings.System.putInt(c.contentResolver, k, v) } catch (_: Exception) {} }
    fun getSystemString(c: Context, k: String, d: String): String = try { Settings.System.getString(c.contentResolver, k) ?: d } catch (_: Exception) { d }
    fun putSystemString(c: Context, k: String, v: String) { try { Settings.System.putString(c.contentResolver, k, v) } catch (_: Exception) {} }
    fun getGlobalInt(c: Context, k: String, d: Int): Int = try { Settings.Global.getInt(c.contentResolver, k, d) } catch (_: Exception) { d }
    fun putGlobalInt(c: Context, k: String, v: Int) { try { Settings.Global.putInt(c.contentResolver, k, v) } catch (_: Exception) {} }
    fun getSystemFloat(c: Context, k: String, d: Float): Float = try { Settings.System.getFloat(c.contentResolver, k, d) } catch (_: Exception) { d }
    fun putSystemFloat(c: Context, k: String, v: Float) { try { Settings.System.putFloat(c.contentResolver, k, v) } catch (_: Exception) {} }
    fun getGlobalFloat(c: Context, k: String, d: Float): Float = try { Settings.Global.getFloat(c.contentResolver, k, d) } catch (_: Exception) { d }
    fun putGlobalFloat(c: Context, k: String, v: Float) { try { Settings.Global.putFloat(c.contentResolver, k, v) } catch (_: Exception) {} }
    fun getSecureInt(c: Context, k: String, d: Int): Int = try { Settings.Secure.getInt(c.contentResolver, k, d) } catch (_: Exception) { d }
    fun putSecureInt(c: Context, k: String, v: Int) { try { Settings.Secure.putInt(c.contentResolver, k, v) } catch (_: Exception) {} }
    fun getSecureString(c: Context, k: String, d: String): String = try { Settings.Secure.getString(c.contentResolver, k) ?: d } catch (_: Exception) { d }
    fun putSecureString(c: Context, k: String, v: String) { try { Settings.Secure.putString(c.contentResolver, k, v) } catch (_: Exception) {} }

    fun runShell(cmd: String, c: Context? = null, silent: Boolean = false) {
        try {
            Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
            if (!silent && c != null) Toast.makeText(c, "Выполнено", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            if (!silent && c != null) Toast.makeText(c, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openComponent(c: Context, pkg: String, cls: String) {
        try {
            c.startActivity(Intent().apply {
                component = ComponentName(pkg, cls)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (_: Exception) {
            Toast.makeText(c, "Компонент не найден в прошивке", Toast.LENGTH_SHORT).show()
        }
    }

    fun getInstalledIconPacks(c: Context): List<IconPackInfo> {
        val pm = c.packageManager
        val themes = listOf("org.adw.launcher.THEMES", "com.gau.go.launcherex.theme", "com.novalauncher.THEME", "com.teslacoilsw.launcher.THEME", "com.anddoes.launcher.THEME")
        val found = LinkedHashMap<String, IconPackInfo>()
        for (action in themes) {
            val list = pm.queryIntentActivities(Intent(action), PackageManager.GET_META_DATA)
            for (ri in list) {
                val pkg = ri.activityInfo.packageName
                if (!found.containsKey(pkg)) found[pkg] = IconPackInfo(pkg, ri.loadLabel(pm).toString(), ri.loadIcon(pm))
            }
        }
        return found.values.sortedBy { it.label }
    }

    fun switchOverlayGroup(allOverlays: List<String>, activeOverlay: String?) {
        val sb = StringBuilder()
        for (ov in allOverlays) if (ov != activeOverlay) sb.append("cmd overlay disable ").append(ov).append("; ")
        if (!activeOverlay.isNullOrEmpty()) sb.append("cmd overlay enable --user 0 ").append(activeOverlay).append("; ")
        runShell(sb.toString(), silent = true)
    }
}
