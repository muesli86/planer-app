package de.planer.app

import de.planer.app.ui.LinkImporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinkImporterTest {
    @Test fun instagramOgDescription() {
        val html = """<html><head><meta property="og:description" content="1,234 likes, 56 comments - kochfan on December 1, 2026: &quot;Schnelle Pasta &#x1f35d;&#10;Zutaten:&#10;- 250 g Spaghetti&#10;Zubereitung:&#10;Kochen.&quot;. " /></head></html>"""
        assertEquals("Schnelle Pasta 🍝\nZutaten:\n- 250 g Spaghetti\nZubereitung:\nKochen.", LinkImporter.captionFromHtml(html))
    }

    @Test fun contentBeforeProperty() {
        val html = """<meta content="Ein leckeres Rezept für Linsensuppe" name="description">"""
        assertEquals("Ein leckeres Rezept für Linsensuppe", LinkImporter.captionFromHtml(html))
    }

    @Test fun nothing() {
        assertNull(LinkImporter.captionFromHtml("<html><title>Login • Instagram</title></html>"))
    }
}
