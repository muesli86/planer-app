package de.planer.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Event::class, Birthday::class, Note::class, ShoppingItem::class, PriceEntry::class, Recipe::class],
    version = 1,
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
            Room.databaseBuilder(context, AppDatabase::class.java, "planer.db").build()
    }
}
