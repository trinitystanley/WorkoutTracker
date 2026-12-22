package com.example.workouttracker.ui

import com.example.workouttracker.data.WeightUnit
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

// Helper functions for showing dates, numbers, and weights the same way on every screen.

// Ex: "Mon, Nov 30"
fun formatDate(millis: Long): String =
   SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(millis))

// Ex: 135.0 -> "135", 42.46 -> "42.5"
fun formatNumber(value: Double): String =
   if (value % 1.0 == 0.0) value.toInt().toString()
   else String.format(Locale.getDefault(), "%.1f", value)

// Ex: 2700 -> "45 min"
fun formatDuration(seconds: Int): String = "${seconds / 60} min"

// ---- Weight units ----
// Weights are always saved in pounds (see WorkoutSet.kt). These functions convert
// only for display, so switching between lb and kg never changes saved data.

private const val KG_PER_LB = 0.45359237

// Pounds -> the unit the user picked in Settings, rounded to 1 decimal place
fun toDisplayWeight(pounds: Double, unit: WeightUnit): Double =
   if (unit == WeightUnit.KG) (pounds * KG_PER_LB * 10).roundToLong() / 10.0
   else pounds

// A weight typed in the user's unit -> pounds, for saving
fun toPounds(value: Double, unit: WeightUnit): Double =
   if (unit == WeightUnit.KG) value / KG_PER_LB
   else value

// Ex: formatWeight(135.0, KG) -> "61.2 kg"
fun formatWeight(pounds: Double, unit: WeightUnit): String =
   "${formatNumber(toDisplayWeight(pounds, unit))} ${unit.text}"

// Total volume (weight x reps of every set), ex: "4,250 lb"
fun formatVolume(pounds: Double, unit: WeightUnit): String =
   "${NumberFormat.getIntegerInstance().format(toDisplayWeight(pounds, unit).roundToLong())} ${unit.text}"
