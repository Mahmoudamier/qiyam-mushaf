package com.qiyam.mushaf.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Saved reading positions. Deliberately stored in a separate Room database from the
 * "last read" preferences so that automatic last-read updates can never alter bookmarks.
 */
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val page: Int,
    val surah: Int,
    val surahName: String,
    val ayah: Int,
    val juz: Int,
    val hizb: Int,
    val rub: Int,
    val createdAt: Long,
)

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE page = :page ORDER BY createdAt DESC, id DESC")
    fun observeForPage(page: Int): Flow<List<BookmarkEntity>>

    @Insert
    suspend fun insert(bookmark: BookmarkEntity): Long

    @Query("UPDATE bookmarks SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun delete(id: Long)
}

@Database(entities = [BookmarkEntity::class], version = 1, exportSchema = false)
abstract class QiyamDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        fun build(context: Context): QiyamDatabase =
            Room.databaseBuilder(context.applicationContext, QiyamDatabase::class.java, "qiyam_bookmarks.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}

class BookmarkRepository(private val dao: BookmarkDao) {
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeAll()

    fun forPage(page: Int): Flow<List<BookmarkEntity>> = dao.observeForPage(page)

    suspend fun add(name: String, page: MushafPage, now: Long = System.currentTimeMillis()): Long =
        dao.insert(
            BookmarkEntity(
                name = name.trim(),
                page = page.n,
                surah = page.surah,
                surahName = page.surahName,
                ayah = page.ayah,
                juz = page.juz,
                hizb = page.hizb,
                rub = page.rub,
                createdAt = now,
            )
        )

    suspend fun rename(id: Long, name: String) {
        val clean = name.trim()
        if (clean.isNotEmpty()) dao.rename(id, clean)
    }

    suspend fun delete(id: Long) = dao.delete(id)
}
