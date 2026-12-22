package com.example.workouttracker.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.workouttracker.data.AppPreferences
import com.example.workouttracker.data.HistoryOrder
import com.example.workouttracker.data.PreferenceStorage
import com.example.workouttracker.data.WeightUnit
import kotlinx.coroutines.launch

// Settings screen, built like the To-Do List settings screen (Ch. 9.3).
// It reads and writes PreferenceStorage directly, like the book's SettingsScreen.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
   modifier: Modifier = Modifier
) {
   val context = LocalContext.current
   val store = remember { PreferenceStorage(context) }
   val appPrefs = store.appPreferencesFlow.collectAsStateWithLifecycle(AppPreferences())
   val coroutineScope = rememberCoroutineScope()

   Scaffold(
      topBar = {
         TopAppBar(
            title = { Text("Settings") },
            colors = TopAppBarDefaults.topAppBarColors(
               containerColor = MaterialTheme.colorScheme.primaryContainer
            )
         )
      }
   ) { innerPadding ->
      Column(
         verticalArrangement = Arrangement.spacedBy(20.dp),
         modifier = modifier
            .padding(innerPadding)
            .fillMaxSize()
            .padding(16.dp)
      ) {
         ListSetting(
            title = "Weight unit",
            values = WeightUnit.entries.map { it.text },
            selectedIndex = appPrefs.value.weightUnit.ordinal,
            onItemClick = { index ->
               coroutineScope.launch {
                  store.saveWeightUnit(WeightUnit.entries[index])
               }
            }
         )

         ListSetting(
            title = "History order",
            values = HistoryOrder.entries.map { it.text },
            selectedIndex = appPrefs.value.historyOrder.ordinal,
            onItemClick = { index ->
               coroutineScope.launch {
                  store.saveHistoryOrder(HistoryOrder.entries[index])
               }
            }
         )

         SwitchSetting(
            title = "Confirm before deleting",
            checked = appPrefs.value.confirmDelete,
            onCheckedChange = { checked ->
               coroutineScope.launch {
                  store.saveConfirmDelete(checked)
               }
            }
         )

         HorizontalDivider()

         Text(
            text = "Exercise data from wger.de, used under a Creative Commons license.",
            style = MaterialTheme.typography.bodySmall
         )
      }
   }
}

// Dropdown setting from Figure 9.3.1
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListSetting(
   title: String,
   values: List<String>,
   selectedIndex: Int,
   onItemClick: (Int) -> Unit,
   modifier: Modifier = Modifier
) {
   var expanded by remember { mutableStateOf(false) }

   Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = modifier.fillMaxWidth()
   ) {
      Text(
         text = title,
         fontSize = 20.sp
      )
      ExposedDropdownMenuBox(
         expanded = expanded,
         onExpandedChange = { expanded = it },
      ) {
         TextField(
            value = values[selectedIndex],
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
               ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
               .menuAnchor(MenuAnchorType.PrimaryNotEditable)
               .width(170.dp)
         )
         ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
         ) {
            values.forEachIndexed { index, item ->
               DropdownMenuItem(
                  text = { Text(item) },
                  onClick = {
                     expanded = false
                     onItemClick(index)
                  }
               )
            }
         }
      }
   }
}

// On/off setting from Figure 9.3.3
@Composable
fun SwitchSetting(
   title: String,
   checked: Boolean,
   onCheckedChange: (Boolean) -> Unit,
   modifier: Modifier = Modifier
) {
   Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = modifier.fillMaxWidth()
   ) {
      Text(
         text = title,
         fontSize = 20.sp
      )
      Switch(
         checked = checked,
         onCheckedChange = onCheckedChange
      )
   }
}
