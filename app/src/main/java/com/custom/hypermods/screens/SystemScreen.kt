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
fun SystemScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()

    var extraDim by remember { mutableStateOf(PrefsHelper.getSecureInt(context, "reduce_bright_colors_activated", 0) == 1) }
    var fastLongPress by remember { mutableStateOf(PrefsHelper.getSecureInt(context, "long_press_timeout", 400) <= 250) }
    var skipAdbVerify by remember { mutableStateOf(PrefsHelper.getGlobalInt(context, "verifier_verify_adb_installs", 1) == 0) }

    var volSkipTrack by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_vol_skip_track", 0) == 1) }
    var disableSigCheck by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_disable_sig_check", 0) == 1) }
    var homeInfiniteScroll by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_home_infinite_scroll", 0) == 1) }

    val animOptions = listOf("Отключены (0x)", "0.25x", "0.5x", "0.75x", "Стандарт (1.0x)")
    val animValues = listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f)
    var selectedAnimIndex by remember {
        val current = PrefsHelper.getGlobalFloat(context, "window_animation_scale", 1.0f)
        val idx = animValues.indexOfFirst { kotlin.math.abs(it - current) < 0.05f }.let { if (it == -1) 4 else it }
        mutableIntStateOf(idx)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = "Система и интерфейс",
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
                SmallTitle(text = "Анимации и экран")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperDropdown(
                        title = "Скорость системных анимаций",
                        items = animOptions,
                        selectedIndex = selectedAnimIndex,
                        onSelectedIndexChange = { idx ->
                            selectedAnimIndex = idx
                            val scale = animValues[idx]
                            PrefsHelper.putGlobalFloat(context, "window_animation_scale", scale)
                            PrefsHelper.putGlobalFloat(context, "transition_animation_scale", scale)
                            PrefsHelper.putGlobalFloat(context, "animator_duration_scale", scale)
                        }
                    )
                    SuperSwitch(
                        title = "Сверхнизкая яркость (Extra Dim)",
                        summary = "Системное затемнение экрана ниже минимума",
                        checked = extraDim,
                        onCheckedChange = {
                            extraDim = it
                            PrefsHelper.putSecureInt(context, "reduce_bright_colors_activated", if (it) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Быстрый отклик удержания (250 мс)",
                        summary = "Уменьшает задержку долгого нажатия",
                        checked = fastLongPress,
                        onCheckedChange = {
                            fastLongPress = it
                            PrefsHelper.putSecureInt(context, "long_press_timeout", if (it) 250 else 400)
                        }
                    )
                }

                SmallTitle(text = "Кнопки, лаунчер и система (хуки)")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(
                        title = "Переключение треков кнопками громкости",
                        summary = "Удержание громкости при выключенном экране",
                        checked = volSkipTrack,
                        onCheckedChange = {
                            volSkipTrack = it
                            PrefsHelper.putSystemInt(context, "alpha_vol_skip_track", if (it) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Бесконечная прокрутка рабочего стола",
                        summary = "Зацикливание рабочих экранов в MiuiHome",
                        checked = homeInfiniteScroll,
                        onCheckedChange = {
                            homeInfiniteScroll = it
                            PrefsHelper.putSystemInt(context, "alpha_home_infinite_scroll", if (it) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Отключить проверку подписей APK (Core Patch)",
                        summary = "Установка модифицированных системных пакетов",
                        checked = disableSigCheck,
                        onCheckedChange = {
                            disableSigCheck = it
                            PrefsHelper.putSystemInt(context, "alpha_disable_sig_check", if (it) 1 else 0)
                        }
                    )
                    SuperSwitch(
                        title = "Отключить проверку ADB-установки",
                        summary = "Установка APK по USB/Wi-Fi без задержек",
                        checked = skipAdbVerify,
                        onCheckedChange = {
                            skipAdbVerify = it
                            PrefsHelper.putGlobalInt(context, "verifier_verify_adb_installs", if (it) 0 else 1)
                        }
                    )
                    SuperArrow(
                        title = "Перезапустить рабочий стол",
                        summary = "Перезагрузка лаунчера MiuiHome",
                        onClick = { PrefsHelper.runShell("killall com.miui.home", context) }
                    )
                }

                SmallTitle(text = "Скрытые инженерные меню")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(
                        title = "Информация о телефоне (*#*#4636#*#*)",
                        summary = "Выбор типов сетей (NR/LTE) и статистика радиомодуля",
                        onClick = {
                            PrefsHelper.openComponent(context, "com.android.phone", "com.android.phone.settings.RadioInfo")
                        }
                    )
                    SuperArrow(
                        title = "Инженерное меню Xiaomi (CIT)",
                        summary = "Аппаратные тесты датчиков и компонентов",
                        onClick = {
                            PrefsHelper.openComponent(context, "com.miui.cit", "com.miui.cit.CitLauncherActivity")
                        }
                    )
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
