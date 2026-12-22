package com.example.workouttracker.data

// App settings and their default values, like AppPreferences in the To-Do List app (Ch. 9.2)

enum class WeightUnit(val text: String) {
   LB("lb"),
   KG("kg")
}

enum class HistoryOrder(val text: String) {
   NEWEST_FIRST("Newest first"),
   OLDEST_FIRST("Oldest first")
}

class AppPreferences(
   val weightUnit: WeightUnit = WeightUnit.LB,
   val historyOrder: HistoryOrder = HistoryOrder.NEWEST_FIRST,
   val confirmDelete: Boolean = true
)
