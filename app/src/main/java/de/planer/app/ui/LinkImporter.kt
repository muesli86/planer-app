package de.planer.app.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Versucht, die Beschreibung eines öffentlichen Beitrags (z. B. Instagram) über
 * die Vorschau-Daten der Seite zu laden – dieselben Daten, die WhatsApp & Co.
 * für Link-Vorschauen nutzen. Klappt nicht immer: Instagram kürzt oder
 * blockiert diese Daten teilweise. Dann bleibt nur Kopieren & Einfügen.
 */
object LinkImporter {

    private val userAgents = listOf(
        // Link-Vorschau-Crawler bekommen bei Instagram meist die Beschreibung mitgeliefert.
        "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)",
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36",
    )

    /** Liefert den Beschreibungstext oder null, wenn nichts Brauchbares gefunden wurde. */
    suspend fun fetchCaption(url: String): String? = withContext(Dispatchers.IO) {
        for (agent in userAgents) {
            val html = runCatching { download(url, agent) }.getOrNull() ?: continue
            val caption = captionFromHtml(html)
            if (!caption.isNullOrBlank()) return@withContext caption
        }
        null
    }

    private fun download(url: String, agent: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.instanceFollowRedirects = true
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000
        conn.setRequestProperty("User-Agent", agent)
        conn.setRequestProperty("Accept-Language", "de-DE,de;q=0.9,en;q=0.8")
        try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun metaContent(html: String, name: String): String? {
        val a = Regex("""<meta[^>]+(?:property|name)\s*=\s*"$name"[^>]*content\s*=\s*"([^"]*)"""", RegexOption.IGNORE_CASE)
        val b = Regex("""<meta[^>]+content\s*=\s*"([^"]*)"[^>]*(?:property|name)\s*=\s*"$name"""", RegexOption.IGNORE_CASE)
        return (a.find(html) ?: b.find(html))?.groupValues?.get(1)?.let(::unescape)
    }

    /** Pure Funktion, damit sie ohne Handy getestet werden kann. */
    fun captionFromHtml(html: String): String? {
        val raw = metaContent(html, "og:description")
            ?: metaContent(html, "description")
            ?: metaContent(html, "og:title")
            ?: return null
        // Instagram-Format: '123 likes, 4 comments - nutzer am 1. Dezember 2026: "Beschreibung …"'
        val quoted = Regex("""^[^"“]*?:\s*["“](.*)["”]\s*\.?\s*$""", RegexOption.DOT_MATCHES_ALL).find(raw)
        return (quoted?.groupValues?.get(1) ?: raw).trim().takeIf { it.length >= 10 }
    }

    fun unescape(s: String): String =
        Regex("""&(#x[0-9a-fA-F]+|#\d+|amp|quot|apos|lt|gt|nbsp|#39);""").replace(s) { m ->
            when (val e = m.groupValues[1]) {
                "amp" -> "&"
                "quot" -> "\""
                "apos", "#39" -> "'"
                "lt" -> "<"
                "gt" -> ">"
                "nbsp" -> " "
                else -> {
                    val cp = if (e.startsWith("#x")) e.substring(2).toInt(16) else e.substring(1).toInt()
                    String(Character.toChars(cp))
                }
            }
        }
}
