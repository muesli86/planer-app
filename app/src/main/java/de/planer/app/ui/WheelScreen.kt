package de.planer.app.ui

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import de.planer.app.PlanerApp
import de.planer.app.data.DietFilter
import de.planer.app.data.Recipe
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.random.Random

private val SliceColors = listOf(
    Color(0xFF2E7D6B), Color(0xFFF4B942), Color(0xFFC2185B), Color(0xFF1976D2),
    Color(0xFF7B1FA2), Color(0xFFEF6C00), Color(0xFF388E3C), Color(0xFF5D4037),
)
private const val MaxSlices = 12

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WheelScreen(nav: NavController) {
    val app = PlanerApp.get(LocalContext.current)
    val scope = rememberCoroutineScope()
    val recipes by remember { app.db.recipes().all() }.collectAsState(initial = emptyList())
    var filterName by rememberSaveable { mutableStateOf(DietFilter.ALL.name) }
    val filter = DietFilter.valueOf(filterName)
    // Nur Lieblingsgerichte (Stern im Rezeptbuch) kommen aufs Rad.
    val favorites = recipes.filter { it.favorite }
    val pool = favorites.filter { filter.matches(it) }

    // Bei vielen Rezepten kommt eine zufällige Auswahl aufs Rad, damit es lesbar bleibt.
    var shuffleSeed by remember { mutableStateOf(0) }
    val slices: List<Recipe> = remember(pool, shuffleSeed) {
        if (pool.size <= MaxSlices) pool else pool.shuffled(Random(shuffleSeed)).take(MaxSlices)
    }

    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Recipe?>(null) }

    fun spin() {
        if (slices.isEmpty() || spinning) return
        result = null
        spinning = true
        scope.launch {
            val target = rotation.value + 360f * 5 + Random.nextFloat() * 360f
            rotation.animateTo(target, tween(durationMillis = 4000, easing = CubicBezierEasing(0.1f, 0.6f, 0.2f, 1f)))
            val sweep = 360f / slices.size
            // Der Zeiger steht oben. Welches Stück liegt nach der Drehung darunter?
            val pointer = ((360f - (rotation.value % 360f)) % 360f)
            val index = floor(pointer / sweep).toInt().coerceIn(0, slices.lastIndex)
            result = slices[index]
            spinning = false
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { TopAppBar(title = { Text("Wheel of Meal") }) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DietFilterRow(filter, {
                if (!spinning) { filterName = it.name; result = null }
            }, Modifier.fillMaxWidth())

            if (pool.isEmpty()) {
                Text(
                    when {
                        recipes.isEmpty() -> "Lege zuerst ein paar Rezepte im Rezeptbuch an."
                        favorites.isEmpty() -> "Aufs Rad kommen nur deine Lieblingsgerichte. Markiere im Rezeptbuch Rezepte mit dem ⭐, dann geht's los."
                        else -> "Unter deinen Lieblingsgerichten gibt es noch nichts für „${filter.label}“."
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp),
                )
                Button(onClick = { nav.navigate("recipes") }) { Text("Zum Rezeptbuch") }
                return@Column
            }

            Wheel(slices, rotation.value, Modifier.fillMaxWidth().aspectRatio(1f))

            Button(onClick = { spin() }, enabled = !spinning) {
                Text(if (spinning) "Dreht …" else "Drehen!", style = MaterialTheme.typography.titleMedium)
            }
            if (pool.size > MaxSlices) {
                TextButton(onClick = { if (!spinning) { shuffleSeed++; result = null } }, enabled = !spinning) {
                    Text("Andere ${MaxSlices} von ${pool.size} Favoriten aufs Rad")
                }
            }

            result?.let { r ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Heute gibt's:", style = MaterialTheme.typography.labelLarge)
                        Text("${categoryEmoji(r.categoryEnum)} ${r.title}", style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center)
                        TextButton(onClick = { nav.navigate("recipe/${r.id}") }) { Text("Rezept öffnen") }
                    }
                }
            }
        }
    }
}

@Composable
private fun Wheel(slices: List<Recipe>, rotation: Float, modifier: Modifier) {
    val outline = MaterialTheme.colorScheme.onSurface
    val pointerColor = MaterialTheme.colorScheme.error
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val sweep = 360f / slices.size
            val topLeft = Offset(center.x - radius, center.y - radius)
            val paint = Paint().apply {
                isAntiAlias = true
                color = Color.White.toArgb()
                textSize = (radius / 9f).coerceAtMost(48f)
                textAlign = Paint.Align.RIGHT
                isFakeBoldText = true
            }

            rotate(rotation, center) {
                slices.forEachIndexed { i, recipe ->
                    val start = -90f + i * sweep
                    // Bei ungerader Anzahl nie zwei gleiche Farben nebeneinander (erstes/letztes Stück).
                    val colorIndex = if (i == slices.lastIndex && slices.size % SliceColors.size == 1 && i > 0) 2 else i
                    drawArc(SliceColors[colorIndex % SliceColors.size], start, sweep, true, topLeft, Size(radius * 2, radius * 2))
                    val label = if (recipe.title.length > 16) recipe.title.take(15) + "…" else recipe.title
                    rotate(start + sweep / 2f, center) {
                        drawContext.canvas.nativeCanvas.drawText(
                            label, center.x + radius - 16f, center.y + paint.textSize / 3f, paint,
                        )
                    }
                }
            }
            drawCircle(outline, radius, center, style = Stroke(width = 4f))
            drawCircle(Color.White, radius * 0.08f, center)
            drawCircle(outline, radius * 0.08f, center, style = Stroke(width = 3f))

            // Zeiger oben
            val p = Path().apply {
                moveTo(center.x - radius * 0.07f, center.y - radius - 6f)
                lineTo(center.x + radius * 0.07f, center.y - radius - 6f)
                lineTo(center.x, center.y - radius + radius * 0.12f)
                close()
            }
            drawPath(p, pointerColor)
        }
    }
}
