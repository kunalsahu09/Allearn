package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_lessons")
data class CachedLessonEntity(
    @PrimaryKey val id: String,
    val queryText: String,
    val topicTitleHindi: String,
    val topicTitleEnglish: String,
    val subjectId: String,
    val animationTemplate: String,
    val payloadJson: String,
    val lastScore: Int?,
    val totalQuestions: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "custom_syllabus_entries")
data class CustomSyllabusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val academicSession: String,
    val classLevel: Int,
    val subjectId: String,
    val textbookTitle: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val topicTitle: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface CachedLessonDao {
    @Query("SELECT * FROM cached_lessons ORDER BY updatedAtMillis DESC LIMIT 20")
    fun observeRecentLessons(): Flow<List<CachedLessonEntity>>

    @Query("SELECT * FROM cached_lessons WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CachedLessonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CachedLessonEntity)

    @Query("UPDATE cached_lessons SET lastScore = :score, totalQuestions = :total, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun updateQuizScore(id: String, score: Int, total: Int, updatedAt: Long)

    @Query("DELETE FROM cached_lessons WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomSyllabusDao {
    @Query("SELECT * FROM custom_syllabus_entries ORDER BY academicSession DESC, classLevel ASC, chapterNumber ASC")
    fun observeAll(): Flow<List<CustomSyllabusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomSyllabusEntity)

    @Query("DELETE FROM custom_syllabus_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [CachedLessonEntity::class, CustomSyllabusEntity::class],
    version = 2,
    exportSchema = false
)
abstract class LearnVisuallyDatabase : RoomDatabase() {
    abstract fun cachedLessonDao(): CachedLessonDao
    abstract fun customSyllabusDao(): CustomSyllabusDao

    companion object {
        @Volatile
        private var INSTANCE: LearnVisuallyDatabase? = null

        fun getInstance(context: Context): LearnVisuallyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LearnVisuallyDatabase::class.java,
                    "learn_visually_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
