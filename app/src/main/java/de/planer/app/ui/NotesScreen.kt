package de.planer.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.planer.app.PlanerApp
import de.planer.app.data.Note
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val NoteTimeFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm", German)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(nav: NavController) {
    val app = PlanerApp.get(LocalContext.current)
    val notes by remember { app.db.notes().all() }.collectAsState(initial = emptyList())
    var query by rememberSaveable { mutableStateOf("") }
    val shown = notes.filter {
        query.isBlank() || it.title.contains(query, true) || it.content.contains(query, true)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { TopAppBar(title = { Text("Notizen") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("note/0") }) { Icon(Icons.Filled.Add, "Neue Notiz") }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (notes.isNotEmpty()) {
                OutlinedTextField(
                    query, { query = it },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text("Notizen durchsuchen") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            if (notes.isEmpty()) {
                EmptyHint("Noch keine Notizen", "Tippe auf +, um deine erste Notiz zu schreiben.")
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 0.dp, 16.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(shown, key = { it.id }) { note ->
                        Card(Modifier.fillMaxWidth().clickable { nav.navigate("note/${note.id}") }) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (note.title.isNotBlank()) Text(note.title, style = MaterialTheme.typography.titleMedium)
                                if (note.content.isNotBlank()) {
                                    Text(note.content, maxLines = 3, overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    Instant.ofEpochMilli(note.updatedAt).atZone(ZoneId.systemDefault()).format(NoteTimeFmt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(nav: NavController, noteId: Long) {
    val app = PlanerApp.get(LocalContext.current)
    var id by rememberSaveable { mutableLongStateOf(noteId) }
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var original by remember { mutableStateOf<Note?>(null) }
    var loaded by rememberSaveable { mutableStateOf(noteId == 0L) }

    LaunchedEffect(noteId) {
        if (noteId != 0L && !loaded) {
            app.db.notes().get(noteId)?.let { title = it.title; content = it.content; original = it }
            loaded = true
        }
    }

    fun saveAndClose() {
        val changed = title != (original?.title ?: "") || content != (original?.content ?: "")
        if (loaded && changed && (title.isNotBlank() || content.isNotBlank())) {
            val note = Note(id = id, title = title.trim(), content = content.trimEnd(), updatedAt = System.currentTimeMillis())
            app.scope.launch { app.db.notes().upsert(note) }
        }
        nav.popBackStack()
    }

    BackHandler { saveAndClose() }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(if (noteId == 0L) "Neue Notiz" else "Notiz") },
                navigationIcon = { IconButton(onClick = { saveAndClose() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Speichern und zurück") } },
                actions = {
                    if (id != 0L) {
                        IconButton(onClick = {
                            app.scope.launch { app.db.notes().delete(id) }
                            nav.popBackStack()
                        }) { Icon(Icons.Filled.Delete, "Löschen") }
                    }
                },
            )
        },
    ) { padding ->
        val transparent = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
        )
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            TextField(title, { title = it }, placeholder = { Text("Titel") }, singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge, colors = transparent, modifier = Modifier.fillMaxWidth())
            TextField(content, { content = it }, placeholder = { Text("Notiz schreiben …") },
                colors = transparent, modifier = Modifier.fillMaxWidth().weight(1f))
        }
    }
}
