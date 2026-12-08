package de.planer.app

import de.planer.app.ui.Ingredients
import org.junit.Assert.assertEquals
import org.junit.Test

class IngredientsTest {
    @Test fun scalesLeadingAmounts() {
        assertEquals("500 g Spaghetti", Ingredients.scale("250 g Spaghetti", 2.0))
        assertEquals("1 Dose Tomaten", Ingredients.scale("2 Dose Tomaten", 0.5))
        assertEquals("1 Paprika", Ingredients.scale("1/2 Paprika", 2.0))
        assertEquals("3 Eier", Ingredients.scale("1 1/2 Eier", 2.0))
        assertEquals("1,5 Zwiebeln", Ingredients.scale("1 Zwiebeln", 1.5))
        assertEquals("1/2 Bund Petersilie", Ingredients.scale("1 Bund Petersilie", 0.5))
        assertEquals("150 ml Hafermilch", Ingredients.scale("150 ml Hafermilch", 1.0))
        assertEquals("380 g Mehl", Ingredients.scale("250 g Mehl", 1.5))
    }

    @Test fun keepsLinesWithoutAmount() {
        assertEquals("Salz, Pfeffer", Ingredients.scale("Salz, Pfeffer", 3.0))
        assertEquals("Handvoll Beeren", Ingredients.scale("Handvoll Beeren", 2.0))
    }

    @Test fun cleansLines() {
        assertEquals(listOf("250 g Spaghetti", "Salz"), Ingredients.lines("- 250 g Spaghetti\n\n• Salz\n"))
    }
}
