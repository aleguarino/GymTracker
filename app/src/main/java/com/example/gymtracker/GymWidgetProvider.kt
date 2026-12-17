package com.example.gymtracker

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class GymWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, GymWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.gym_widget)
            val today = LocalDate.now()
            val monday = WorkoutStore.monday(today)
            val fmt = DateTimeFormatter.ofPattern("d MMM", Locale("es", "ES"))
            views.setTextViewText(R.id.widget_week, "${monday.format(fmt)} – ${monday.plusDays(6).format(fmt)}")
            var count = 0
            val ids = intArrayOf(R.id.day0, R.id.day1, R.id.day2, R.id.day3, R.id.day4, R.id.day5, R.id.day6)
            val labels = arrayOf("L", "M", "X", "J", "V", "S", "D")
            ids.forEachIndexed { index, viewId ->
                val date = monday.plusDays(index.toLong())
                val checked = WorkoutStore.has(context, date)
                if (checked) count++
                views.setTextViewText(viewId, if (checked) "✓" else labels[index])
                views.setTextColor(viewId, if (checked) 0xFFFFFFFF.toInt() else 0xFF475569.toInt())
                views.setInt(viewId, "setBackgroundResource", if (checked) R.drawable.day_checked else R.drawable.day_unchecked)
                val intent = Intent(context, ToggleDayReceiver::class.java).putExtra("date", date.toString())
                views.setOnClickPendingIntent(viewId, PendingIntent.getBroadcast(context, id * 10 + index, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            }
            views.setTextViewText(R.id.widget_count, "$count/7")
            val open = PendingIntent.getActivity(context, id, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.open_app, open)
            views.setOnClickPendingIntent(R.id.widget_title, open)
            manager.updateAppWidget(id, views)
        }
    }
}

class ToggleDayReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val value = intent.getStringExtra("date") ?: return
        runCatching { LocalDate.parse(value) }.getOrNull()?.let { WorkoutStore.toggle(context, it) }
        GymWidgetProvider.refresh(context)
    }
}
