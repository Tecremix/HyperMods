package com.custom.hypermods

import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.hypermods.screens.QuickSettingsScreen
import com.custom.hypermods.screens.StatusBarScreen
import com.custom.hypermods.screens.SystemScreen
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.extra.SuperArrow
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
                var currentRoute by remember { mutableStateOf("home") }

                BackHandler(enabled = currentRoute != "home") {
                    currentRoute = "home"
                }

                when (currentRoute) {
                    "statusbar" -> StatusBarScreen(onBack = { currentRoute = "home" })
                    "qs" -> QuickSettingsScreen(onBack = { currentRoute = "home" })
                    "system" -> SystemScreen(onBack = { currentRoute = "home" })
                    else -> TecremixHomeScreen(
                        onNavigate = { currentRoute = it }
                    )
                }
            }
        }
    }
}

@Composable
fun TecremixHomeScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val isSystemUid = Process.myUid() == 1000

    Scaffold(
        topBar = {
            TopAppBar(
                title = "Tecremix",
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Tecremix Customizer",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "HyperOS 3 • Полная кастомизация системы",
                            fontSize = 13.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isSystemUid) "● Системный доступ активен (UID 1000)" else "○ Ожидание системной подписи",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSystemUid) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }

                SmallTitle(text = "Кастомизация интерфейса")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(
                        title = "Строка состояния",
                        summary = "Часы, секунды, батарея, сетевой трафик, значки",
                        onClick = { onNavigate("statusbar") }
                    )
                    SuperArrow(
                        title = "Шторка и экран блокировки",
                        summary = "Сетка тайлов, размытие, пузырьки, защита локскрина",
                        onClick = { onNavigate("qs") }
                    )
                    SuperArrow(
                        title = "Система, кнопки и интерфейс",
                        summary = "Анимации, кнопки громкости, лаунчер, патчи и CIT",
                        onClick = { onNavigate("system") }
                    )
                }

                SmallTitle(text = "Быстрые действия")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(
                        title = "Перезапустить SystemUI",
                        summary = "Применить изменения статус-бара и шторки",
                        onClick = { PrefsHelper.runShell("killall com.android.systemui", context) }
                    )
                    SuperArrow(
                        title = "Перезапустить рабочий стол",
                        summary = "Перезагрузка лаунчера MiuiHome",
                        onClick = { PrefsHelper.runShell("killall com.miui.home", context) }
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
