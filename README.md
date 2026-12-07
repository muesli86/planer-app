# Planer – Android-App

Persönliche Planer-App auf Deutsch (Kotlin + Jetpack Compose). Alle Daten bleiben lokal auf dem Handy.

## Funktionen
- **Kalender** mit Monatsansicht und automatischen Feiertagen je Bundesland (Einstellungen ⚙️)
- **Termin per Foto**: Kamera-Symbol → Foto aufnehmen oder Bild wählen. Die Texterkennung (Google ML Kit) läuft offline auf dem Handy und schlägt Titel, Datum und Uhrzeit vor.
- **Geburtstage** (Torten-Symbol) mit täglicher Erinnerung am Vortag und am Tag selbst
- **Notizbuch** mit Suche
- **Einkaufsliste** mit gemerkten Preisen je Geschäft und Hinweis, wo die offenen Artikel am günstigsten sind
- **Rezeptbuch** mit eigenen Rezepten, Filter (Normal / Vegetarisch / Vegan) und Übernahme aus Instagram über „Teilen → Planer“
- **Wheel of Meal**: Glücksrad, das ein Rezept vorschlägt, mit Vorauswahl vegan / vegetarisch / alles

## APK herunterladen
Jeder Push auf `main` baut automatisch eine APK. Sie liegt unter **Releases** in diesem Projekt.

## Selbst bauen
Android Studio öffnen → Projekt öffnen → *Run*. Oder: `./gradlew assembleDebug`

## Geplant (Version 2)
- KI-Preistipps über Google Gemini (kostenloser Zugang mit eigenem Schlüssel)
