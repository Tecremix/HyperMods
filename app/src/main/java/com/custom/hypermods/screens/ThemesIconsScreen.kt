package com.custom.hypermods.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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

    val wifiStyles = listOf("HyperOS (стандарт)", "AOSP / Pixel", "iOS / Signal", "Nothing Dot", "Aurora / Linear")
    val wifiOverlays = listOf("", "com.tecremix.overlay.wifi.aosp", "com.tecremix.overlay.wifi.ios", "com.tecremix.overlay.wifi.nothing", "com.tecremix.overlay.wifi.aurora")
    var wifiStyleIdx by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_wifi_icon_style", 0)) }

    val signalStyles = listOf("HyperOS (стандарт)", "AOSP Треугольник", "iOS Полоски", "Double / Dual", "Capsule")
    val signalOverlays = listOf("", "com.tecremix.overlay.signal.aosp", "com.tecremix.overlay.signal.ios", "com.tecremix.overlay.signal.dual", "com.tecremix.overlay.signal.capsule")
    var signalStyleIdx by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_signal_icon_style", 0)) }

    val shapeItems = listOf("По умолчанию", "Круг (Circle)", "Скворкл (Squircle)", "Капля (Teardrop)", "Шестиугольник")
    var shapeIdx by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_icon_shape", 0)) }

    val transItems = listOf("Выкл (стандарт)", "Лёгкая (15%)", "Средняя (30%)", "Стекло / Glass (50%)", "Максимальная (75%)")
    var menuTransIdx by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_menu_transparency", 0)) }
    var dialogBlur by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_dialog_blur", 1) == 1) }
    var transparentSettings by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_transparent_settings", 0) == 1) }

    Scaffold(topBar = { TopAppBar(title = "Темы, иконки и стекло", scrollBehavior = scrollBehavior, navigationIcon = { IconButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp)) { Text("←") } }) }) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding()).nestedScroll(scrollBehavior.nestedScrollConnection)) {
            item {
                SmallTitle(text = "Иконки приложений (Icon Packs)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(title = "Системные иконки по умолчанию", summary = if (activePack.isEmpty()) "Активно" else "Сбросить сторонний пак", onClick = {
                        activePack = ""
                        PrefsHelper.putSystemString(context, "alpha_icon_pack", "")
                        PrefsHelper.putSystemString(context, "kx_icon_pack", "")
                        PrefsHelper.runShell("killall com.miui.home", context)
                    })
                    if (iconPacks.isEmpty()) {
                        SuperArrow(title = "Сторонние Icon Packs не найдены", summary = "Установите любой пак иконок (Lawnicons, Delta, Pix и др.)", onClick = {})
                    } else {
                        iconPacks.forEach { pack ->
                            val isSelected = activePack == pack.packageName
                            val bmp = remember(pack.packageName) { pack.icon.toBitmap(72, 72).asImageBitmap() }
                            SuperArrow(
                                title = pack.label,
                                summary = if (isSelected) "● Применено (${pack.packageName})" else pack.packageName,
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
                }
                SmallTitle(text = "Системные иконки статус-бара (RRO)")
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
                    SuperDropdown(title = "Форма иконок в системе", items = shapeItems, selectedIndex = shapeIdx, onSelectedIndexChange = { idx ->
                        shapeIdx = idx
                        PrefsHelper.putSystemInt(context, "alpha_icon_shape", idx)
                    })
                }
                SmallTitle(text = "Прозрачные меню и окна (Glass UI)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperDropdown(title = "Прозрачность всплывающих меню", items = transItems, selectedIndex = menuTransIdx, onSelectedIndexChange = { idx ->
                        menuTransIdx = idx
                        PrefsHelper.putSystemInt(context, "alpha_menu_transparency", idx)
                    })
                    SuperSwitch(title = "Размытие под диалогами и меню", summary = "Живой блюр за всплывающими окнами системы", checked = dialogBlur, onCheckedChange = {
                        dialogBlur = it
                        PrefsHelper.putSystemInt(context, "alpha_dialog_blur", if (it) 1 else 0)
                    })
                    SuperSwitch(title = "Полупрозрачный фон Настроек", summary = "Эффект матового стекла в меню Settings (RRO)", checked = transparentSettings, onCheckedChange = {
                        transparentSettings = it
                        PrefsHelper.putSystemInt(context, "alpha_transparent_settings", if (it) 1 else 0)
                        val cmd = if (it) "cmd overlay enable --user 0 com.tecremix.overlay.settings.glass" else "cmd overlay disable com.tecremix.overlay.settings.glass"
                        PrefsHelper.runShell(cmd, context)
                    })
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
