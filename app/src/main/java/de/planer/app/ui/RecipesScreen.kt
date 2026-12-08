package de.planer.app.ui

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import android.widget.Toast
import de.planer.app.data.ShoppingItem
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.planer.app.PlanerApp
import de.planer.app.SharedInbox
import de.planer.app.data.DietFilter
import de.planer.app.data.Recipe
import de.planer.app.data.RecipeCategory
import kotlinx.coroutines.launch

fun categoryEmoji(c: RecipeCategory) = when (c) {
    RecipeCategory.VEGAN -> "🌱"
    RecipeCategory.VEGETARIAN -> "🧀"
    RecipeCategory.NORMAL -> "🍖"
}

val FavoriteYellow = Color(0xFFF2B705)

@Composable
fun FavoriteButton(favorite: Boolean, onToggle: () -> Unit) {
    IconButton(onClick = onToggle) {
        if (favorite) Icon(Icons.Filled.Star, "Kein Lieblingsgericht mehr", tint = FavoriteYellow)
        else Icon(Icons.Filled.StarBorder, "Als Lieblingsgericht markieren")
    }
}

@Composable
fun DietFilterRow(
    selected: DietFilter,
    onSelect: (DietFilter) -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
) {
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        leading()
        DietFilter.entries.forEach { f ->
            FilterChip(selected = selected == f, onClick = { onSelect(f) }, label = { Text(f.label) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(nav: NavController) {
    val app = PlanerApp.get(LocalContext.current)
    val recipes by remember { app.db.recipes().all() }.collectAsState(initial = emptyList())
    var filterName by rememberSaveable { mutableStateOf(DietFilter.ALL.name) }
    val filter = DietFilter.valueOf(filterName)
    var query by rememberSaveable { mutableStateOf("") }
    var onlyFavorites by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val shown = recipes.filter { filter.matches(it) && (!onlyFavorites || it.favorite) }
        .filter { query.isBlank() || it.title.contains(query, true) || it.ingredients.contains(query, true) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { TopAppBar(title = { Text("Rezeptbuch") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("recipeEdit/0") }) { Icon(Icons.Filled.Add, "Neues Rezept") }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (recipes.isEmpty()) {
                EmptyHint(
                    "Noch keine Rezepte",
                    "Tippe auf +, um ein Rezept einzutragen.\n\nAus Instagram: Beim Beitrag auf „Teilen“ tippen und „Planer“ wählen. Die App versucht dann, das Rezept automatisch zu laden.",
                )
                return@Column
            }
            OutlinedTextField(
                query, { query = it }, leadingIcon = { Icon(Icons.Filled.Search, null) },
                placeholder = { Text("Rezept oder Zutat suchen") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            DietFilterRow(filter, { filterName = it.name }, Modifier.padding(horizontal = 16.dp)) {
                FilterChip(
                    selected = onlyFavorites, onClick = { onlyFavorites = !onlyFavorites },
                    label = { Text("⭐ Favoriten") },
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(shown, key = { it.id }) { r ->
                    Card(Modifier.fillMaxWidth().clickable { nav.navigate("recipe/${r.id}") }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${categoryEmoji(r.categoryEnum)} ${r.title}", style = MaterialTheme.typography.titleMedium)
                            val preview = r.ingredients.lines().filter { it.isNotBlank() }.take(4).joinToString(", ")
                            if (preview.isNotBlank()) {
                                Text(preview, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        FavoriteButton(r.favorite) { scope.launch { app.db.recipes().setFavorite(r.id, !r.favorite) } }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(nav: NavController, id: Long) {
    val context = LocalContext.current
    val app = PlanerApp.get(context)
    val scope = rememberCoroutineScope()
    val recipe by remember(id) { app.db.recipes().observe(id) }.collectAsState(initial = null)
    var showShopping by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(recipe?.title ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") } },
                actions = {
                    recipe?.let { r -> FavoriteButton(r.favorite) { scope.launch { app.db.recipes().setFavorite(r.id, !r.favorite) } } }
                    IconButton(onClick = { nav.navigate("recipeEdit/$id") }) { Icon(Icons.Filled.Edit, "Bearbeiten") }
                    IconButton(onClick = {
                        scope.launch { app.db.recipes().delete(id) }
                        nav.popBackStack()
                    }) { Icon(Icons.Filled.Delete, "Löschen") }
                },
            )
        },
    ) { padding ->
        val r = recipe ?: return@Scaffold
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("${categoryEmoji(r.categoryEnum)} ${r.categoryEnum.label}", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            if (r.ingredients.isNotBlank()) {
                Text("Zutaten (für ${r.servings} ${if (r.servings == 1) "Person" else "Personen"})", style = MaterialTheme.typography.titleMedium)
                r.ingredients.lines().filter { it.isNotBlank() }.forEach { line ->
                    Text("• " + line.trimStart('-', '•', '*', ' '), style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (r.ingredients.isNotBlank()) {
                Button(onClick = { showShopping = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.AddShoppingCart, null)
                    Text("  Zutaten auf die Einkaufsliste")
                }
            }
            if (r.instructions.isNotBlank()) {
                Text("Zubereitung", style = MaterialTheme.typography.titleMedium)
                Text(r.instructions, style = MaterialTheme.typography.bodyLarge)
            }
            if (r.sourceUrl.isNotBlank()) {
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(r.sourceUrl))) }
                }) {
                    Icon(Icons.Filled.OpenInBrowser, null)
                    Text("  Original öffnen")
                }
            }
        }
    }

    val r = recipe
    if (showShopping && r != null) {
        AddToShoppingDialog(
            recipe = r,
            onDismiss = { showShopping = false },
            onAdd = { lines ->
                showShopping = false
                app.scope.launch { app.db.shopping().insertAll(lines.map { ShoppingItem(name = it) }) }
                Toast.makeText(context, "${lines.size} Zutaten zur Einkaufsliste hinzugefügt", Toast.LENGTH_SHORT).show()
            },
        )
    }
}

@Composable
private fun AddToShoppingDialog(recipe: Recipe, onDismiss: () -> Unit, onAdd: (List<String>) -> Unit) {
    val base = recipe.servings.coerceAtLeast(1)
    var persons by remember { mutableStateOf(base) }
    val lines = remember(recipe.ingredients) { Ingredients.lines(recipe.ingredients) }
    var unchecked by remember { mutableStateOf(setOf<Int>()) }
    val scaled = lines.map { Ingredients.scale(it, persons.toDouble() / base) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Auf die Einkaufsliste") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Für", modifier = Modifier.weight(1f))
                    IconButton(onClick = { if (persons > 1) persons-- }) { Icon(Icons.Filled.Remove, "Weniger Personen") }
                    Text("$persons ${if (persons == 1) "Person" else "Personen"}", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { if (persons < 20) persons++ }) { Icon(Icons.Filled.Add, "Mehr Personen") }
                }
                Text("Was du schon zu Hause hast, kannst du abwählen:", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    scaled.forEachIndexed { i, line ->
                        Row(
                            Modifier.fillMaxWidth().clickable { unchecked = if (i in unchecked) unchecked - i else unchecked + i },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(i !in unchecked, onCheckedChange = { unchecked = if (it) unchecked - i else unchecked + i })
                            Text(line)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = unchecked.size < scaled.size,
                onClick = { onAdd(scaled.filterIndexed { i, _ -> i !in unchecked }) },
            ) { Text("Hinzufügen") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeEditScreen(nav: NavController, id: Long) {
    val context = LocalContext.current
    val app = PlanerApp.get(context)
    var title by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf(RecipeCategory.NORMAL.name) }
    var ingredients by rememberSaveable { mutableStateOf("") }
    var instructions by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var fromShare by rememberSaveable { mutableStateOf(false) }
    var createdAt by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var servingsText by rememberSaveable { mutableStateOf("4") }
    var favorite by rememberSaveable { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var linkMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun fill(text: String) {
        val p = RecipeText.parse(text)
        if (title.isBlank()) title = p.title
        if (p.ingredients.isNotBlank()) ingredients = listOf(ingredients, p.ingredients).filter { it.isNotBlank() }.joinToString("\n")
        if (p.instructions.isNotBlank()) instructions = listOf(instructions, p.instructions).filter { it.isNotBlank() }.joinToString("\n")
        if (url.isBlank()) url = p.url
    }

    suspend fun loadFromLink() {
        val link = url.trim()
        if (!link.startsWith("http")) return
        loading = true
        linkMessage = null
        val caption = LinkImporter.fetchCaption(link)
        loading = false
        if (caption != null) {
            fill(caption)
            linkMessage = "Beschreibung vom Link übernommen. Bitte kurz prüfen."
        } else {
            linkMessage = "Vom Link ließ sich nichts laden (Instagram gibt die Beschreibung nicht immer frei). " +
                "Tipp: In Instagram die Beschreibung kopieren und oben auf „Aus Zwischenablage einfügen“ tippen."
        }
    }

    LaunchedEffect(id) {
        if (loaded) return@LaunchedEffect
        if (id != 0L) {
            app.db.recipes().get(id)?.let {
                title = it.title; categoryName = it.category; ingredients = it.ingredients
                instructions = it.instructions; url = it.sourceUrl; createdAt = it.createdAt
                servingsText = it.servings.toString(); favorite = it.favorite
            }
        } else {
            val shared = SharedInbox.text.value
            SharedInbox.text.value = null
            if (shared != null) {
                fill(shared)
                fromShare = true
            }
            loaded = true
            // Nur ein Link geteilt (typisch für Instagram)? Dann Beschreibung automatisch laden.
            if (shared != null && ingredients.isBlank() && instructions.isBlank() && url.isNotBlank()) loadFromLink()
        }
        loaded = true
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(if (id == 0L) "Neues Rezept" else "Rezept bearbeiten") },
                navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Abbrechen") } },
                actions = {
                    TextButton(enabled = title.isNotBlank(), onClick = {
                        val recipe = Recipe(id = id, title = title.trim(), category = categoryName,
                            ingredients = ingredients.trim(), instructions = instructions.trim(),
                            sourceUrl = url.trim(), createdAt = createdAt, favorite = favorite,
                            servings = servingsText.toIntOrNull()?.coerceIn(1, 50) ?: 4)
                        app.scope.launch { app.db.recipes().upsert(recipe) }
                        nav.popBackStack()
                    }) { Text("Speichern") }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (loading) {
                Text("Rezept wird vom Link geladen …", style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            linkMessage?.let { msg ->
                Card { Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp)) }
            }
            OutlinedButton(onClick = {
                val clip = (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip
                val text = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
                if (!text.isNullOrBlank()) fill(text)
            }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.ContentPaste, null)
                Text("  Aus Zwischenablage einfügen")
            }
            OutlinedTextField(title, { title = it }, label = { Text("Name des Rezepts") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RecipeCategory.entries.forEach { c ->
                    FilterChip(selected = categoryName == c.name, onClick = { categoryName = c.name },
                        label = { Text("${categoryEmoji(c)} ${c.label}") })
                }
            }
            OutlinedTextField(
                servingsText, { servingsText = it.filter(Char::isDigit).take(2) },
                label = { Text("Für wie viele Personen?") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(ingredients, { ingredients = it }, label = { Text("Zutaten (eine pro Zeile)") },
                minLines = 4, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(instructions, { instructions = it }, label = { Text("Zubereitung") },
                minLines = 5, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { url = it }, label = { Text("Link (z. B. Instagram)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = { scope.launch { loadFromLink() } },
                enabled = !loading && url.trim().startsWith("http"),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Download, null)
                Text("  Rezept vom Link laden")
            }
        }
    }
}
