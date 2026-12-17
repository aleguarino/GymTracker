package com.example.gymtracker

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private var selectedMonday: LocalDate = WorkoutStore.monday(LocalDate.now())
    private val green = Color.rgb(22, 163, 74)
    private val dark = Color.rgb(23, 32, 42)
    private val muted = Color.rgb(100, 116, 139)
    private val es = Locale("es", "ES")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedMonday = WorkoutStore.monday(LocalDate.now())
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(Color.rgb(248, 250, 252))
        }
        setContentView(root)
        render()
    }

    override fun onResume() { super.onResume(); if (::root.isInitialized) render() }

    private fun render() {
        root.removeAllViews()
        root.addView(text("GYM TRACKER", 13f, green, true))
        root.addView(text("Mi historial", 28f, dark, true).apply { setPadding(0, dp(5), 0, dp(16)) })
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val prev = Button(this).apply { text = "‹"; setOnClickListener { selectedMonday = selectedMonday.minusWeeks(1); render() } }
        val next = Button(this).apply { text = "›"; isEnabled = selectedMonday.isBefore(WorkoutStore.monday(LocalDate.now())); setOnClickListener { selectedMonday = selectedMonday.plusWeeks(1); render() } }
        val formatter = DateTimeFormatter.ofPattern("d MMM", es)
        val range = TextView(this).apply { text = "${selectedMonday.format(formatter)} – ${selectedMonday.plusDays(6).format(formatter)}"; textSize = 16f; setTextColor(dark); gravity = Gravity.CENTER; layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f) }
        nav.addView(prev); nav.addView(range); nav.addView(next)
        root.addView(nav)
        val dates = (0..6).map { selectedMonday.plusDays(it.toLong()) }
        val count = dates.count { WorkoutStore.has(this, it) }
        root.addView(text("$count de 7 días entrenados", 16f, green, true).apply { setPadding(0, dp(8), 0, dp(12)) })
        val days = arrayOf("LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB", "DOM")
        dates.forEachIndexed { i, date ->
            val done = WorkoutStore.has(this, date)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(7), dp(12), dp(7)); setBackgroundColor(Color.WHITE)
                val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(58)); params.bottomMargin = dp(7); layoutParams = params
            }
            val label = TextView(this).apply { text = "${days[i]}   ${date.format(DateTimeFormatter.ofPattern("d MMM", es))}"; textSize = 14f; setTextColor(dark); layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) }
            val button = Button(this).apply {
                text = if (done) "✓ Gimnasio" else "+ Marcar"
                setTextColor(if (done) Color.WHITE else green)
                setBackgroundColor(if (done) green else Color.rgb(232, 245, 236))
                setOnClickListener { WorkoutStore.toggle(this@MainActivity, date); GymWidgetProvider.refresh(this@MainActivity); render() }
            }
            row.addView(label); row.addView(button); root.addView(row)
        }
        root.addView(text("Resumen de semanas", 20f, dark, true).apply { setPadding(0, dp(18), 0, dp(8)) })
        val all = WorkoutStore.all(this).mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
        val current = WorkoutStore.monday(LocalDate.now())
        val earliest = all.minOfOrNull { WorkoutStore.monday(it) } ?: current
        val weeks = generateSequence(current) { previous ->
            if (previous.isAfter(earliest)) previous.minusWeeks(1) else null
        }.toList()
        weeks.forEach { monday ->
            val total = (0..6).count { monday.plusDays(it.toLong()) in all }
            val summary = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), dp(10), dp(12), dp(10)); setBackgroundColor(Color.WHITE) }
            val title = TextView(this).apply { text = "${monday.format(formatter)} – ${monday.plusDays(6).format(formatter)}"; textSize = 13f; setTextColor(dark); layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) }
            val totalText = TextView(this).apply { text = "$total/7 días"; textSize = 13f; setTextColor(if (total > 0) green else muted) }
            summary.addView(title); summary.addView(totalText)
            summary.setOnClickListener { selectedMonday = monday; render() }
            val p = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)); p.bottomMargin = dp(5); root.addView(summary, p)
        }
        root.addView(text("Tus registros se guardan únicamente en este móvil.", 12f, muted, false).apply { setPadding(0, dp(16), 0, 0) })
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
