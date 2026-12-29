package com.custom.hypermods.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.custom.hypermods.PrefsHelper
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperDropdown
import top.yukonga.miuix.kmp.extra.SuperSwitch

@Composable
fun StatusBarScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()

    var showSeconds by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "clock_seconds", 0) == 1) }
    var blacklist by remember { mutableStateOf(PrefsHelper.getSecureString(context, "icon_blacklist")) }

    val clockPositions = listOf("Слева (стандарт)", "По центру", "Справа")
    var clockPosIndex by remember {
        mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_clock_position", 0).coerceIn(0, 2))
    }

    val batteryStyles = listOf("Стандартный значок", "Круг (AOSP)", "Только текст %", "Скрыт")
    var batteryStyleIndex by remember {
        mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_battery_style", 0).coerceIn(0, 3))
    }

    var netTraffic by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_net_traffic", 0) == 1) }

    fun toggleIcon(icon: String, hide: Boolean) {
        val set = blacklist.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
        if (hide) set.add(icon) else set.remove(icon)
        val updated = set.joinToString(",")
        blacklist = updated
        PrefsHelper.putSecureString(context, "icon_blacklist", updated)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = "Строка состояния",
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
                SmallTitle(text = "Часы и батарея")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(
                        title = "Секунды в часах",
                        summary = "Отображать секунды в системном статус-баре",
                        checked = showSeconds,
                        onCheckedChange = {
                            showSeconds = it
                            PrefsHelper.putSystemInt(context, "clock_seconds", if (it) 1 else 0)
                        }
                    )
                    SuperDropdown(
                        title = "Расположение часов (хук SystemUI)",
                        items = clockPositions,
                        selectedIndex = clockPosIndex,
                        onSelectedIndexChange = {
                            clockPosIndex = it
                            PrefsHelper.putSystemInt(context, "alpha_clock_position", it)
                        }
                    )
                    SuperDropdown(
                        title = "Стиль индикатора батареи (хук SystemUI)",
                        items = batteryStyles,
                        selectedIndex = batteryStyleIndex,
                        onSelectedIndexChange = {
                            batteryStyleIndex = it
                            PrefsHelper.putSystemInt(context, "alpha_battery_style", it)
                        }
                    )
                    SuperSwitch(
                        title = "Сетевой трафик в статус-баре",
                        summary = "Отображение скорости приёма и передачи",
                        checked = netTraffic,
                        onCheckedChange = {
                            netTraffic = it
                            PrefsHelper.putSystemInt(context, "alpha_net_traffic", if (it) 1 else 0)
                        }
                    )
                }

                SmallTitle(text = "Системные значки (Blacklist)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(
                        title = "Скрыть NFC",
                        checked = blacklist.contains("nfc"),
                        onCheckedChange = { toggleIcon("nfc", it) }
                    )
                    SuperSwitch(
                        title = "Скрыть будильник",
                        checked = blacklist.contains("alarm_clock"),
                        onCheckedChange = { toggleIcon("alarm_clock", it) }
                    )
                    SuperSwitch(
                        title = "Скрыть Bluetooth",
                        checked = blacklist.contains("bluetooth"),
                        onCheckedChange = { toggleIcon("bluetooth", it) }
                    )
                    SuperSwitch(
                        title = "Скрыть Wi-Fi",
                        checked = blacklist.contains("wifi"),
                        onCheckedChange = { toggleIcon("wifi", it) }
                    )
                    SuperSwitch(
                        title = "Скрыть режим «Без звука»",
                        checked = blacklist.contains("volume"),
                        onCheckedChange = { toggleIcon("volume", it) }
                    )
                }

                SmallTitle(text = "Применение")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(
                        title = "Перезапустить SystemUI",
                        summary = "Мгновенно обновить строку состояния и шторку",
                        onClick = { PrefsHelper.runShell("killall com.android.systemui", context) }
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
