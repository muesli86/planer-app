package de.planer.app

import de.planer.app.ui.RecipeText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeTextTest {
    @Test fun instagramCaption() {
        val p = RecipeText.parse(
            """
            Cremige Tomatenpasta 🍝
            Zutaten:
            - 250 g Spaghetti
            - 1 Dose Tomaten
            - 2 Knoblauchzehen
            Zubereitung:
            Nudeln kochen. Soße einkochen lassen.
            #pasta #vegan
            https://www.instagram.com/reel/abc123/?igsh=xyz
            """.trimIndent(),
        )
        assertEquals("Cremige Tomatenpasta 🍝", p.title)
        assertEquals(3, p.ingredients.lines().size)
        assertTrue(p.instructions.startsWith("Nudeln kochen"))
        assertEquals("https://www.instagram.com/reel/abc123/?igsh=xyz", p.url)
    }

    @Test fun onlyLink() {
        val p = RecipeText.parse("https://www.instagram.com/p/xyz/")
        assertEquals("", p.title)
        assertEquals("https://www.instagram.com/p/xyz/", p.url)
    }
}
