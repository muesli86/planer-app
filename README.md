# Planer – Android-App

Persönliche Planer-App auf Deutsch (Kotlin + Jetpack Compose). Alle Daten bleiben lokal auf dem Handy.

## Funktionen
- **Kalender** zum Wischen nach links/rechts, mit automatischen Feiertagen je Bundesland (Einstellungen ⚙️) und einer Liste der nächsten Termine
- **Geburtstage** (Torten-Symbol) mit täglicher Erinnerung am Vortag und am Tag selbst
- **Notizbuch** mit Suche
- **Einkaufsliste** mit gemerkten Preisen je Geschäft und Hinweis, wo die offenen Artikel am günstigsten sind
- **Rezeptbuch** mit eigenen Rezepten, Lieblingsgerichten (⭐), Zutaten auf die Einkaufsliste (umgerechnet auf die Personenzahl), Filter (Normal / Vegetarisch / Vegan) und Übernahme aus Instagram über „Teilen → Planer“ (lädt die Beschreibung automatisch, wenn Instagram sie freigibt; sonst per Zwischenablage)
- **Wheel of Meal**: Glücksrad, das eins deiner Lieblingsgerichte vorschlägt, mit Vorauswahl vegan / vegetarisch / alles

## APK herunterladen
Jeder Push auf `main` baut automatisch eine APK. Sie liegt unter **Releases** in diesem Projekt.

## Selbst bauen
Android Studio öffnen → Projekt öffnen → *Run*. Oder: `./gradlew assembleDebug`

## Geplant (Version 2)
- KI-Preistipps über Google Gemini (kostenloser Zugang mit eigenem Schlüssel)
