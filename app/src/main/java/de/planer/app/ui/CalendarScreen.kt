package de.planer.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.planer.app.PlanerApp
import de.planer.app.Settings
import de.planer.app.data.Event
import de.planer.app.holidays.Holidays
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

/** Termin, der gerade im Dialog bearbeitet wird (id = 0 bedeutet neu). */
private data class EventDraft(val event: Event)

private const val PAGE_COUNT = 2400
private const val START_PAGE = PAGE_COUNT / 2

/** Ein Eintrag in "Nächste Termine". */
private data class Upcoming(val date: LocalDate, val minutes: Int?, val title: String, val kind: Int, val event: Event? = null)
private const val KIND_EVENT = 0
private const val KIND_BIRTHDAY = 1
private const val KIND_HOLIDAY = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(nav: NavController) {
    val context = LocalContext.current
    val app = PlanerApp.get(context)
    val scope = rememberCoroutineScope()
    val baseMonth = remember { YearMonth.now() }
    val pager = rememberPagerState(initialPage = START_PAGE) { PAGE_COUNT }
    val month = baseMonth.plusMonths((pager.currentPage - START_PAGE).toLong())
    var selectedDay by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selectedDay)
    val today = LocalDate.now()

    val state = remember { Settings.bundesland(context) }
    val birthdays by remember { app.db.birthdays().all() }.collectAsState(initial = emptyList())
    val dayEvents by remember(selectedDay) { app.db.events().between(selectedDay, selectedDay) }
        .collectAsState(initial = emptyList())
    val nextEvents by remember { app.db.events().upcoming(today.toEpochDay(), 20) }
        .collectAsState(initial = emptyList())

    val upcoming = remember(nextEvents, birthdays, state) {
        val list = mutableListOf<Upcoming>()
        nextEvents.forEach { list += Upcoming(LocalDate.ofEpochDay(it.epochDay), it.minutes, it.title, KIND_EVENT, it) }
        birthdays.forEach { b ->
            val next = listOf(today.year, today.year + 1).firstNotNullOfOrNull { y ->
                runCatching { LocalDate.of(y, b.month, b.day) }.getOrNull()?.takeIf { !it.isBefore(today) }
            }
            if (next != null) {
                val age = b.year?.let { next.year - it }
                list += Upcoming(next, null, "${b.name} hat Geburtstag" + (age?.let { " (wird $it)" } ?: ""), KIND_BIRTHDAY)
            }
        }
        (Holidays.forYear(today.year, state) + Holidays.forYear(today.year + 1, state))
            .filterKeys { !it.isBefore(today) && it.isBefore(today.plusDays(60)) }
            .forEach { (d, name) -> list += Upcoming(d, null, name, KIND_HOLIDAY) }
        list.sortedWith(compareBy({ it.date }, { it.minutes ?: -1 })).take(10)
    }

    var draft by remember { mutableStateOf<EventDraft?>(null) }

    fun jumpTo(date: LocalDate) {
        selectedDay = date.toEpochDay()
        val diff = (date.year - baseMonth.year) * 12 + (date.monthValue - baseMonth.monthValue)
        scope.launch { pager.animateScrollToPage(START_PAGE + diff) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Kalender") },
                actions = {
                    IconButton(onClick = { nav.navigate("birthdays") }) {
                        Icon(Icons.Filled.Cake, contentDescription = "Geburtstage")
                    }
                    IconButton(onClick = { nav.navigate("settings") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Einstellungen")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { draft = EventDraft(Event(title = "", epochDay = selectedDay)) }) {
                Icon(Icons.Filled.Add, contentDescription = "Termin hinzufügen")
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            item {
                MonthHeader(
                    month = month,
                    onPrev = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                    onNext = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                    onToday = { jumpTo(today) },
                )
                // Nach links/rechts wischen wechselt den Monat.
                HorizontalPager(state = pager, verticalAlignment = Alignment.Top) { page ->
                    val pageMonth = baseMonth.plusMonths((page - START_PAGE).toLong())
                    val holidays = remember(pageMonth.year, state) { Holidays.forYear(pageMonth.year, state) }
                    val events by remember(pageMonth) {
                        app.db.events().between(pageMonth.atDay(1).toEpochDay(), pageMonth.atEndOfMonth().toEpochDay())
                    }.collectAsState(initial = emptyList())
                    MonthGrid(
                        month = pageMonth,
                        selected = selected,
                        isHoliday = { it in holidays },
                        hasEvent = { d -> events.any { it.epochDay == d.toEpochDay() } },
                        hasBirthday = { d -> birthdays.any { it.month == d.monthValue && it.day == d.dayOfMonth } },
                        onSelect = { selectedDay = it.toEpochDay() },
                    )
                }
                HorizontalDivider(Modifier.padding(top = 8.dp))
                Text(
                    selected.format(DateFmt),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp),
                )
            }
            val holidayName = Holidays.forYear(selected.year, state)[selected]
            if (holidayName != null) {
                item {
                    ListItem(
                        headlineContent = { Text(holidayName, color = HolidayRed) },
                        supportingContent = { Text("Feiertag in ${state.label}") },
                        leadingContent = { Icon(Icons.Filled.Celebration, null, tint = HolidayRed) },
                    )
                }
            }
            val dayBirthdays = birthdays.filter { it.month == selected.monthValue && it.day == selected.dayOfMonth }
            items(dayBirthdays, key = { "b${it.id}" }) { b ->
                val age = b.year?.let { selected.year - it }
                ListItem(
                    headlineContent = { Text("${b.name} hat Geburtstag") },
                    supportingContent = if (age != null) { { Text("wird $age Jahre") } } else null,
                    leadingContent = { Icon(Icons.Filled.Cake, null, tint = MaterialTheme.colorScheme.tertiary) },
                )
            }
            items(dayEvents, key = { "e${it.id}" }) { e ->
                ListItem(
                    modifier = Modifier.clickable { draft = EventDraft(e) },
                    headlineContent = { Text(e.title) },
                    supportingContent = {
                        val time = e.minutes?.let { "${formatTime(it)} Uhr" } ?: "Ganztägig"
                        Text(if (e.note.isNotBlank()) "$time · ${e.note.lineSequence().first()}" else time, maxLines = 1)
                    },
                    leadingContent = { Icon(Icons.Filled.Event, null, tint = MaterialTheme.colorScheme.primary) },
                )
            }
            if (holidayName == null && dayBirthdays.isEmpty() && dayEvents.isEmpty()) {
                item {
                    Text(
                        "Keine Einträge an diesem Tag.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            // ---- Nächste Termine ----
            item {
                HorizontalDivider(Modifier.padding(top = 8.dp))
                Text(
                    "Nächste Termine",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp),
                )
            }
            if (upcoming.isEmpty()) {
                item {
                    Text(
                        "Nichts geplant. Tippe auf +, um einen Termin einzutragen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
            items(upcoming) { u ->
                val days = ChronoUnit.DAYS.between(today, u.date)
                val whenText = when (days) {
                    0L -> "Heute"
                    1L -> "Morgen"
                    else -> u.date.format(ShortWeekdayFmt)
                } + (u.minutes?.let { ", ${formatTime(it)} Uhr" } ?: "")
                ListItem(
                    modifier = Modifier.clickable {
                        if (u.event != null) draft = EventDraft(u.event)
                        jumpTo(u.date)
                    },
                    headlineContent = { Text(u.title, color = if (u.kind == KIND_HOLIDAY) HolidayRed else Color.Unspecified) },
                    supportingContent = { Text(whenText) },
                    leadingContent = {
                        when (u.kind) {
                            KIND_BIRTHDAY -> Icon(Icons.Filled.Cake, null, tint = MaterialTheme.colorScheme.tertiary)
                            KIND_HOLIDAY -> Icon(Icons.Filled.Celebration, null, tint = HolidayRed)
                            else -> Icon(Icons.Filled.Event, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                )
            }
            item { Spacer(Modifier.height(88.dp)) }
        }
    }

    draft?.let { d ->
        EventDialog(
            initial = d.event,
            onDismiss = { draft = null },
            onSave = { e ->
                draft = null
                scope.launch { app.db.events().upsert(e) }
                jumpTo(LocalDate.ofEpochDay(e.epochDay))
            },
            onDelete = if (d.event.id != 0L) {
                { draft = null; scope.launch { app.db.events().delete(d.event) } }
            } else null,
        )
    }
}

private val ShortWeekdayFmt = java.time.format.DateTimeFormatter.ofPattern("EEE, d. MMM", German)

@Composable
private fun MonthHeader(month: YearMonth, onPrev: () -> Unit, onNext: () -> Unit, onToday: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrev) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Voriger Monat") }
        Text(
            "${month.month.getDisplayName(TextStyle.FULL_STANDALONE, German)} ${month.year}",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = onNext) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Nächster Monat") }
        TextButton(onClick = onToday) { Text("Heute") }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    selected: LocalDate,
    isHoliday: (LocalDate) -> Boolean,
    hasEvent: (LocalDate) -> Boolean,
    hasBirthday: (LocalDate) -> Boolean,
    onSelect: (LocalDate) -> Unit,
) {
    val today = LocalDate.now()
    val offset = month.atDay(1).dayOfWeek.value - 1 // Montag = 0
    val days = month.lengthOfMonth()
    val rows = (offset + days + 6) / 7
    Column(Modifier.padding(horizontal = 8.dp)) {
        Row {
            DayOfWeek.values().forEach { dow ->
                Text(
                    dow.getDisplayName(TextStyle.SHORT, German).removeSuffix("."),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (dow == DayOfWeek.SUNDAY) HolidayRed else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        for (r in 0 until rows) {
            Row {
                for (c in 0 until 7) {
                    val dayNum = r * 7 + c - offset + 1
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (dayNum in 1..days) {
                            val date = month.atDay(dayNum)
                            DayCell(
                                date = date,
                                isSelected = date == selected,
                                isToday = date == today,
                                red = isHoliday(date) || date.dayOfWeek == DayOfWeek.SUNDAY,
                                event = hasEvent(date),
                                birthday = hasBirthday(date),
                                onClick = { onSelect(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    red: Boolean,
    event: Boolean,
    birthday: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val bg = when {
        isSelected -> colors.primary
        isToday -> colors.primaryContainer
        else -> Color.Transparent
    }
    val fg = when {
        isSelected -> colors.onPrimary
        red -> HolidayRed
        else -> colors.onSurface
    }
    Column(
        Modifier.padding(3.dp).fillMaxSize().clip(CircleShape).background(bg).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            date.dayOfMonth.toString(),
            color = fg,
            fontWeight = if (isToday || red) FontWeight.Bold else FontWeight.Normal,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.height(6.dp)) {
            if (event) Dot(if (isSelected) colors.onPrimary else colors.primary)
            if (birthday) Dot(if (isSelected) colors.onPrimary else colors.tertiary)
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(Modifier.size(5.dp).clip(CircleShape).background(color))
}

@Composable
private fun EventDialog(
    initial: Event,
    onDismiss: () -> Unit,
    onSave: (Event) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial.title) }
    var date by remember { mutableStateOf(LocalDate.ofEpochDay(initial.epochDay)) }
    var minutes by remember { mutableStateOf(initial.minutes) }
    var note by remember { mutableStateOf(initial.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0L) "Neuer Termin" else "Termin bearbeiten") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Titel") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { pickDate(context, date) { date = it } }, modifier = Modifier.fillMaxWidth()) {
                    Text(date.format(DateFmt))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { pickTime(context, minutes) { minutes = it } }, modifier = Modifier.weight(1f)) {
                        Text(minutes?.let { "${formatTime(it)} Uhr" } ?: "Ganztägig")
                    }
                    if (minutes != null) {
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = { minutes = null }) { Text("Ganztägig") }
                    }
                }
                OutlinedTextField(note, { note = it }, label = { Text("Notiz") }, minLines = 2, maxLines = 5,
                    modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onSave(initial.copy(title = title.trim(), epochDay = date.toEpochDay(), minutes = minutes, note = note.trim())) },
            ) { Text("Speichern") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text("Löschen", color = HolidayRed) }
                TextButton(onClick = onDismiss) { Text("Abbrechen") }
            }
        },
    )
}
