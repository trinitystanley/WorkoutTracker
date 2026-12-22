package com.example.workouttracker.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

// Saves app settings in a Preferences DataStore. Same structure as
// PreferenceStorage in the To-Do List app (Ch. 9.2, Figure 9.2.3).
class PreferenceStorage(private val context: Context) {

   companion object {
      private val Context.dataStore by preferencesDataStore("app_prefs")

      private object PreferenceKeys {
         val WEIGHT_UNIT = stringPreferencesKey("weightUnit")
         val HISTORY_ORDER = stringPreferencesKey("historyOrder")
         val CONFIRM_DELETE = booleanPreferencesKey("confirmDelete")
      }
   }

   // Emits a new AppPreferences every time a setting changes
   val appPreferencesFlow = context.dataStore.data.map { preferences ->
      val weightUnit = preferences[PreferenceKeys.WEIGHT_UNIT] ?: WeightUnit.LB.name
      val historyOrder = preferences[PreferenceKeys.HISTORY_ORDER] ?: HistoryOrder.NEWEST_FIRST.name
      val confirmDelete = preferences[PreferenceKeys.CONFIRM_DELETE] ?: true

      AppPreferences(
         enumValueOf<WeightUnit>(weightUnit),
         enumValueOf<HistoryOrder>(historyOrder),
         confirmDelete
      )
   }

   suspend fun saveWeightUnit(unit: WeightUnit) {
      context.dataStore.edit { preferences ->
         preferences[PreferenceKeys.WEIGHT_UNIT] = unit.name
      }
   }

   suspend fun saveHistoryOrder(order: HistoryOrder) {
      context.dataStore.edit { preferences ->
         preferences[PreferenceKeys.HISTORY_ORDER] = order.name
      }
   }

   suspend fun saveConfirmDelete(confirm: Boolean) {
      context.dataStore.edit { preferences ->
         preferences[PreferenceKeys.CONFIRM_DELETE] = confirm
      }
   }
}
