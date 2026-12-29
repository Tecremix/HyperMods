package com.custom.hypermods

import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        val root = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0D14"))
            setPadding(42, 96, 42, 64)
        }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(box)

        box.addView(TextView(this).apply {
            text = "TecRemix"
            textSize = 32f
            setTextColor(Color.WHITE)
            paint.isFakeBoldText = true
        })
        box.addView(TextView(this).apply {
            text = "HyperOS 4 Edition - Native Engine Active"
            textSize = 14f
            setTextColor(Color.parseColor("#7AA2F7"))
            setPadding(0, 6, 0, 36)
        })

        box.addView(sec("NEOGLASS & ВИЗУАЛ HYPEROS 4"))
        box.addView(card(
            toggle("Жидкое стекло (NeoGlass AGSL)", "tr_neoglass_enabled", true),
            slider("Сила размытия (Blur)", "tr_glass_blur", 85, 150),
            slider("Преломление граней (Refraction)", "tr_glass_refract", 45, 100),
            toggle("Супер-скругление окон (30dp)", "tr_round_corners", true)
        ))

        box.addView(sec("АНИМАЦИИ И SUPER ISLAND"))
        box.addView(card(
            toggle("Пружинная физика (HyperSpring)", "tr_spring_anim", true),
            toggle("Super Island 2.0 (Капсула камеры)", "tr_super_island", true),
            toggle("Принудительные 120 Гц везде", "tr_force_120hz", true)
        ))

        box.addView(sec("СТАТУС-БАР И СИСТЕМА"))
        box.addView(card(
            toggle("Секунды в часах статус-бара", "tr_clock_seconds", true),
            toggle("Дата рядом с часами", "tr_clock_date", false),
            toggle("Снятие запрета скриншотов (FLAG_SECURE)", "tr_disable_secure", true)
        ))

        box.addView(sec("СКРЫТЫЕ СИСТЕМНЫЕ МЕНЮ"))
        box.addView(card(
            btn("Инфо о телефоне (*#*#4636#*#*)", "com.android.settings", "com.android.settings.Settings\$TestingSettingsActivity"),
            btn("Доп. уменьшение яркости (Extra Dim)", "com.android.settings", "com.android.settings.Settings\$ReduceBrightColorsSettingsActivity"),
            btn("Инженерное меню (CIT)", "com.miui.cit", "com.miui.cit.CitLauncherActivity"),
            btn("История уведомлений", "com.android.settings", "com.android.settings.Settings\$NotificationHistoryActivity"),
            btn("Активные процессы (Running Services)", "com.android.settings", "com.android.settings.Settings\$DevRunningServicesActivity")
        ))

        setContentView(root)
    }

    private fun sec(t: String) = TextView(this).apply {
        text = t; textSize = 12f; setTextColor(Color.parseColor("#8A94A6"))
        paint.isFakeBoldText = true; setPadding(16, 28, 0, 12)
    }

    private fun card(vararg views: View) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(36, 24, 36, 24)
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE; cornerRadius = 64f
            setColor(Color.parseColor("#181C28")); setStroke(2, Color.parseColor("#2E374D"))
        }
        views.forEachIndexed { i, v ->
            addView(v)
            if (i < views.lastIndex) addView(View(context).apply {
                layoutParams = LinearLayout.LayoutParams(-1, 1).apply { setMargins(0, 16, 0, 16) }
                setBackgroundColor(Color.parseColor("#242A3B"))
            })
        }
    }

    private fun toggle(label: String, key: String, def: Boolean) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 8, 0, 8)
        addView(TextView(context).apply {
            text = label; textSize = 16f; setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        addView(Switch(context).apply {
            isChecked = Settings.System.getInt(contentResolver, key, if (def) 1 else 0) == 1
            setOnCheckedChangeListener { _, c -> runCatching { Settings.System.putInt(contentResolver, key, if (c) 1 else 0) } }
        })
    }

    private fun slider(label: String, key: String, def: Int, maxVal: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(0, 8, 0, 8)
        val cur = Settings.System.getInt(contentResolver, key, def)
        val tv = TextView(context).apply { text = "$label: $cur"; textSize = 14f; setTextColor(Color.parseColor("#B8C2D6")) }
        val sb = SeekBar(context).apply {
            max = maxVal; progress = cur
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    tv.text = "$label: $p"
                    if (u) runCatching { Settings.System.putInt(contentResolver, key, p) }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        addView(tv); addView(sb)
    }

    private fun btn(label: String, pkg: String, cls: String) = TextView(this).apply {
        text = "$label ->"; textSize = 16f; setTextColor(Color.parseColor("#A9C1FF")); setPadding(0, 14, 0, 14)
        setOnClickListener {
            runCatching {
                startActivity(Intent().apply { component = ComponentName(pkg, cls); addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
            }.onFailure { Toast.makeText(context, "Недоступно", Toast.LENGTH_SHORT).show() }
        }
    }
}
