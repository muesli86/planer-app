package de.planer.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.planer.app.ui.BirthdaysScreen
import de.planer.app.ui.CalendarScreen
import de.planer.app.ui.NoteEditScreen
import de.planer.app.ui.NotesScreen
import de.planer.app.ui.PlanerTheme
import de.planer.app.ui.RecipeDetailScreen
import de.planer.app.ui.RecipeEditScreen
import de.planer.app.ui.RecipesScreen
import de.planer.app.ui.SettingsScreen
import de.planer.app.ui.ShoppingScreen
import de.planer.app.ui.WheelScreen

/** Text, der über "Teilen" (z. B. aus Instagram) an die App geschickt wurde. */
object SharedInbox {
    val text = mutableStateOf<String?>(null)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleShare(intent)
        setContent { PlanerTheme { PlanerRoot() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShare(intent)
    }

    private fun handleShare(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty()
            val text = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            SharedInbox.text.value = listOf(subject, text).filter { it.isNotBlank() }.joinToString("\n")
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("calendar", "Kalender", Icons.Filled.CalendarMonth),
    Tab("notes", "Notizen", Icons.AutoMirrored.Filled.Notes),
    Tab("shopping", "Einkauf", Icons.Filled.ShoppingCart),
    Tab("recipes", "Rezepte", Icons.AutoMirrored.Filled.MenuBook),
    Tab("wheel", "Glücksrad", Icons.Filled.Casino),
)

@Composable
private fun PlanerRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val shared by SharedInbox.text

    // Benachrichtigungen erlauben (ab Android 13 nötig) – für Geburtstags-Erinnerungen.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    LaunchedEffect(shared) {
        if (shared != null) nav.navigate("recipeEdit/0")
    }

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == currentRoute }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { nav.switchTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "calendar", modifier = Modifier.padding(padding)) {
            composable("calendar") { CalendarScreen(nav) }
            composable("birthdays") { BirthdaysScreen(nav) }
            composable("settings") { SettingsScreen(nav) }
            composable("notes") { NotesScreen(nav) }
            composable("note/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                NoteEditScreen(nav, it.arguments?.getLong("id") ?: 0L)
            }
            composable("shopping") { ShoppingScreen() }
            composable("recipes") { RecipesScreen(nav) }
            composable("recipe/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                RecipeDetailScreen(nav, it.arguments?.getLong("id") ?: 0L)
            }
            composable("recipeEdit/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                RecipeEditScreen(nav, it.arguments?.getLong("id") ?: 0L)
            }
            composable("wheel") { WheelScreen(nav) }
        }
    }
}

private fun NavHostController.switchTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
