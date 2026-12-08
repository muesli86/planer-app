package de.planer.app.data

import android.content.Context
import de.planer.app.data.RecipeCategory.NORMAL
import de.planer.app.data.RecipeCategory.VEGAN
import de.planer.app.data.RecipeCategory.VEGETARIAN

/** Startrezepte, die beim ersten Öffnen einmalig ins Rezeptbuch kommen. */
object StarterRecipes {
    private const val PREFS = "settings"
    private const val KEY = "starter_recipes_v1"

    suspend fun insertOnce(context: Context, db: AppDatabase) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY, false)) return
        all.forEach { db.recipes().upsert(it) }
        prefs.edit().putBoolean(KEY, true).apply()
    }

    private fun r(title: String, c: RecipeCategory, ingredients: String, steps: String, servings: Int = 4) =
        Recipe(title = title, category = c.name, ingredients = ingredients.trimIndent(),
            instructions = steps.trimIndent(), servings = servings)

    val all: List<Recipe> = listOf(
        // ---------- Vegan ----------
        r("Rotes Linsen-Dal", VEGAN, """
            200 g rote Linsen
            1 Zwiebel
            2 Knoblauchzehen
            1 Stück Ingwer (2 cm)
            1 Dose Kokosmilch (400 ml)
            1 Dose gehackte Tomaten
            2 TL Currypulver
            1 TL Kurkuma
            Salz, Zitronensaft, Koriander
        """, """
            Zwiebel, Knoblauch und Ingwer fein hacken und in etwas Öl anschwitzen.
            Gewürze kurz mitrösten. Linsen, Tomaten, Kokosmilch und 300 ml Wasser dazugeben.
            Etwa 20 Minuten köcheln lassen, bis die Linsen weich sind.
            Mit Salz und Zitronensaft abschmecken. Mit Reis oder Fladenbrot servieren.
        """),
        r("Chili sin Carne", VEGAN, """
            1 Dose Kidneybohnen
            1 Dose Mais
            2 Dosen gehackte Tomaten
            100 g Sojagranulat oder 1 Dose schwarze Bohnen
            1 Zwiebel, 2 Knoblauchzehen
            1 Paprika
            2 TL Paprikapulver, 1 TL Kreuzkümmel, Chili
            Salz, Pfeffer
        """, """
            Sojagranulat in heißer Gemüsebrühe 10 Minuten einweichen.
            Zwiebel, Knoblauch und Paprika würfeln und anbraten, Granulat mitbraten.
            Gewürze, Tomaten, Bohnen und Mais dazugeben.
            30 Minuten köcheln lassen und abschmecken. Dazu Reis oder Brot.
        """),
        r("Kichererbsen-Curry mit Spinat", VEGAN, """
            2 Dosen Kichererbsen
            200 g Blattspinat
            1 Dose Kokosmilch
            1 Zwiebel, 2 Knoblauchzehen
            2 EL Currypaste
            1 EL Sojasoße
            Limette, Reis
        """, """
            Zwiebel und Knoblauch anbraten, Currypaste kurz mitrösten.
            Kokosmilch und abgetropfte Kichererbsen dazugeben, 10 Minuten köcheln.
            Spinat unterheben, bis er zusammenfällt.
            Mit Sojasoße und Limettensaft abschmecken, mit Reis servieren.
        """),
        r("Spaghetti Aglio e Olio", VEGAN, """
            400 g Spaghetti
            6 Knoblauchzehen
            6 EL Olivenöl
            1 getrocknete Chilischote
            1 Bund Petersilie
            Salz
        """, """
            Spaghetti in Salzwasser bissfest kochen.
            Knoblauch in Scheiben schneiden und mit Chili im Öl bei mittlerer Hitze goldgelb braten.
            Nudeln mit etwas Nudelwasser in die Pfanne geben und schwenken.
            Mit gehackter Petersilie bestreuen.
        """),
        r("Gemüse-Pfanne mit Tofu", VEGAN, """
            200 g Naturtofu
            1 Brokkoli
            2 Karotten
            1 Paprika
            1 Zucchini
            4 EL Sojasoße
            1 EL Sesamöl, 1 TL Speisestärke
            Reis oder Mie-Nudeln
        """, """
            Tofu würfeln, trocken tupfen und in Öl knusprig braten, herausnehmen.
            Gemüse klein schneiden und im Wok scharf anbraten.
            Sojasoße mit Stärke und 50 ml Wasser verrühren, dazugeben.
            Tofu wieder untermischen, mit Sesamöl verfeinern.
        """),
        r("Falafel-Bowl mit Hummus", VEGAN, """
            1 Packung Falafel (oder selbstgemacht)
            150 g Couscous
            1 Gurke, 200 g Cherrytomaten
            1 Becher Hummus
            Salat, Rotkohl
            Zitrone, Petersilie
        """, """
            Couscous mit heißem Wasser übergießen und 5 Minuten quellen lassen.
            Falafel im Ofen oder in der Pfanne erwärmen.
            Gemüse schneiden.
            Alles in Schalen anrichten, Hummus dazu, mit Zitrone und Petersilie toppen.
        """),
        r("Kartoffel-Gemüse-Suppe", VEGAN, """
            600 g Kartoffeln
            2 Karotten
            1 Stange Lauch
            1 Zwiebel
            1 l Gemüsebrühe
            Majoran, Salz, Pfeffer, Muskat
        """, """
            Gemüse schälen und würfeln, Lauch in Ringe schneiden.
            Zwiebel anschwitzen, restliches Gemüse kurz mitbraten.
            Mit Brühe ablöschen und 20 Minuten kochen.
            Ein Drittel pürieren, würzen und servieren.
        """),
        r("Pilz-Risotto (vegan)", VEGAN, """
            300 g Risottoreis
            400 g Champignons
            1 Zwiebel, 1 Knoblauchzehe
            100 ml Weißwein (optional)
            1 l Gemüsebrühe
            2 EL Hefeflocken
            Thymian, Petersilie
        """, """
            Pilze in Scheiben schneiden und kräftig anbraten, beiseitestellen.
            Zwiebel und Knoblauch anschwitzen, Reis glasig dünsten, mit Wein ablöschen.
            Nach und nach heiße Brühe zugeben und rühren, etwa 20 Minuten.
            Pilze, Hefeflocken und Kräuter unterrühren.
        """),
        r("Süßkartoffel-Erdnuss-Eintopf", VEGAN, """
            2 Süßkartoffeln
            1 Dose gehackte Tomaten
            3 EL Erdnussbutter
            1 Dose Kichererbsen
            1 Zwiebel, 1 Stück Ingwer
            500 ml Gemüsebrühe
            1 TL Kreuzkümmel, Chili
            Erdnüsse, Koriander
        """, """
            Zwiebel und Ingwer anbraten, Süßkartoffeln würfeln und dazugeben.
            Tomaten, Brühe, Kichererbsen und Gewürze zugeben.
            20 Minuten köcheln, dann Erdnussbutter einrühren.
            Mit gehackten Erdnüssen und Koriander servieren.
        """),
        r("Overnight Oats mit Beeren", VEGAN, """
            60 g Haferflocken
            150 ml Hafermilch
            1 EL Chiasamen
            1 TL Ahornsirup
            Handvoll Beeren
            Nüsse nach Wahl
        """, """
            Haferflocken, Hafermilch, Chiasamen und Sirup in einem Glas verrühren.
            Über Nacht im Kühlschrank ziehen lassen.
            Morgens mit Beeren und Nüssen toppen.
        """, servings = 1),

        // ---------- Vegetarisch ----------
        r("Käsespätzle", VEGETARIAN, """
            500 g Spätzle
            200 g Bergkäse oder Emmentaler, gerieben
            3 Zwiebeln
            2 EL Butter
            Schnittlauch, Salz, Pfeffer
        """, """
            Zwiebeln in Ringe schneiden und in Butter goldbraun rösten.
            Spätzle kochen bzw. erwärmen.
            Abwechselnd Spätzle und Käse in eine Auflaufform schichten.
            Bei 180 °C etwa 10 Minuten überbacken, mit Röstzwiebeln und Schnittlauch servieren.
        """),
        r("Spinat-Lasagne", VEGETARIAN, """
            12 Lasagneplatten
            450 g TK-Blattspinat
            250 g Ricotta
            1 Zwiebel, 2 Knoblauchzehen
            500 ml Tomatensoße
            200 g Mozzarella, 50 g Parmesan
            Muskat, Salz, Pfeffer
        """, """
            Spinat auftauen und ausdrücken, mit angebratener Zwiebel, Knoblauch und Ricotta mischen, würzen.
            In eine Form abwechselnd Soße, Platten und Spinatmasse schichten.
            Mit Soße, Mozzarella und Parmesan abschließen.
            Bei 180 °C etwa 40 Minuten backen.
        """),
        r("Shakshuka", VEGETARIAN, """
            4 Eier
            2 Dosen gehackte Tomaten
            1 rote Paprika
            1 Zwiebel, 2 Knoblauchzehen
            1 TL Kreuzkümmel, 1 TL Paprikapulver
            Feta, Petersilie, Brot
        """, """
            Zwiebel, Knoblauch und Paprika in einer Pfanne anbraten, Gewürze dazu.
            Tomaten zugeben und 10 Minuten einkochen.
            Mulden formen, Eier hineinschlagen und zugedeckt stocken lassen.
            Mit Feta und Petersilie bestreuen, mit Brot servieren.
        """),
        r("Gemüse-Quiche", VEGETARIAN, """
            1 Rolle Mürbeteig
            1 Zucchini, 1 Paprika
            1 Stange Lauch
            3 Eier
            200 g Schmand
            150 g geriebener Käse
            Salz, Pfeffer, Muskat
        """, """
            Teig in eine Quicheform legen.
            Gemüse klein schneiden, kurz andünsten und auf dem Teig verteilen.
            Eier, Schmand und Käse verquirlen, würzen und darübergießen.
            Bei 180 °C etwa 35 Minuten backen.
        """),
        r("Tomaten-Mozzarella-Pasta", VEGETARIAN, """
            400 g Penne
            500 g Cherrytomaten
            2 Kugeln Mozzarella
            2 Knoblauchzehen
            Olivenöl, Basilikum
            Salz, Pfeffer
        """, """
            Nudeln kochen.
            Tomaten halbieren und mit Knoblauch in Olivenöl kurz anbraten.
            Nudeln untermischen, Mozzarella zupfen und darübergeben.
            Mit Basilikum, Salz und Pfeffer abschmecken.
        """),
        r("Kartoffelgratin", VEGETARIAN, """
            1 kg festkochende Kartoffeln
            200 ml Sahne
            200 ml Milch
            1 Knoblauchzehe
            100 g Gruyère oder Gouda
            Muskat, Salz, Pfeffer
        """, """
            Kartoffeln schälen und in dünne Scheiben hobeln.
            Form mit Knoblauch einreiben, Kartoffeln dachziegelartig einschichten.
            Sahne und Milch würzen und darübergießen, mit Käse bestreuen.
            Bei 180 °C etwa 50 Minuten backen.
        """),
        r("Gemüse-Omelett", VEGETARIAN, """
            3 Eier
            1 Handvoll Spinat
            1/2 Paprika
            4 Champignons
            30 g Feta
            Salz, Pfeffer, Butter
        """, """
            Gemüse klein schneiden und in Butter anbraten.
            Eier verquirlen, würzen und darübergießen.
            Bei mittlerer Hitze stocken lassen, Feta darüberbröseln.
            Zusammenklappen und servieren.
        """, servings = 1),
        r("Halloumi-Burger", VEGETARIAN, """
            4 Burger-Brötchen
            250 g Halloumi
            1 Tomate, 1 rote Zwiebel
            Salat
            4 EL Joghurt-Knoblauch-Soße
            Süßkartoffel-Pommes (optional)
        """, """
            Halloumi in dicke Scheiben schneiden und in der Pfanne goldbraun braten.
            Brötchen kurz anrösten.
            Mit Soße, Salat, Tomate, Zwiebel und Halloumi belegen.
        """),
        r("Kürbissuppe", VEGETARIAN, """
            1 Hokkaido-Kürbis
            2 Kartoffeln
            1 Zwiebel, 1 Stück Ingwer
            800 ml Gemüsebrühe
            100 ml Sahne
            Kürbiskerne, Kürbiskernöl
        """, """
            Kürbis entkernen und mit Schale würfeln, Kartoffeln schälen und würfeln.
            Zwiebel und Ingwer anschwitzen, Gemüse dazugeben, mit Brühe ablöschen.
            20 Minuten kochen, pürieren und Sahne einrühren.
            Mit Kürbiskernen und Kürbiskernöl servieren.
        """),
        r("Pfannkuchen", VEGETARIAN, """
            250 g Mehl
            500 ml Milch
            3 Eier
            1 Prise Salz
            1 EL Zucker
            Butter zum Braten
            Apfelmus oder Nutella
        """, """
            Mehl, Milch, Eier, Salz und Zucker zu einem glatten Teig verrühren, 10 Minuten ruhen lassen.
            Etwas Butter in der Pfanne erhitzen, eine Kelle Teig hineingeben und verteilen.
            Von beiden Seiten goldbraun backen.
            Süß oder herzhaft füllen.
        """),

        // ---------- Normal ----------
        r("Spaghetti Bolognese", NORMAL, """
            500 g Spaghetti
            500 g Rinderhackfleisch
            1 Zwiebel, 1 Karotte, 1 Stange Sellerie
            2 Knoblauchzehen
            2 EL Tomatenmark
            2 Dosen gehackte Tomaten
            Oregano, Salz, Pfeffer, Parmesan
        """, """
            Gemüse fein würfeln. Hackfleisch krümelig anbraten, Gemüse dazugeben.
            Tomatenmark kurz mitrösten, Tomaten zugeben.
            Mindestens 30 Minuten köcheln lassen, würzen.
            Mit Spaghetti und Parmesan servieren.
        """),
        r("Hähnchen-Curry", NORMAL, """
            500 g Hähnchenbrust
            1 Dose Kokosmilch
            1 Paprika
            1 Zwiebel
            2 EL rote Currypaste
            1 EL Fischsoße oder Sojasoße
            Limette, Koriander, Reis
        """, """
            Hähnchen in Stücke schneiden und anbraten.
            Zwiebel und Paprika dazugeben, Currypaste mitrösten.
            Kokosmilch angießen und 10 Minuten köcheln.
            Mit Fischsoße und Limette abschmecken, mit Reis servieren.
        """),
        r("Frikadellen mit Kartoffelsalat", NORMAL, """
            500 g gemischtes Hackfleisch
            1 altbackenes Brötchen
            1 Ei, 1 Zwiebel
            1 TL Senf
            1 kg Kartoffeln
            1 Gurke, Essig, Öl, Brühe
            Salz, Pfeffer
        """, """
            Kartoffeln kochen, pellen, in Scheiben schneiden. Mit warmer Brühe, Essig, Öl und Gurke mischen, ziehen lassen.
            Brötchen einweichen und ausdrücken. Mit Hack, Ei, gewürfelter Zwiebel, Senf und Gewürzen verkneten.
            Frikadellen formen und in der Pfanne von beiden Seiten braten.
        """),
        r("Lachs mit Ofengemüse", NORMAL, """
            4 Lachsfilets
            500 g kleine Kartoffeln
            1 Zucchini, 1 Paprika
            1 rote Zwiebel
            Olivenöl, Zitrone, Dill
            Salz, Pfeffer
        """, """
            Kartoffeln halbieren, Gemüse schneiden, mit Öl und Salz auf einem Blech mischen.
            Bei 200 °C 20 Minuten backen.
            Lachs dazulegen, mit Zitrone und Dill würzen, weitere 12 bis 15 Minuten garen.
        """),
        r("Gulasch", NORMAL, """
            800 g Rindergulasch
            500 g Zwiebeln
            2 EL Tomatenmark
            2 EL Paprikapulver edelsüß
            500 ml Rinderbrühe
            Kümmel, Majoran, Salz, Pfeffer
        """, """
            Fleisch portionsweise kräftig anbraten.
            Zwiebeln würfeln und mitbraten, bis sie bräunen. Tomatenmark und Paprika kurz mitrösten.
            Mit Brühe ablöschen, Gewürze dazu.
            Zugedeckt etwa 2 Stunden schmoren. Dazu Nudeln, Knödel oder Brot.
        """),
        r("Chili con Carne", NORMAL, """
            500 g Rinderhackfleisch
            1 Dose Kidneybohnen
            1 Dose Mais
            2 Dosen gehackte Tomaten
            1 Zwiebel, 1 Paprika
            Chili, Kreuzkümmel, Paprikapulver
            Salz, Pfeffer
        """, """
            Hackfleisch anbraten, Zwiebel und Paprika dazugeben.
            Gewürze, Tomaten, Bohnen und Mais zugeben.
            30 Minuten köcheln lassen, abschmecken.
            Mit Reis, Brot oder Nachos servieren.
        """),
        r("Schnitzel mit Bratkartoffeln", NORMAL, """
            4 Schweineschnitzel
            2 Eier, Mehl, Paniermehl
            1 kg Kartoffeln (am Vortag gekocht)
            1 Zwiebel
            Butterschmalz, Zitrone
            Salz, Pfeffer
        """, """
            Schnitzel flach klopfen, würzen und nacheinander in Mehl, Ei und Paniermehl wenden.
            In reichlich Butterschmalz goldbraun ausbacken.
            Kartoffeln in Scheiben schneiden und mit Zwiebeln knusprig braten.
            Mit Zitronenspalten servieren.
        """),
        r("Hähnchen-Wraps", NORMAL, """
            4 Tortilla-Wraps
            400 g Hähnchenbrust
            1 Paprika, 1 Avocado
            Salat, Mais
            100 g Schmand oder Joghurt
            Paprikapulver, Kreuzkümmel, Salz
        """, """
            Hähnchen in Streifen schneiden, würzen und braten.
            Gemüse und Avocado schneiden.
            Wraps kurz erwärmen, mit Schmand bestreichen und belegen.
            Einrollen und servieren.
        """),
        r("Rindfleisch-Burger", NORMAL, """
            4 Burger-Brötchen
            600 g Rinderhackfleisch
            4 Scheiben Cheddar
            Salat, Tomate, Gurke, Zwiebel
            Ketchup, Senf, Mayo
            Salz, Pfeffer
        """, """
            Hack zu 4 flachen Patties formen, salzen und pfeffern.
            In der Pfanne oder auf dem Grill 3 bis 4 Minuten pro Seite braten, Käse kurz vor Ende darauflegen.
            Brötchen anrösten und mit Soßen, Gemüse und Patty belegen.
        """),
        r("Linseneintopf mit Würstchen", NORMAL, """
            250 g Tellerlinsen
            4 Wiener Würstchen
            2 Kartoffeln, 2 Karotten
            1 Stück Sellerie, 1 Zwiebel
            1 l Gemüsebrühe
            Essig, Majoran, Salz, Pfeffer
        """, """
            Zwiebel anschwitzen, gewürfeltes Gemüse und Linsen dazugeben.
            Mit Brühe aufgießen und etwa 35 Minuten köcheln.
            Würstchen in Scheiben schneiden und 5 Minuten mitziehen lassen.
            Mit einem Schuss Essig und Majoran abschmecken.
        """),
    )
}
