package de.planer.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events WHERE epochDay BETWEEN :from AND :to ORDER BY epochDay, minutes")
    fun between(from: Long, to: Long): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE epochDay >= :from ORDER BY epochDay, minutes LIMIT :limit")
    fun upcoming(from: Long, limit: Int): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE epochDay = :day ORDER BY minutes")
    suspend fun onDay(day: Long): List<Event>

    @Upsert suspend fun upsert(event: Event): Long
    @Delete suspend fun delete(event: Event)
}

@Dao
interface BirthdayDao {
    @Query("SELECT * FROM birthdays ORDER BY month, day, name")
    fun all(): Flow<List<Birthday>>

    @Query("SELECT * FROM birthdays WHERE month = :month AND day = :day")
    suspend fun on(month: Int, day: Int): List<Birthday>

    @Upsert suspend fun upsert(birthday: Birthday): Long
    @Delete suspend fun delete(birthday: Birthday)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun all(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun get(id: Long): Note?

    @Upsert suspend fun upsert(note: Note): Long
    @Query("DELETE FROM notes WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_items ORDER BY done, createdAt")
    fun items(): Flow<List<ShoppingItem>>

    @Upsert suspend fun upsert(item: ShoppingItem): Long
    @Insert suspend fun insertAll(items: List<ShoppingItem>)
    @Delete suspend fun delete(item: ShoppingItem)
    @Query("DELETE FROM shopping_items WHERE done = 1") suspend fun clearDone()

    @Query("SELECT * FROM prices ORDER BY date DESC")
    fun prices(): Flow<List<PriceEntry>>

    @Upsert suspend fun upsertPrice(price: PriceEntry): Long
    @Delete suspend fun deletePrice(price: PriceEntry)
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY title COLLATE NOCASE")
    fun all(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    fun observe(id: Long): Flow<Recipe?>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun get(id: Long): Recipe?

    @Query("UPDATE recipes SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Upsert suspend fun upsert(recipe: Recipe): Long
    @Query("DELETE FROM recipes WHERE id = :id") suspend fun delete(id: Long)
}
