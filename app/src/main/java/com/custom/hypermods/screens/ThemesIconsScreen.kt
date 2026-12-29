package com.custom.hypermods.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.custom.hypermods.PrefsHelper
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.extra.*

@Composable
fun ThemesIconsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val iconPacks = remember { PrefsHelper.getInstalledIconPacks(context) }
    var activePack by remember { mutableStateOf(PrefsHelper.getSystemString(context, "alpha_icon_pack", "")) }

    var neoLauncher by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "neoglass_launcher_enabled", 0) == 1) }
    val blurLevels = listOf("Лёгкое (20)", "Стандарт (36)", "Глубокое (60)", "Максимальное (90)")
    val blurValues = listOf(20, 36, 60, 90)
    var blurIdx by remember {
        val cur = PrefsHelper.getSystemInt(context, "neoglass_launcher_blur", 36)
        mutableIntStateOf(blurValues.indexOfFirst { it >= cur }.let { if (it == -1) 1 else it })
    }

    val wifiStyles = listOf("HyperOS (стандарт)", "AOSP / Pixel", "Kai (AOSP)", "Victor (AOSP)", "Sam (AOSP)", "iOS / Signal")
    val wifiOverlays = listOf("", "com.tecremix.overlay.wifi.aosp", "com.tecremix.overlay.wifi.kai", "com.tecremix.overlay.wifi.victor", "com.tecremix.overlay.wifi.sam", "com.tecremix.overlay.wifi.ios")
    var wifiStyleIdx by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_wifi_icon_style", 0)) }

    val signalStyles = listOf("HyperOS (стандарт)", "AOSP Треугольник", "Kai (AOSP)", "Victor (AOSP)", "iOS Полоски")
    val signalOverlays = listOf("", "com.tecremix.overlay.signal.aosp", "com.tecremix.overlay.signal.kai", "com.tecremix.overlay.signal.victor", "com.tecremix.overlay.signal.ios")
    var signalStyleIdx by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_signal_icon_style", 0)) }

    val transItems = listOf("Выкл (стандарт)", "Лёгкая (15%)", "Средняя (30%)", "Стекло / Glass (50%)", "Максимальная (75%)")
    var menuTransIdx by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_menu_transparency", 0)) }
    var dialogBlur by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_dialog_blur", 1) == 1) }
    var transparentSettings by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_transparent_settings", 0) == 1) }

    Scaffold(topBar = { TopAppBar(title = "Стекло и иконки", scrollBehavior = scrollBehavior, navigationIcon = { IconButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp)) { Text("←") } }) }) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding()).nestedScroll(scrollBehavior.nestedScrollConnection)) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                // Визуальное превью в стиле NeoGlass
                Box(modifier = Modifier.fillMaxWidth().height(150.dp).padding(horizontal = 12.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF9C4D6F), Color(0xFF28587B), Color(0xFF1E88E5)))).padding(16.dp)) {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.22f)).border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp)))
                            Box(modifier = Modifier.width(120.dp).height(44.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = 0.22f)).border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(22.dp)))
                        }
                        Row(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.25f)).border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp)).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            repeat(4) { Box(modifier = Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.85f))) }
                        }
                    }
                }

                SmallTitle(text = "NeoGlass (Жидкое стекло HyperOS 4)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(title = "Стекло в лаунчере", summary = "Папки, док, виджеты и недавние получают стекло HyperOS 4", checked = neoLauncher, onCheckedChange = {
                        neoLauncher = it
                        PrefsHelper.putSystemInt(context, "neoglass_launcher_enabled", if (it) 1 else 0)
                    })
                    SuperDropdown(title = "Сила размытия стекла", items = blurLevels, selectedIndex = blurIdx, onSelectedIndexChange = {
                        blurIdx = it
                        PrefsHelper.putSystemInt(context, "neoglass_launcher_blur", blurValues[it])
                    })
                    SuperDropdown(title = "Прозрачность всплывающих меню", items = transItems, selectedIndex = menuTransIdx, onSelectedIndexChange = {
                        menuTransIdx = it
                        PrefsHelper.putSystemInt(context, "alpha_menu_transparency", it)
                    })
                    SuperSwitch(title = "Живой блюр под диалогами", summary = "Эффект матового стекла за системными окнами", checked = dialogBlur, onCheckedChange = {
                        dialogBlur = it
                        PrefsHelper.putSystemInt(context, "alpha_dialog_blur", if (it) 1 else 0)
                    })
                    SuperSwitch(title = "Полупрозрачный фон Настроек (RRO)", summary = "Эффект матового стекла в меню Settings", checked = transparentSettings, onCheckedChange = {
                        transparentSettings = it
                        PrefsHelper.putSystemInt(context, "alpha_transparent_settings", if (it) 1 else 0)
                        val cmd = if (it) "cmd overlay enable --user 0 com.tecremix.overlay.settings.glass" else "cmd overlay disable com.tecremix.overlay.settings.glass"
                        PrefsHelper.runShell(cmd, context)
                    })
                }

                SmallTitle(text = "Иконки статус-бара AOSP / iOS (RRO)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperDropdown(title = "Стиль иконки Wi-Fi", items = wifiStyles, selectedIndex = wifiStyleIdx, onSelectedIndexChange = { idx ->
                        wifiStyleIdx = idx
                        PrefsHelper.putSystemInt(context, "alpha_wifi_icon_style", idx)
                        PrefsHelper.switchOverlayGroup(wifiOverlays.filter { it.isNotEmpty() }, wifiOverlays[idx])
                    })
                    SuperDropdown(title = "Стиль иконки сети (5G/LTE)", items = signalStyles, selectedIndex = signalStyleIdx, onSelectedIndexChange = { idx ->
                        signalStyleIdx = idx
                        PrefsHelper.putSystemInt(context, "alpha_signal_icon_style", idx)
                        PrefsHelper.switchOverlayGroup(signalOverlays.filter { it.isNotEmpty() }, signalOverlays[idx])
                    })
                }

                SmallTitle(text = "Иконки приложений (Icon Packs)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(title = "Системные иконки по умолчанию", summary = if (activePack.isEmpty()) "Активно" else "Сбросить сторонний пак", onClick = {
                        activePack = ""
                        PrefsHelper.putSystemString(context, "alpha_icon_pack", "")
                        PrefsHelper.putSystemString(context, "kx_icon_pack", "")
                        PrefsHelper.runShell("killall com.miui.home", context)
                    })
                    iconPacks.forEach { pack ->
                        val isSelected = activePack == pack.packageName
                        val bmp = remember(pack.packageName) { pack.icon.toBitmap(72, 72).asImageBitmap() }
                        SuperArrow(
                            title = pack.label,
                            summary = if (isSelected) "● Применено" else pack.packageName,
                            leftAction = { Image(bitmap = bmp, contentDescription = null, modifier = Modifier.size(32.dp).padding(end = 8.dp)) },
                            onClick = {
                                activePack = pack.packageName
                                PrefsHelper.putSystemString(context, "alpha_icon_pack", pack.packageName)
                                PrefsHelper.putSystemString(context, "kx_icon_pack", pack.packageName)
                                PrefsHelper.runShell("killall com.miui.home", context)
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
