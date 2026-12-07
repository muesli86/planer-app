package de.planer.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.planer.app.PlanerApp
import de.planer.app.data.Birthday
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdaysScreen(nav: NavController) {
    val app = PlanerApp.get(LocalContext.current)
    val scope = rememberCoroutineScope()
    val birthdays by remember { app.db.birthdays().all() }.collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<Birthday?>(null) }
    val today = LocalDate.now()

    fun nextDate(b: Birthday): LocalDate {
        val md = MonthDay.of(b.month, b.day)
        var d = if (md.isValidYear(today.year)) md.atYear(today.year) else LocalDate.of(today.year, 3, 1)
        if (d.isBefore(today)) d = if (md.isValidYear(today.year + 1)) md.atYear(today.year + 1) else LocalDate.of(today.year + 1, 3, 1)
        return d
    }
    val sorted = birthdays.sortedBy { nextDate(it) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Geburtstage") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = Birthday(name = "", month = today.monthValue, day = today.dayOfMonth) }) {
                Icon(Icons.Filled.Add, "Geburtstag hinzufügen")
            }
        },
    ) { padding ->
        if (sorted.isEmpty()) {
            Column(Modifier.padding(padding)) {
                EmptyHint("Noch keine Geburtstage", "Tippe auf +, um einen Geburtstag einzutragen. Du wirst am Vortag und am Tag selbst erinnert.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(sorted, key = { it.id }) { b ->
                    val next = nextDate(b)
                    val days = ChronoUnit.DAYS.between(today, next)
                    val whenText = when (days) {
                        0L -> "Heute!"
                        1L -> "Morgen"
                        else -> "in $days Tagen"
                    }
                    val age = b.year?.let { next.year - it }
                    ListItem(
                        modifier = Modifier.clickable { editing = b },
                        headlineContent = { Text(b.name) },
                        supportingContent = {
                            Text("%02d.%02d.".format(b.day, b.month) + (b.year?.toString() ?: "") +
                                " · $whenText" + (age?.let { " · wird $it" } ?: ""))
                        },
                        leadingContent = { Icon(Icons.Filled.Cake, null, tint = MaterialTheme.colorScheme.tertiary) },
                    )
                }
            }
        }
    }

    editing?.let { b ->
        BirthdayDialog(
            initial = b,
            onDismiss = { editing = null },
            onSave = { editing = null; scope.launch { app.db.birthdays().upsert(it) } },
            onDelete = if (b.id != 0L) { { editing = null; scope.launch { app.db.birthdays().delete(b) } } } else null,
        )
    }
}

@Composable
private fun BirthdayDialog(initial: Birthday, onDismiss: () -> Unit, onSave: (Birthday) -> Unit, onDelete: (() -> Unit)?) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial.name) }
    var date by remember {
        mutableStateOf(runCatching { LocalDate.of(initial.year ?: 2000, initial.month, initial.day) }
            .getOrElse { LocalDate.of(2000, initial.month, initial.day) })
    }
    var yearText by remember { mutableStateOf(initial.year?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0L) "Neuer Geburtstag" else "Geburtstag bearbeiten") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { pickDate(context, date) { date = it; if (yearText.isNotBlank()) yearText = it.year.toString() } },
                    modifier = Modifier.fillMaxWidth()) {
                    Text("Tag: %02d.%02d.".format(date.dayOfMonth, date.monthValue))
                }
                OutlinedTextField(
                    yearText, { yearText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Geburtsjahr (optional)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                onSave(initial.copy(name = name.trim(), month = date.monthValue, day = date.dayOfMonth,
                    year = yearText.toIntOrNull()?.takeIf { it in 1900..LocalDate.now().year }))
            }) { Text("Speichern") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text("Löschen", color = HolidayRed) }
                TextButton(onClick = onDismiss) { Text("Abbrechen") }
            }
        },
    )
}
