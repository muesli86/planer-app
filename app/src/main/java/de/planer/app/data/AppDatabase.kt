package de.planer.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Event::class, Birthday::class, Note::class, ShoppingItem::class, PriceEntry::class, Recipe::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun events(): EventDao
    abstract fun birthdays(): BirthdayDao
    abstract fun notes(): NoteDao
    abstract fun shopping(): ShoppingDao
    abstract fun recipes(): RecipeDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "planer.db")
                .addMigrations(MIGRATION_1_2)
                .build()

        /** Version 2: Favoriten und Personenzahl bei Rezepten. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE recipes ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE recipes ADD COLUMN servings INTEGER NOT NULL DEFAULT 4")
            }
        }
    }
}
