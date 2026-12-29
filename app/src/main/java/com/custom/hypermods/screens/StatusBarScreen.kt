package com.custom.hypermods.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.custom.hypermods.PrefsHelper
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.extra.*

@Composable
fun StatusBarScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()

    var clockSeconds by remember { mutableStateOf(PrefsHelper.getSecureInt(context, "clock_seconds", 0) == 1) }
    val clockPosItems = listOf("Слева (стандарт)", "По центру", "Справа", "Скрыть часы")
    var clockPos by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_clock_position", 0)) }
    val dateShowItems = listOf("Скрыть дату", "Короткая (29.12)", "День недели (Вт, 29 дек)", "Полная (29 дек. 2026)")
    var dateStyle by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_clock_date_style", 0)) }
    val datePosItems = listOf("Слева от часов", "Справа от часов")
    var datePos by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_clock_date_position", 0)) }
    val batteryItems = listOf("Стандартный значок", "Круг (AOSP Circle)", "Пунктирный круг", "Только текст (%)", "Скрыть значок")
    var batteryStyle by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_battery_style", 0)) }
    val batteryBarItems = listOf("Выключен", "Сверху статус-бара", "Снизу статус-бара")
    var batteryBar by remember { mutableIntStateOf(PrefsHelper.getSystemInt(context, "alpha_battery_bar", 0)) }
    var netTraffic by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_net_traffic", 0) == 1) }
    var dt2sStatusbar by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "double_tap_sleep_gesture", 0) == 1) }

    var blacklist by remember { mutableStateOf(PrefsHelper.getSecureString(context, "icon_blacklist", "")) }
    fun isHidden(tag: String) = blacklist.split(",").contains(tag)
    fun toggleTag(tag: String, hide: Boolean) {
        val set = blacklist.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (hide) set.add(tag) else set.remove(tag)
        blacklist = set.joinToString(",")
        PrefsHelper.putSecureString(context, "icon_blacklist", blacklist)
    }

    Scaffold(topBar = { TopAppBar(title = "Строка состояния", scrollBehavior = scrollBehavior, navigationIcon = { IconButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp)) { Text("←") } }) }) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding()).nestedScroll(scrollBehavior.nestedScrollConnection)) {
            item {
                SmallTitle(text = "Часы и дата в статус-баре")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(title = "Секунды в часах", summary = "Отображать секунды в системном статус-баре", checked = clockSeconds, onCheckedChange = {
                        clockSeconds = it
                        PrefsHelper.putSecureInt(context, "clock_seconds", if (it) 1 else 0)
                    })
                    SuperDropdown(title = "Расположение часов", items = clockPosItems, selectedIndex = clockPos, onSelectedIndexChange = {
                        clockPos = it
                        PrefsHelper.putSystemInt(context, "alpha_clock_position", it)
                    })
                    SuperDropdown(title = "Отображение даты рядом с часами", items = dateShowItems, selectedIndex = dateStyle, onSelectedIndexChange = {
                        dateStyle = it
                        PrefsHelper.putSystemInt(context, "alpha_clock_date_style", it)
                    })
                    if (dateStyle > 0) {
                        SuperDropdown(title = "Позиция даты", items = datePosItems, selectedIndex = datePos, onSelectedIndexChange = {
                            datePos = it
                            PrefsHelper.putSystemInt(context, "alpha_clock_date_position", it)
                        })
                    }
                }
                SmallTitle(text = "Батарея, трафик и жесты")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperDropdown(title = "Стиль индикатора батареи", items = batteryItems, selectedIndex = batteryStyle, onSelectedIndexChange = {
                        batteryStyle = it
                        PrefsHelper.putSystemInt(context, "alpha_battery_style", it)
                    })
                    SuperDropdown(title = "Полоса заряда (Battery Bar)", items = batteryBarItems, selectedIndex = batteryBar, onSelectedIndexChange = {
                        batteryBar = it
                        PrefsHelper.putSystemInt(context, "alpha_battery_bar", it)
                    })
                    SuperSwitch(title = "Сетевой трафик в статус-баре", summary = "Отображение скорости приёма и передачи", checked = netTraffic, onCheckedChange = {
                        netTraffic = it
                        PrefsHelper.putSystemInt(context, "alpha_net_traffic", if (it) 1 else 0)
                        PrefsHelper.putSystemInt(context, "status_bar_show_network_speed", if (it) 1 else 0)
                    })
                    SuperSwitch(title = "Двойной тап по статус-бару для сна", summary = "Блокировка экрана двойным нажатием по строке состояния", checked = dt2sStatusbar, onCheckedChange = {
                        dt2sStatusbar = it
                        PrefsHelper.putSystemInt(context, "double_tap_sleep_gesture", if (it) 1 else 0)
                    })
                }
                SmallTitle(text = "Системные значки (Blacklist)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    val icons = listOf("volte" to "Скрыть VoLTE / HD", "vowifi" to "Скрыть VoWiFi", "nfc" to "Скрыть NFC", "alarm_clock" to "Скрыть будильник", "bluetooth" to "Скрыть Bluetooth", "wifi" to "Скрыть Wi-Fi", "vpn" to "Скрыть ключ VPN", "headset" to "Скрыть наушники", "mute" to "Скрыть режим «Без звука»")
                    icons.forEach { (tag, label) ->
                        var checked by remember { mutableStateOf(isHidden(tag)) }
                        SuperSwitch(title = label, checked = checked, onCheckedChange = {
                            checked = it
                            toggleTag(tag, it)
                        })
                    }
                }
                SmallTitle(text = "Применение")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(title = "Перезапустить SystemUI", summary = "Мгновенно обновить строку состояния и часы", onClick = { PrefsHelper.runShell("killall com.android.systemui", context) })
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
