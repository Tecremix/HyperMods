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
fun SystemScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    var force120Hz by remember { mutableStateOf(PrefsHelper.getSystemFloat(context, "min_refresh_rate", 60f) >= 119f) }
    var disableSecureFlag by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_disable_secure_flag", 0) == 1) }
    var extraDim by remember { mutableStateOf(PrefsHelper.getSecureInt(context, "reduce_bright_colors_activated", 0) == 1) }
    var fastLongPress by remember { mutableStateOf(PrefsHelper.getSecureInt(context, "long_press_timeout", 400) <= 250) }
    var skipAdbVerify by remember { mutableStateOf(PrefsHelper.getGlobalInt(context, "verifier_verify_adb_installs", 1) == 0) }
    var volSkipTrack by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_vol_skip_track", 0) == 1) }
    var homeInfiniteScroll by remember { mutableStateOf(PrefsHelper.getSystemInt(context, "alpha_home_infinite_scroll", 0) == 1) }
    val animOptions = listOf("Отключены (0x)", "0.25x", "0.5x", "0.75x", "Стандарт (1.0x)")
    val animValues = listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f)
    var selectedAnimIndex by remember {
        val current = PrefsHelper.getGlobalFloat(context, "window_animation_scale", 1.0f)
        val idx = animValues.indexOfFirst { kotlin.math.abs(it - current) < 0.05f }.let { if (it == -1) 4 else it }
        mutableIntStateOf(idx)
    }

    Scaffold(topBar = { TopAppBar(title = "Система и Turbo OS", scrollBehavior = scrollBehavior, navigationIcon = { IconButton(onClick = onBack, modifier = Modifier.padding(start = 12.dp)) { Text("←") } }) }) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding()).nestedScroll(scrollBehavior.nestedScrollConnection)) {
            item {
                SmallTitle(text = "Turbo OS: Экран и свобода")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(title = "Принудительные 120 Гц везде", summary = "Фиксирует максимальную герцовку во всех приложениях", checked = force120Hz, onCheckedChange = {
                        force120Hz = it
                        val hz = if (it) "120.0" else "60.0"
                        PrefsHelper.runShell("settings put system min_refresh_rate $hz; settings put system peak_refresh_rate 120.0; settings put system user_refresh_rate 120", context)
                    })
                    SuperSwitch(title = "Разрешить скриншоты везде (FLAG_SECURE)", summary = "Снимает запрет на скриншоты и запись экрана в банках и мессенджерах", checked = disableSecureFlag, onCheckedChange = {
                        disableSecureFlag = it
                        PrefsHelper.putSystemInt(context, "alpha_disable_secure_flag", if (it) 1 else 0)
                    })
                    SuperDropdown(title = "Скорость системных анимаций", items = animOptions, selectedIndex = selectedAnimIndex, onSelectedIndexChange = { idx ->
                        selectedAnimIndex = idx; val scale = animValues[idx]
                        PrefsHelper.putGlobalFloat(context, "window_animation_scale", scale)
                        PrefsHelper.putGlobalFloat(context, "transition_animation_scale", scale)
                        PrefsHelper.putGlobalFloat(context, "animator_duration_scale", scale)
                    })
                    SuperSwitch(title = "Сверхнизкая яркость (Extra Dim)", summary = "Системное затемнение экрана ниже минимума", checked = extraDim, onCheckedChange = { extraDim = it; PrefsHelper.putSecureInt(context, "reduce_bright_colors_activated", if (it) 1 else 0) })
                    SuperSwitch(title = "Быстрый отклик удержания (250 мс)", summary = "Уменьшает задержку долгого нажатия", checked = fastLongPress, onCheckedChange = { fastLongPress = it; PrefsHelper.putSecureInt(context, "long_press_timeout", if (it) 250 else 400) })
                }
                SmallTitle(text = "Кнопки, лаунчер и система")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperSwitch(title = "Переключение треков кнопками громкости", summary = "Удержание громкости при выключенном экране", checked = volSkipTrack, onCheckedChange = { volSkipTrack = it; PrefsHelper.putSystemInt(context, "alpha_vol_skip_track", if (it) 1 else 0) })
                    SuperSwitch(title = "Бесконечная прокрутка рабочего стола", summary = "Зацикливание рабочих экранов в MiuiHome", checked = homeInfiniteScroll, onCheckedChange = { homeInfiniteScroll = it; PrefsHelper.putSystemInt(context, "alpha_home_infinite_scroll", if (it) 1 else 0) })
                    SuperSwitch(title = "Отключить проверку ADB-установки", summary = "Установка APK по USB/Wi-Fi без задержек", checked = skipAdbVerify, onCheckedChange = { skipAdbVerify = it; PrefsHelper.putGlobalInt(context, "verifier_verify_adb_installs", if (it) 0 else 1) })
                    SuperArrow(title = "Перезапустить рабочий стол", summary = "Перезагрузка лаунчера MiuiHome", onClick = { PrefsHelper.runShell("killall com.miui.home", context) })
                }
                SmallTitle(text = "Скрытые инженерные меню")
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SuperArrow(title = "Информация о телефоне (*#*#4636#*#*)", summary = "Выбор типов сетей (NR/LTE) и статистика радиомодуля", onClick = { PrefsHelper.openComponent(context, "com.android.phone", "com.android.phone.settings.RadioInfo") })
                    SuperArrow(title = "Инженерное меню Xiaomi (CIT)", summary = "Аппаратные тесты датчиков и компонентов", onClick = { PrefsHelper.openComponent(context, "com.miui.cit", "com.miui.cit.CitLauncherActivity") })
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}
