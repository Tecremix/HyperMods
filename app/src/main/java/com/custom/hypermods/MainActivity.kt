package com.custom.hypermods

import android.content.Context
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkTheme = isSystemInDarkTheme()
            MiuixTheme(
                colors = if (darkTheme) darkColorScheme() else lightColorScheme()
            ) {
                HyperModsScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun HyperModsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()

    var showSeconds by remember {
        mutableStateOf(getSystemInt(context, "clock_seconds", 0) == 1)
    }
    var disableWindowBlur by remember {
        mutableStateOf(getGlobalInt(context, "disable_window_blurs", 0) == 1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = "Модификации системы",
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
            scrollBehavior = scrollBehavior
        ) {
            item {
                SmallTitle(text = "Строка состояния и интерфейс")
                Card(
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    SuperSwitch(
                        title = "Секунды в часах",
                        summary = "Отображать секунды в системном статус-баре",
                        checked = showSeconds,
                        onCheckedChange = { checked ->
                            showSeconds = checked
                            putSystemInt(context, "clock_seconds", if (checked) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Отключить размытие окон (Blur)",
                        summary = "Системный параметр disable_window_blurs",
                        checked = disableWindowBlur,
                        onCheckedChange = { checked ->
                            disableWindowBlur = checked
                            putGlobalInt(context, "disable_window_blurs", if (checked) 1 else 0)
                        }
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun getSystemInt(context: Context, key: String, def: Int): Int =
    try { Settings.System.getInt(context.contentResolver, key, def) } catch (_: Exception) { def }

private fun putSystemInt(context: Context, key: String, value: Int) {
    try { Settings.System.putInt(context.contentResolver, key, value) } catch (_: Exception) {}
}

private fun getGlobalInt(context: Context, key: String, def: Int): Int =
    try { Settings.Global.getInt(context.contentResolver, key, def) } catch (_: Exception) { def }

private fun putGlobalInt(context: Context, key: String, value: Int) {
    try { Settings.Global.putInt(context.contentResolver, key, value) } catch (_: Exception) {}
}
