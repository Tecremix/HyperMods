package com.custom.hypermods

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.hypermods.screens.*
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.extra.SuperArrow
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
            MiuixTheme(colors = if (darkTheme) darkColorScheme() else lightColorScheme()) {
                var tab by remember { mutableIntStateOf(0) }
                Box(modifier = Modifier.fillMaxSize()) {
                    when (tab) {
                        1 -> ThemesIconsScreen(onBack = { tab = 0 })
                        2 -> StatusBarScreen(onBack = { tab = 0 })
                        3 -> SystemScreen(onBack = { tab = 0 })
                        else -> TecremixHomeScreen(onSelectTab = { tab = it })
                    }
                    // Плавающий нижний док-бар в стиле NeoGlass
                    val tabs = listOf("Главная", "Стекло", "Остров", "Система")
                    Row(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 16.dp)
                            .clip(CircleShape).background(MiuixTheme.colorScheme.surface.copy(alpha = 0.94f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape).padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            val selected = tab == idx
                            Box(
                                modifier = Modifier.clip(CircleShape)
                                    .background(if (selected) MiuixTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent)
                                    .clickable { tab = idx }.padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title, fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TecremixHomeScreen(onSelectTab: (Int) -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val isSystemUid = Process.myUid() == 1000
    val isXposed = PrefsHelper.isXposedActive()
    var superIsland by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "hos4_super_island", 1) == 1) }

    Scaffold(topBar = { TopAppBar(title = "TecRemix HOS 4", scrollBehavior = scrollBehavior) }) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding()).nestedScroll(scrollBehavior.nestedScrollConnection)) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Color(0xFF00C6FF), Color(0xFF0072FF)))), contentAlignment = Alignment.Center) {
                            Text("H4", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(text = "TecRemix HyperOS 4 Edition", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                            Text(text = "Liquid Glass • Super Island • Turbo OS", fontSize = 12.sp, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when {
                                    isXposed && isSystemUid -> "● Активен (Xposed + UID 1000)"
                                    isSystemUid -> "● UID 1000 активен • Включите в LSPosed"
                                    else -> "○ Ожидание активации"
                                },
                                fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                color = if (isXposed || isSystemUid) MiuixTheme.colorScheme.primary else Color(0xFFE57373)
                            )
                        }
                    }
                }

                SmallTitle(text = "Super Island (Динамический остров HOS 4)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(title = "Super Island вокруг камеры", summary = "Живая капсула зарядки, звука и уведомлений поверх статус-бара", checked = superIsland, onCheckedChange = {
                        superIsland = it
                        PrefsHelper.putSystemInt(context, "hos4_super_island", if (it) 1 else 0)
                    })
                    SuperArrow(title = "Проверить анимацию Super Island", summary = "Запустить тестовую капсулу HOS 4 прямо сейчас", onClick = {
                        context.sendBroadcast(Intent("com.tecremix.ISLAND_TEST"))
                    })
                }

                SmallTitle(text = "Разделы кастомизации")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(title = "Liquid Glass (Стекло HOS 4 и иконки)", summary = "Материалы стекла, размытие лаунчера, Kai / Victor / Sam / iOS", onClick = { onSelectTab(1) })
                    SuperArrow(title = "Статус-бар и Battery Bar", summary = "Часы, секунды, дата, полоса заряда и скрытие значков", onClick = { onSelectTab(2) })
                    SuperArrow(title = "Система, 120 Гц и свобода", summary = "Принудительные 120 Гц, снятие FLAG_SECURE, CIT", onClick = { onSelectTab(3) })
                }

                SmallTitle(text = "Меню перезагрузки и устройство (${Build.MODEL})")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(title = "Перезапустить SystemUI", summary = "Обновить остров, статус-бар и стекло", onClick = { PrefsHelper.runShell("killall com.android.systemui", context) })
                    SuperArrow(title = "Перезапустить рабочий стол", summary = "Обновить лаунчер MiuiHome", onClick = { PrefsHelper.runShell("killall com.miui.home", context) })
                    SuperArrow(title = "Перезагрузка в Recovery", summary = "Быстрый вход в TWRP / OrangeFox", onClick = { PrefsHelper.runShell("reboot recovery", context) })
                    SuperArrow(title = "Перезагрузка в Fastboot", summary = "Режим загрузчика", onClick = { PrefsHelper.runShell("reboot bootloader", context) })
                }
                Spacer(modifier = Modifier.height(86.dp))
            }
        }
    }
}
