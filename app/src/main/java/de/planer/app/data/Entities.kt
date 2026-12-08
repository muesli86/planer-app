package de.planer.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    /** Datum als Tage seit 1970 (LocalDate.toEpochDay). */
    val epochDay: Long,
    /** Uhrzeit in Minuten nach Mitternacht, null = ganztägig. */
    val minutes: Int? = null,
    val note: String = "",
)

@Entity(tableName = "birthdays")
data class Birthday(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val month: Int,
    val day: Int,
    /** Geburtsjahr, optional (für "wird X Jahre"). */
    val year: Int? = null,
)

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val updatedAt: Long,
)

@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val done: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Ein gemerkter Preis für ein Produkt in einem Geschäft. */
@Entity(tableName = "prices")
data class PriceEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Produktname in Kleinbuchstaben, damit "Milch" und "milch" zusammenpassen. */
    val product: String,
    val store: String,
    val price: Double,
    val date: Long = System.currentTimeMillis(),
)

enum class RecipeCategory(val label: String) {
    NORMAL("Normal"),
    VEGETARIAN("Vegetarisch"),
    VEGAN("Vegan"),
}

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    /** Name eines [RecipeCategory]-Werts. */
    val category: String = RecipeCategory.NORMAL.name,
    val ingredients: String = "",
    val instructions: String = "",
    val sourceUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** Lieblingsgericht (Stern). Nur Favoriten kommen aufs Glücksrad. */
    @ColumnInfo(defaultValue = "0") val favorite: Boolean = false,
    /** Für wie viele Personen die Zutatenmengen gedacht sind. */
    @ColumnInfo(defaultValue = "4") val servings: Int = 4,
) {
    val categoryEnum: RecipeCategory
        get() = RecipeCategory.entries.firstOrNull { it.name == category } ?: RecipeCategory.NORMAL
}

/** Filter für Rezeptliste und Glücksrad. "Vegetarisch" schließt vegane Rezepte mit ein. */
enum class DietFilter(val label: String) {
    ALL("Normal (alles)"),
    VEGETARIAN("Vegetarisch"),
    VEGAN("Vegan");

    fun matches(recipe: Recipe): Boolean = when (this) {
        ALL -> true
        VEGETARIAN -> recipe.categoryEnum != RecipeCategory.NORMAL
        VEGAN -> recipe.categoryEnum == RecipeCategory.VEGAN
    }
}
