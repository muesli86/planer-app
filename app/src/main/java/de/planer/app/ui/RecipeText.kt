package de.planer.app.ui

/**
 * Zerlegt einen kopierten Rezepttext (z. B. eine Instagram-Beschreibung)
 * grob in Titel, Zutaten, Zubereitung und Link.
 */
object RecipeText {
    data class Parsed(val title: String, val ingredients: String, val instructions: String, val url: String)

    private val urlRegex = Regex("""https?://\S+""")
    private val ingredientsHeader = Regex("""^\W*(zutaten|ingredients|du brauchst|einkaufsliste)\b.*""", RegexOption.IGNORE_CASE)
    private val stepsHeader = Regex("""^\W*(zubereitung|anleitung|so geht'?s|instructions|method|schritte)\b.*""", RegexOption.IGNORE_CASE)
    private val bullet = Regex("""^\s*([-•*▪️✅🔸🔹]|\d+\s*(g|kg|ml|l|el|tl|stk|prise|pck|dose|bund)\b|\d+[,.]?\d*\s)""", RegexOption.IGNORE_CASE)

    fun parse(raw: String): Parsed {
        val url = urlRegex.find(raw)?.value?.trimEnd('.', ',', ')') ?: ""
        val text = raw.replace(urlRegex, "").trim()
        val lines = text.lines().map { it.trim() }

        val ingredients = mutableListOf<String>()
        val steps = mutableListOf<String>()
        var title = ""
        var section = 0 // 0 = unbekannt, 1 = Zutaten, 2 = Zubereitung
        for (line in lines) {
            if (line.isBlank()) continue
            when {
                ingredientsHeader.matches(line) -> { section = 1; continue }
                stepsHeader.matches(line) -> { section = 2; continue }
                line.startsWith("#") -> continue // Hashtags weglassen
            }
            if (title.isEmpty() && section == 0 && line.count { it.isLetter() } >= 3) {
                title = line.take(80)
                continue
            }
            when (section) {
                1 -> ingredients += line
                2 -> steps += line
                else -> if (bullet.containsMatchIn(line) && line.length < 60) ingredients += line else steps += line
            }
        }
        return Parsed(title, ingredients.joinToString("\n"), steps.joinToString("\n"), url)
    }
}
