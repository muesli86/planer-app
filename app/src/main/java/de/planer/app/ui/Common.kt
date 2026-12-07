package de.planer.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val German: Locale = Locale.GERMANY
val DateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d. MMMM yyyy", German)
val ShortDateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", German)

fun formatTime(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

fun formatEuro(value: Double): String = NumberFormat.getCurrencyInstance(German).format(value)

/** Akzeptiert "1,29", "1.29" und "1,29 €". */
fun parseEuro(text: String): Double? =
    text.replace("€", "").replace(" ", "").replace(',', '.').toDoubleOrNull()

fun pickDate(context: Context, initial: LocalDate, onPicked: (LocalDate) -> Unit) {
    DatePickerDialog(context, { _, y, m, d -> onPicked(LocalDate.of(y, m + 1, d)) },
        initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
}

fun pickTime(context: Context, initialMinutes: Int?, onPicked: (Int) -> Unit) {
    val start = initialMinutes ?: (9 * 60)
    TimePickerDialog(context, { _, h, min -> onPicked(h * 60 + min) }, start / 60, start % 60, true).show()
}

@Composable
fun EmptyHint(title: String, text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(text, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
