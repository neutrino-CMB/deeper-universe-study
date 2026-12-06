package com.nexus.learning.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String = "",
    val scheduledAtMillis: Long,
    val durationMinutes: Int = 0,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val term: String,
    val meaning: String,
    val phonetic: String = "",
    val example: String = "",
    val repetitions: Int = 0,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val dueAtMillis: Long = System.currentTimeMillis(),
    val lastReviewedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val title: String,
    val questionText: String = "",
    val myAnswer: String = "",
    val correctAnswer: String = "",
    val analysis: String = "",
    val knowledgeTags: String = "",
    val imageUri: String? = null,
    val reviewCount: Int = 0,
    val nextReviewAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_memory")
data class LearningMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val title: String,
    val content: String,
    val tags: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "vocabulary_review_logs",
    foreignKeys = [
        ForeignKey(
            entity = VocabularyEntity::class,
            parentColumns = ["id"],
            childColumns = ["vocabularyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["vocabularyId"]), Index(value = ["reviewedAtMillis"])]
)
data class VocabularyReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vocabularyId: Long,
    val reviewedAtMillis: Long,
    val grade: Int,
    val previousIntervalDays: Int,
    val nextIntervalDays: Int,
    val nextDueAtMillis: Long
)

@Dao
interface StudyTaskDao {
    @Query("SELECT * FROM study_tasks ORDER BY scheduledAtMillis ASC")
    fun observeAll(): Flow<List<StudyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: StudyTaskEntity): Long

    @Update
    suspend fun update(task: StudyTaskEntity)

    @Delete
    suspend fun delete(task: StudyTaskEntity)

    @Query("SELECT COUNT(*) FROM study_tasks")
    suspend fun count(): Int
}

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary ORDER BY dueAtMillis ASC")
    fun observeAll(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE dueAtMillis <= :nowMillis ORDER BY dueAtMillis ASC")
    fun observeDue(nowMillis: Long): Flow<List<VocabularyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(word: VocabularyEntity): Long

    @Update
    suspend fun update(word: VocabularyEntity)

    @Delete
    suspend fun delete(word: VocabularyEntity)
}

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistakes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<MistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mistake: MistakeEntity): Long

    @Update
    suspend fun update(mistake: MistakeEntity)

    @Delete
    suspend fun delete(mistake: MistakeEntity)
}

@Dao
interface LearningMemoryDao {
    @Query("SELECT * FROM learning_memory ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<LearningMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: LearningMemoryEntity): Long

    @Update
    suspend fun update(entry: LearningMemoryEntity)

    @Delete
    suspend fun delete(entry: LearningMemoryEntity)
}

@Dao
interface VocabularyReviewLogDao {
    @Query("SELECT * FROM vocabulary_review_logs WHERE vocabularyId = :vocabularyId ORDER BY reviewedAtMillis DESC")
    fun observeForWord(vocabularyId: Long): Flow<List<VocabularyReviewLogEntity>>

    @Insert
    suspend fun insert(log: VocabularyReviewLogEntity): Long
}

@Database(
    entities = [
        StudyTaskEntity::class,
        VocabularyEntity::class,
        MistakeEntity::class,
        LearningMemoryEntity::class,
        VocabularyReviewLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NexusDatabase : RoomDatabase() {
    abstract fun studyTaskDao(): StudyTaskDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun learningMemoryDao(): LearningMemoryDao
    abstract fun vocabularyReviewLogDao(): VocabularyReviewLogDao

    companion object {
        @Volatile
        private var INSTANCE: NexusDatabase? = null

        fun getInstance(context: Context): NexusDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexusDatabase::class.java,
                    "nexus_learning.db"
                ).build().also { INSTANCE = it }
            }
    }
}
