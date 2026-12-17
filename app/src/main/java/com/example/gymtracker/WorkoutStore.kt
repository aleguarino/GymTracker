package com.example.gymtracker

import android.content.Context
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object WorkoutStore {
    private const val PREFS = "gym_tracker_data"
    private const val KEY_DAYS = "workout_dates"

    fun all(context: Context): MutableSet<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_DAYS, emptySet())?.toMutableSet() ?: mutableSetOf()

    fun has(context: Context, date: LocalDate): Boolean = all(context).contains(date.toString())

    fun toggle(context: Context, date: LocalDate) {
        val days = all(context)
        if (!days.add(date.toString())) days.remove(date.toString())
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_DAYS, days).apply()
    }

    fun monday(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
}
