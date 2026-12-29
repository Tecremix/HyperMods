package com.custom.hypermods.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.custom.hypermods.PrefsHelper
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperDropdown
import top.yukonga.miuix.kmp.extra.SuperSwitch

@Composable
fun QuickSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()

    var disableBlur by remember { mutableStateOf(PrefsHelper.getGlobalInt(context, "disable_window_blurs", 0) == 1) }
    var bubblesEnabled by remember { mutableStateOf(PrefsHelper.getSecureInt(context, "notification_bubbles", 1) == 1) }

    val qsColumns = listOf("4 столбца (стандарт)", "5 столбцов", "6 столбцов")
    var qsColIndex by remember {
        mutableIntStateOf((PrefsHelper.getSystemInt(context, "alpha_qs_columns", 4) - 4).coerceIn(0, 2))
    }

    var lockPowerMenu by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_lockscreen_power_menu", 0) == 1) }
    var torchLongPower by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_torch_long_power", 0) == 1) }
    var fpWakeUnlock by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_fp_unlock_reboot", 0) == 1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = "Шторка и блокировка",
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
                SmallTitle(text = "Центр управления и шторка")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperDropdown(
                        title = "Сетка тайлов в шторке (хук SystemUI)",
                        items = qsColumns,
                        selectedIndex = qsColIndex,
                        onSelectedIndexChange = {
                            qsColIndex = it
                            PrefsHelper.putSystemInt(context, "alpha_qs_columns", it + 4)
                        }
                    )
                    SuperSwitch(
                        title = "Отключить размытие окон (Blur)",
                        summary = "Системный параметр disable_window_blurs",
                        checked = disableBlur,
                        onCheckedChange = {
                            disableBlur = it
                            PrefsHelper.putGlobalInt(context, "disable_window_blurs", if (it) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Всплывающие пузырьки (Bubbles)",
                        summary = "Разрешить чаты в плавающих пузырьках",
                        checked = bubblesEnabled,
                        onCheckedChange = {
                            bubblesEnabled = it
                            PrefsHelper.putSecureInt(context, "notification_bubbles", if (it) 1 else 0)
                        }
                    )
                    SuperArrow(
                        title = "Журнал уведомлений Android",
                        summary = "Просмотр всех полученных и смахнутых уведомлений",
                        onClick = {
                            PrefsHelper.openComponent(
                                context,
                                "com.android.settings",
                                "com.android.settings.notification.history.NotificationHistoryActivity"
                            )
                        }
                    )
                }

                SmallTitle(text = "Экран блокировки (хуки SystemUI / Services)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(
                        title = "Блокировать меню питания на локскрине",
                        summary = "Запрет выключения телефона без разблокировки",
                        checked = lockPowerMenu,
                        onCheckedChange = {
                            lockPowerMenu = it
                            PrefsHelper.putSystemInt(context, "alpha_lockscreen_power_menu", if (it) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Фонарик кнопкой питания",
                        summary = "Удержание кнопки питания при выключенном экране",
                        checked = torchLongPower,
                        onCheckedChange = {
                            torchLongPower = it
                            PrefsHelper.putSystemInt(context, "alpha_torch_long_power", if (it) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Разблокировка отпечатком после перезагрузки",
                        summary = "Разрешить сканер без первого ввода PIN-кода",
                        checked = fpWakeUnlock,
                        onCheckedChange = {
                            fpWakeUnlock = it
                            PrefsHelper.putSystemInt(context, "alpha_fp_unlock_reboot", if (it) 1 else 0)
                        }
                    )
                }

                SmallTitle(text = "Применение")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(
                        title = "Перезапустить SystemUI",
                        summary = "Применить изменения шторки и экрана блокировки",
                        onClick = { PrefsHelper.runShell("killall com.android.systemui", context) }
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
