package de.planer.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import de.planer.app.PlanerApp
import de.planer.app.data.PriceEntry
import de.planer.app.data.ShoppingItem
import kotlinx.coroutines.launch

private val CommonStores = listOf("Aldi", "Lidl", "Rewe", "Edeka", "Kaufland", "Penny", "Netto", "Norma", "dm", "Rossmann")

private fun key(name: String) = name.trim().lowercase()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen() {
    val app = PlanerApp.get(LocalContext.current)
    val scope = rememberCoroutineScope()
    val items by remember { app.db.shopping().items() }.collectAsState(initial = emptyList())
    val prices by remember { app.db.shopping().prices() }.collectAsState(initial = emptyList())
    var input by rememberSaveable { mutableStateOf("") }
    var priceFor by remember { mutableStateOf<ShoppingItem?>(null) }

    // Pro Produkt und Geschäft nur der neueste Preis zählt.
    val latest: Map<String, List<PriceEntry>> = prices
        .groupBy { it.product }
        .mapValues { (_, list) -> list.distinctBy { it.store.lowercase() }.sortedBy { it.price } }

    fun add() {
        val name = input.trim()
        if (name.isNotEmpty()) scope.launch { app.db.shopping().upsert(ShoppingItem(name = name)) }
        input = ""
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Einkaufsliste") },
                actions = {
                    if (items.any { it.done }) {
                        IconButton(onClick = { scope.launch { app.db.shopping().clearDone() } }) {
                            Icon(Icons.Filled.DeleteSweep, "Erledigte entfernen")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.padding(16.dp, 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    input, { input = it },
                    placeholder = { Text("Was brauchst du?") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { add() }),
                    modifier = Modifier.weight(1f),
                )
                FilledIconButton(onClick = { add() }, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(Icons.Filled.Add, "Hinzufügen")
                }
            }

            val open = items.filter { !it.done }
            val summary = cheapestStoreSummary(open, latest)
            if (summary != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Storefront, null)
                        Text(summary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }

            if (items.isEmpty()) {
                EmptyHint(
                    "Die Einkaufsliste ist leer",
                    "Füge oben Artikel hinzu. Tippe auf das €-Zeichen bei einem Artikel, um Preise aus verschiedenen Geschäften zu merken. Die App zeigt dir dann, wo es am günstigsten ist.",
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(items, key = { it.id }) { item ->
                        val best = latest[key(item.name)]?.firstOrNull()
                        ListItem(
                            modifier = Modifier.clickable { scope.launch { app.db.shopping().upsert(item.copy(done = !item.done)) } },
                            leadingContent = {
                                Checkbox(item.done, onCheckedChange = { scope.launch { app.db.shopping().upsert(item.copy(done = it)) } })
                            },
                            headlineContent = {
                                Text(item.name, textDecoration = if (item.done) TextDecoration.LineThrough else null,
                                    color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                            },
                            supportingContent = if (best != null) {
                                { Text("Günstigst: ${formatEuro(best.price)} bei ${best.store}") }
                            } else null,
                            trailingContent = {
                                Row {
                                    IconButton(onClick = { priceFor = item }) { Icon(Icons.Filled.Euro, "Preise") }
                                    IconButton(onClick = { scope.launch { app.db.shopping().delete(item) } }) { Icon(Icons.Filled.Close, "Entfernen") }
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    priceFor?.let { item ->
        PriceDialog(
            item = item,
            known = latest[key(item.name)].orEmpty(),
            onAdd = { store, price -> scope.launch { app.db.shopping().upsertPrice(PriceEntry(product = key(item.name), store = store, price = price)) } },
            onDelete = { entry ->
                // Alle Einträge dieses Geschäfts für das Produkt löschen.
                scope.launch {
                    prices.filter { it.product == entry.product && it.store.equals(entry.store, true) }
                        .forEach { app.db.shopping().deletePrice(it) }
                }
            },
            onDismiss = { priceFor = null },
        )
    }
}

/** Zählt, in welchem Geschäft die meisten offenen Artikel am günstigsten sind. */
private fun cheapestStoreSummary(open: List<ShoppingItem>, latest: Map<String, List<PriceEntry>>): String? {
    val winners = open.mapNotNull { latest[key(it.name)]?.firstOrNull() }
    if (winners.isEmpty()) return null
    val byStore = winners.groupBy { it.store }
    val (store, list) = byStore.maxBy { it.value.size }
    val total = list.sumOf { it.price }
    return "$store ist für ${list.size} von ${open.size} Artikeln am günstigsten (zusammen ${formatEuro(total)})."
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PriceDialog(
    item: ShoppingItem,
    known: List<PriceEntry>,
    onAdd: (String, Double) -> Unit,
    onDelete: (PriceEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    var store by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    val price = parseEuro(priceText)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Preise: ${item.name}") },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (known.isEmpty()) {
                    Text("Noch keine Preise gemerkt.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    known.forEachIndexed { i, p ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text((if (i == 0) "🏆 " else "") + p.store, modifier = Modifier.weight(1f))
                            Text(formatEuro(p.price))
                            IconButton(onClick = { onDelete(p) }) { Icon(Icons.Filled.Close, "Preis löschen") }
                        }
                    }
                }
                HorizontalDivider()
                Text("Neuen Preis eintragen", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(store, { store = it }, label = { Text("Geschäft") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CommonStores.forEach { s -> AssistChip(onClick = { store = s }, label = { Text(s) }) }
                }
                OutlinedTextField(
                    priceText, { priceText = it }, label = { Text("Preis in €") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = store.isNotBlank() && price != null, onClick = {
                onAdd(store.trim(), price!!)
                store = ""; priceText = ""
            }) { Text("Preis speichern") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Fertig") } },
    )
}
