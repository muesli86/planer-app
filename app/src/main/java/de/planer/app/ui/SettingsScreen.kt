package de.planer.app.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.planer.app.Settings
import de.planer.app.holidays.Bundesland
import de.planer.app.reminders.ReminderWorker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(nav: NavController) {
    val context = LocalContext.current
    var state by remember { mutableStateOf(Settings.bundesland(context)) }
    var hour by remember { mutableIntStateOf(Settings.reminderHour(context)) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Einstellungen") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Text("Erinnerungen", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    pickTime(context, hour * 60) { m ->
                        hour = m / 60
                        Settings.setReminderHour(context, hour)
                        ReminderWorker.schedule(context, replace = true)
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Täglich um %02d:00 Uhr erinnern".format(hour)) }
                OutlinedButton(onClick = {
                    ReminderWorker.runNow(context)
                    Toast.makeText(context, "Wenn heute oder morgen etwas ansteht, kommt gleich eine Benachrichtigung.", Toast.LENGTH_LONG).show()
                }, modifier = Modifier.fillMaxWidth()) { Text("Erinnerungen jetzt prüfen") }
            }
            HorizontalDivider(Modifier.padding(top = 16.dp))
            Text("Bundesland für Feiertage", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            Bundesland.entries.forEach { b ->
                ListItem(
                    modifier = Modifier.clickable { state = b; Settings.setBundesland(context, b) },
                    headlineContent = { Text(b.label) },
                    leadingContent = { RadioButton(selected = state == b, onClick = { state = b; Settings.setBundesland(context, b) }) },
                )
            }
        }
    }
}
