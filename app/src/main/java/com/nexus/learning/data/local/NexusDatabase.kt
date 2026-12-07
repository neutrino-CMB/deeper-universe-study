package com.nexus.learning.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.ColumnInfo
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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "six_week_goals", indices = [Index(value = ["subject"]), Index(value = ["nextReviewAtMillis"])])
data class SixWeekGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val module: String,
    val target: String,
    @ColumnInfo(defaultValue = "''") val baseline: String = "",
    @ColumnInfo(defaultValue = "''") val weakPoints: String = "",
    @ColumnInfo(defaultValue = "'MEDIUM'") val priority: String = "MEDIUM",
    val startAtMillis: Long,
    val endAtMillis: Long,
    val nextReviewAtMillis: Long,
    val lastReviewedAtMillis: Long? = null,
    @ColumnInfo(defaultValue = "''") val reviewNote: String = "",
    @ColumnInfo(defaultValue = "'次'") val progressUnit: String = "次",
    @ColumnInfo(defaultValue = "0") val totalTargetCount: Int = 0,
    @ColumnInfo(defaultValue = "0") val weeklyTargetCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "goal_progress_logs", indices = [Index(value = ["goalId"]), Index(value = ["completedAtMillis"])])
data class GoalProgressLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val amount: Int = 1,
    val completedAtMillis: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''") val note: String = ""
)



@Entity(
    tableName = "goal_review_logs",
    foreignKeys = [ForeignKey(
        entity = SixWeekGoalEntity::class,
        parentColumns = ["id"],
        childColumns = ["goalId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["goalId"]), Index(value = ["reviewedAtMillis"]), Index(value = ["nextDueAtMillis"])]
)
data class GoalReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val masteryLevel: String,
    val note: String = "",
    val reviewedAtMillis: Long = System.currentTimeMillis(),
    val intervalDays: Int,
    val nextDueAtMillis: Long
)

@Entity(
    tableName = "goal_subtopics",
    foreignKeys = [ForeignKey(
        entity = SixWeekGoalEntity::class,
        parentColumns = ["id"],
        childColumns = ["goalId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["goalId"]), Index(value = ["goalId", "sortOrder"])]
)
data class GoalSubtopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val title: String,
    val detail: String = "",
    val sortOrder: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "subtopic_activities",
    foreignKeys = [ForeignKey(
        entity = GoalSubtopicEntity::class,
        parentColumns = ["id"],
        childColumns = ["subtopicId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["subtopicId"]), Index(value = ["completedAtMillis"])]
)
data class SubtopicActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subtopicId: Long,
    val sourceType: String,
    val sourceTitle: String,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "rolling_study_blocks",
    indices = [Index(value = ["subject"]), Index(value = ["nextDueAtMillis"]), Index(value = ["isPaused"])]
)
data class RollingStudyBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val title: String,
    val detail: String = "",
    val rotationIntervalDays: Int = 3,
    val lastStudiedAtMillis: Long? = null,
    val nextDueAtMillis: Long? = null,
    val completedCycles: Int = 0,
    val mastery: String = "NOT_STARTED",
    val isPaused: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "rolling_study_review_logs",
    foreignKeys = [ForeignKey(
        entity = RollingStudyBlockEntity::class,
        parentColumns = ["id"],
        childColumns = ["blockId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["blockId"]), Index(value = ["reviewedAtMillis"])]
)
data class RollingStudyReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val blockId: Long,
    val mastery: String,
    val intervalDays: Int,
    val reviewedAtMillis: Long,
    val nextDueAtMillis: Long,
    val note: String = ""
)

@Entity(tableName = "exam_papers", indices = [Index(value = ["examAtMillis"])])
data class ExamPaperEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    @ColumnInfo(defaultValue = "'其他'") val subject: String = "其他",
    val note: String = "",
    val examAtMillis: Long = System.currentTimeMillis(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "exam_questions",
    foreignKeys = [ForeignKey(
        entity = ExamPaperEntity::class,
        parentColumns = ["id"],
        childColumns = ["paperId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["paperId"])]
)
data class ExamQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val paperId: Long,
    val title: String,
    val questionType: String = "未分类",
    val maxScore: Double,
    val earnedScore: Double,
    val knowledgePointsText: String = "",
    val errorType: String = "未归因",
    val reflection: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String = "",
    val scheduledAtMillis: Long,
    val durationMinutes: Int = 0,
    val isCompleted: Boolean = false,
    @ColumnInfo(defaultValue = "'PLANNED'") val status: String = "PLANNED",
    val completedAtMillis: Long? = null,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)


@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = StudyTaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["taskId"]), Index(value = ["endedAtMillis"])]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val startedAtMillis: Long?,
    val accumulatedMillis: Long = 0,
    val isPaused: Boolean = false,
    val endedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)


@Entity(tableName = "daily_reviews")
data class DailyReviewEntity(
    @PrimaryKey val dateKey: String,
    val wins: String = "",
    val blockers: String = "",
    val nextStep: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_reviews")
data class WeeklyReviewEntity(
    @PrimaryKey val weekStartKey: String,
    val wins: String = "",
    val blockers: String = "",
    val nextWeekFocus: String = "",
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
    val updatedAtMillis: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "1") val bookRound: Int = 1,
    val lastRoundSeenAtMillis: Long? = null
)

@Entity(
    tableName = "language_items",
    indices = [Index(value = ["kind"]), Index(value = ["dueAtMillis"])]
)
data class LanguageItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val expression: String,
    val meaning: String = "",
    val context: String = "",
    val sourceType: String = "",
    val sourceTitle: String = "",
    val questionType: String = "",
    val usageNote: String = "",
    val priority: String = "MEDIUM",
    val dueAtMillis: Long = System.currentTimeMillis(),
    val repetitions: Int = 0,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val lastReviewedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages", indices = [Index(value = ["createdAtMillis"])])
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val content: String,
    val providerId: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recitation_passages")
data class RecitationPassageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceLabel: String = "",
    val originalText: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "recitation_segments",
    foreignKeys = [ForeignKey(
        entity = RecitationPassageEntity::class,
        parentColumns = ["id"],
        childColumns = ["passageId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [
        Index(value = ["passageId"]),
        Index(value = ["passageId", "position"], unique = true)
    ]
)
data class RecitationSegmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val passageId: Long,
    val position: Int,
    val content: String,
    val state: String = "NEW",
    val attempts: Int = 0,
    val lastPracticedAtMillis: Long? = null,
    @ColumnInfo(defaultValue = "0") val nextReviewAtMillis: Long = 0L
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
    @ColumnInfo(defaultValue = "''") val errorCategory: String = "",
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
interface SixWeekGoalDao {
    @Query("SELECT * FROM six_week_goals ORDER BY CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END, nextReviewAtMillis ASC, subject ASC")
    fun observeAll(): Flow<List<SixWeekGoalEntity>>
    @Query("SELECT * FROM six_week_goals")
    suspend fun getAllOnce(): List<SixWeekGoalEntity>

    @Query("SELECT * FROM six_week_goals WHERE id = :goalId LIMIT 1")
    suspend fun getById(goalId: Long): SixWeekGoalEntity?
    @Insert suspend fun insert(goal: SixWeekGoalEntity): Long
    @Update suspend fun update(goal: SixWeekGoalEntity)
    @Delete suspend fun delete(goal: SixWeekGoalEntity)
}

@Dao
interface RollingStudyBlockDao {
    @Query("SELECT * FROM rolling_study_blocks ORDER BY isPaused ASC, nextDueAtMillis IS NULL ASC, nextDueAtMillis ASC, subject ASC, title ASC")
    fun observeAll(): Flow<List<RollingStudyBlockEntity>>

    @Query("SELECT * FROM rolling_study_blocks WHERE isPaused = 0 AND (nextDueAtMillis IS NULL OR nextDueAtMillis <= :nowMillis) ORDER BY nextDueAtMillis ASC, subject ASC, title ASC")
    fun observeDue(nowMillis: Long): Flow<List<RollingStudyBlockEntity>>

    @Query("SELECT * FROM rolling_study_blocks")
    suspend fun getAllOnce(): List<RollingStudyBlockEntity>

    @Query("SELECT * FROM rolling_study_blocks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RollingStudyBlockEntity?

    @Insert
    suspend fun insert(block: RollingStudyBlockEntity): Long

    @Update
    suspend fun update(block: RollingStudyBlockEntity)

    @Delete
    suspend fun delete(block: RollingStudyBlockEntity)
}

@Dao
interface RollingStudyReviewLogDao {
    @Query("SELECT * FROM rolling_study_review_logs ORDER BY reviewedAtMillis DESC")
    fun observeAll(): Flow<List<RollingStudyReviewLogEntity>>

    @Query("SELECT * FROM rolling_study_review_logs WHERE blockId = :blockId ORDER BY reviewedAtMillis DESC")
    fun observeForBlock(blockId: Long): Flow<List<RollingStudyReviewLogEntity>>

    @Insert
    suspend fun insert(log: RollingStudyReviewLogEntity): Long
}

@Dao
interface ExamPaperDao {
    @Query("SELECT * FROM exam_papers ORDER BY examAtMillis DESC, id DESC")
    fun observeAll(): Flow<List<ExamPaperEntity>>

    @Insert
    suspend fun insert(paper: ExamPaperEntity): Long

    @Update
    suspend fun update(paper: ExamPaperEntity)

    @Delete
    suspend fun delete(paper: ExamPaperEntity)
}

@Dao
interface ExamQuestionDao {
    @Query("SELECT * FROM exam_questions ORDER BY paperId ASC, id ASC")
    fun observeAll(): Flow<List<ExamQuestionEntity>>

    @Insert
    suspend fun insert(question: ExamQuestionEntity): Long

    @Update
    suspend fun update(question: ExamQuestionEntity)

    @Delete
    suspend fun delete(question: ExamQuestionEntity)
}

@Dao
interface GoalProgressLogDao {
    @Query("SELECT * FROM goal_progress_logs ORDER BY completedAtMillis DESC")
    fun observeAll(): Flow<List<GoalProgressLogEntity>>
    @Insert suspend fun insert(log: GoalProgressLogEntity): Long
    @Query("DELETE FROM goal_progress_logs WHERE goalId = :goalId")
    suspend fun deleteForGoal(goalId: Long)
}



@Dao
interface GoalReviewLogDao {
    @Query("SELECT * FROM goal_review_logs ORDER BY reviewedAtMillis DESC")
    fun observeAll(): Flow<List<GoalReviewLogEntity>>

    @Query("SELECT * FROM goal_review_logs WHERE goalId = :goalId ORDER BY reviewedAtMillis DESC")
    fun observeForGoal(goalId: Long): Flow<List<GoalReviewLogEntity>>

    @Insert
    suspend fun insert(log: GoalReviewLogEntity): Long
}

@Dao
interface GoalSubtopicDao {
    @Query("SELECT * FROM goal_subtopics ORDER BY goalId ASC, sortOrder ASC, createdAtMillis ASC")
    fun observeAll(): Flow<List<GoalSubtopicEntity>>

    @Query("SELECT * FROM goal_subtopics WHERE goalId = :goalId ORDER BY sortOrder ASC, createdAtMillis ASC")
    fun observeForGoal(goalId: Long): Flow<List<GoalSubtopicEntity>>

    @Insert
    suspend fun insert(subtopic: GoalSubtopicEntity): Long

    @Update
    suspend fun update(subtopic: GoalSubtopicEntity)

    @Delete
    suspend fun delete(subtopic: GoalSubtopicEntity)
}

@Dao
interface SubtopicActivityDao {
    @Query("SELECT * FROM subtopic_activities ORDER BY createdAtMillis ASC, id ASC")
    fun observeAll(): Flow<List<SubtopicActivityEntity>>

    @Query("SELECT * FROM subtopic_activities WHERE subtopicId = :subtopicId ORDER BY createdAtMillis ASC, id ASC")
    fun observeForSubtopic(subtopicId: Long): Flow<List<SubtopicActivityEntity>>

    @Insert
    suspend fun insert(activity: SubtopicActivityEntity): Long

    @Update
    suspend fun update(activity: SubtopicActivityEntity)

    @Delete
    suspend fun delete(activity: SubtopicActivityEntity)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY createdAtMillis ASC, id ASC")
    fun observeAll(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clear()
}

@Dao
interface RecitationPassageDao {
    @Query("SELECT * FROM recitation_passages ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<RecitationPassageEntity>>

    @Insert
    suspend fun insert(passage: RecitationPassageEntity): Long

    @Update
    suspend fun update(passage: RecitationPassageEntity)

    @Delete
    suspend fun delete(passage: RecitationPassageEntity)
}

@Dao
interface RecitationSegmentDao {
    @Query("SELECT * FROM recitation_segments ORDER BY passageId ASC, position ASC")
    fun observeAll(): Flow<List<RecitationSegmentEntity>>

    @Query("SELECT * FROM recitation_segments")
    suspend fun getAllOnce(): List<RecitationSegmentEntity>

    @Query("SELECT * FROM recitation_segments WHERE id = :segmentId LIMIT 1")
    suspend fun getById(segmentId: Long): RecitationSegmentEntity?

    @Query("SELECT * FROM recitation_segments WHERE passageId = :passageId ORDER BY position ASC")
    fun observeForPassage(passageId: Long): Flow<List<RecitationSegmentEntity>>

    @Insert
    suspend fun insertAll(segments: List<RecitationSegmentEntity>)

    @Update
    suspend fun update(segment: RecitationSegmentEntity)
}

@Dao
interface DailyReviewDao {
    @Query("SELECT * FROM daily_reviews ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<DailyReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(review: DailyReviewEntity)
}

@Dao
interface WeeklyReviewDao {
    @Query("SELECT * FROM weekly_reviews ORDER BY weekStartKey DESC")
    fun observeAll(): Flow<List<WeeklyReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(review: WeeklyReviewEntity)
}

@Dao
interface StudyTaskDao {
    @Query("SELECT * FROM study_tasks ORDER BY scheduledAtMillis ASC")
    fun observeAll(): Flow<List<StudyTaskEntity>>

    @Query("SELECT * FROM study_tasks")
    suspend fun getAllOnce(): List<StudyTaskEntity>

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
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE endedAtMillis IS NULL ORDER BY createdAtMillis DESC LIMIT 1")
    fun observeActive(): Flow<StudySessionEntity?>

    @Query("SELECT * FROM study_sessions WHERE endedAtMillis IS NULL ORDER BY createdAtMillis DESC LIMIT 1")
    suspend fun getActive(): StudySessionEntity?

    @Insert
    suspend fun insert(session: StudySessionEntity): Long

    @Update
    suspend fun update(session: StudySessionEntity)

    @Query("SELECT * FROM study_sessions WHERE taskId = :taskId AND endedAtMillis IS NOT NULL ORDER BY endedAtMillis DESC")
    fun observeCompletedForTask(taskId: Long): Flow<List<StudySessionEntity>>
}

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary ORDER BY dueAtMillis ASC")
    fun observeAll(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary")
    suspend fun getAllOnce(): List<VocabularyEntity>

    @Query("SELECT * FROM vocabulary WHERE id = :wordId LIMIT 1")
    suspend fun getById(wordId: Long): VocabularyEntity?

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
interface LanguageItemDao {
    @Query("SELECT * FROM language_items ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<LanguageItemEntity>>

    @Query("SELECT * FROM language_items")
    suspend fun getAllOnce(): List<LanguageItemEntity>

    @Query("SELECT * FROM language_items WHERE id = :itemId LIMIT 1")
    suspend fun getById(itemId: Long): LanguageItemEntity?

    @Insert
    suspend fun insert(item: LanguageItemEntity): Long

    @Update
    suspend fun update(item: LanguageItemEntity)

    @Delete
    suspend fun delete(item: LanguageItemEntity)
}

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistakes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes")
    suspend fun getAllOnce(): List<MistakeEntity>

    @Query("SELECT * FROM mistakes WHERE id = :mistakeId LIMIT 1")
    suspend fun getById(mistakeId: Long): MistakeEntity?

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
        VocabularyReviewLogEntity::class,
        StudySessionEntity::class,
        DailyReviewEntity::class,
        WeeklyReviewEntity::class,
        LanguageItemEntity::class,
        ChatMessageEntity::class,
        RecitationPassageEntity::class,
        RecitationSegmentEntity::class,
        SixWeekGoalEntity::class,
        GoalProgressLogEntity::class,
        GoalSubtopicEntity::class,
        SubtopicActivityEntity::class,
        GoalReviewLogEntity::class,
        RollingStudyBlockEntity::class,
        RollingStudyReviewLogEntity::class,
        ExamPaperEntity::class,
        ExamQuestionEntity::class
    ],
    version = 19,
    exportSchema = false
)
abstract class NexusDatabase : RoomDatabase() {
    abstract fun studyTaskDao(): StudyTaskDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun learningMemoryDao(): LearningMemoryDao
    abstract fun vocabularyReviewLogDao(): VocabularyReviewLogDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun dailyReviewDao(): DailyReviewDao
    abstract fun weeklyReviewDao(): WeeklyReviewDao
    abstract fun languageItemDao(): LanguageItemDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun recitationPassageDao(): RecitationPassageDao
    abstract fun recitationSegmentDao(): RecitationSegmentDao
    abstract fun sixWeekGoalDao(): SixWeekGoalDao
    abstract fun goalProgressLogDao(): GoalProgressLogDao
    abstract fun goalSubtopicDao(): GoalSubtopicDao
    abstract fun subtopicActivityDao(): SubtopicActivityDao
    abstract fun goalReviewLogDao(): GoalReviewLogDao
    abstract fun rollingStudyBlockDao(): RollingStudyBlockDao
    abstract fun rollingStudyReviewLogDao(): RollingStudyReviewLogDao
    abstract fun examPaperDao(): ExamPaperDao
    abstract fun examQuestionDao(): ExamQuestionDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS study_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        taskId INTEGER NOT NULL,
                        startedAtMillis INTEGER,
                        accumulatedMillis INTEGER NOT NULL,
                        isPaused INTEGER NOT NULL,
                        endedAtMillis INTEGER,
                        createdAtMillis INTEGER NOT NULL,
                        FOREIGN KEY(taskId) REFERENCES study_tasks(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_sessions_taskId ON study_sessions(taskId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_sessions_endedAtMillis ON study_sessions(endedAtMillis)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE study_tasks ADD COLUMN status TEXT NOT NULL DEFAULT 'PLANNED'")
                database.execSQL("UPDATE study_tasks SET status = 'COMPLETED' WHERE isCompleted = 1")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS daily_reviews (
                        dateKey TEXT NOT NULL,
                        wins TEXT NOT NULL,
                        blockers TEXT NOT NULL,
                        nextStep TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        PRIMARY KEY(dateKey)
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS weekly_reviews (
                        weekStartKey TEXT NOT NULL,
                        wins TEXT NOT NULL,
                        blockers TEXT NOT NULL,
                        nextWeekFocus TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        PRIMARY KEY(weekStartKey)
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE vocabulary ADD COLUMN bookRound INTEGER NOT NULL DEFAULT 1")
                database.execSQL("ALTER TABLE vocabulary ADD COLUMN lastRoundSeenAtMillis INTEGER")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS language_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        kind TEXT NOT NULL,
                        expression TEXT NOT NULL,
                        meaning TEXT NOT NULL,
                        context TEXT NOT NULL,
                        sourceType TEXT NOT NULL,
                        sourceTitle TEXT NOT NULL,
                        questionType TEXT NOT NULL,
                        usageNote TEXT NOT NULL,
                        priority TEXT NOT NULL,
                        dueAtMillis INTEGER NOT NULL,
                        repetitions INTEGER NOT NULL,
                        easeFactor REAL NOT NULL,
                        intervalDays INTEGER NOT NULL,
                        lastReviewedAtMillis INTEGER,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_language_items_kind ON language_items(kind)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_language_items_dueAtMillis ON language_items(dueAtMillis)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        role TEXT NOT NULL,
                        content TEXT NOT NULL,
                        providerId TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_chat_messages_createdAtMillis ON chat_messages(createdAtMillis)")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS recitation_passages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        sourceLabel TEXT NOT NULL,
                        originalText TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS recitation_segments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        passageId INTEGER NOT NULL,
                        position INTEGER NOT NULL,
                        content TEXT NOT NULL,
                        state TEXT NOT NULL,
                        attempts INTEGER NOT NULL,
                        lastPracticedAtMillis INTEGER,
                        FOREIGN KEY(passageId) REFERENCES recitation_passages(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_recitation_segments_passageId ON recitation_segments(passageId)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_recitation_segments_passageId_position ON recitation_segments(passageId, position)")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS six_week_goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        subject TEXT NOT NULL,
                        module TEXT NOT NULL,
                        target TEXT NOT NULL,
                        baseline TEXT NOT NULL DEFAULT '',
                        weakPoints TEXT NOT NULL DEFAULT '',
                        priority TEXT NOT NULL DEFAULT 'MEDIUM',
                        startAtMillis INTEGER NOT NULL,
                        endAtMillis INTEGER NOT NULL,
                        nextReviewAtMillis INTEGER NOT NULL,
                        lastReviewedAtMillis INTEGER,
                        reviewNote TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_six_week_goals_subject ON six_week_goals(subject)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_six_week_goals_nextReviewAtMillis ON six_week_goals(nextReviewAtMillis)")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE six_week_goals ADD COLUMN progressUnit TEXT NOT NULL DEFAULT '次'")
                database.execSQL("ALTER TABLE six_week_goals ADD COLUMN totalTargetCount INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE six_week_goals ADD COLUMN weeklyTargetCount INTEGER NOT NULL DEFAULT 0")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS goal_progress_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        goalId INTEGER NOT NULL,
                        amount INTEGER NOT NULL DEFAULT 1,
                        completedAtMillis INTEGER NOT NULL,
                        note TEXT NOT NULL DEFAULT ''
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_goal_progress_logs_goalId ON goal_progress_logs(goalId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_goal_progress_logs_completedAtMillis ON goal_progress_logs(completedAtMillis)")
            }
        }


        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS goal_subtopics (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        goalId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        detail TEXT NOT NULL,
                        sortOrder INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        FOREIGN KEY(goalId) REFERENCES six_week_goals(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_goal_subtopics_goalId ON goal_subtopics(goalId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_goal_subtopics_goalId_sortOrder ON goal_subtopics(goalId, sortOrder)")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS subtopic_activities (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        subtopicId INTEGER NOT NULL,
                        sourceType TEXT NOT NULL,
                        sourceTitle TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        completedAtMillis INTEGER,
                        note TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        FOREIGN KEY(subtopicId) REFERENCES goal_subtopics(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_subtopic_activities_subtopicId ON subtopic_activities(subtopicId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_subtopic_activities_completedAtMillis ON subtopic_activities(completedAtMillis)")
            }
        }


        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS goal_review_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        goalId INTEGER NOT NULL,
                        masteryLevel TEXT NOT NULL,
                        note TEXT NOT NULL,
                        reviewedAtMillis INTEGER NOT NULL,
                        intervalDays INTEGER NOT NULL,
                        nextDueAtMillis INTEGER NOT NULL,
                        FOREIGN KEY(goalId) REFERENCES six_week_goals(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_goal_review_logs_goalId ON goal_review_logs(goalId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_goal_review_logs_reviewedAtMillis ON goal_review_logs(reviewedAtMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_goal_review_logs_nextDueAtMillis ON goal_review_logs(nextDueAtMillis)")
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE recitation_segments ADD COLUMN nextReviewAtMillis INTEGER NOT NULL DEFAULT 0")
                database.execSQL("UPDATE recitation_segments SET nextReviewAtMillis = CASE WHEN lastPracticedAtMillis IS NULL THEN 0 WHEN state = 'MASTERED' THEN lastPracticedAtMillis + 259200000 ELSE lastPracticedAtMillis + 86400000 END")
            }
        }
        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS rolling_study_blocks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, subject TEXT NOT NULL, title TEXT NOT NULL, detail TEXT NOT NULL, rotationIntervalDays INTEGER NOT NULL, lastStudiedAtMillis INTEGER, nextDueAtMillis INTEGER, completedCycles INTEGER NOT NULL, mastery TEXT NOT NULL, isPaused INTEGER NOT NULL, createdAtMillis INTEGER NOT NULL, updatedAtMillis INTEGER NOT NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_rolling_study_blocks_subject ON rolling_study_blocks(subject)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_rolling_study_blocks_nextDueAtMillis ON rolling_study_blocks(nextDueAtMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_rolling_study_blocks_isPaused ON rolling_study_blocks(isPaused)")
            }
        }

        private val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS rolling_study_review_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, blockId INTEGER NOT NULL, mastery TEXT NOT NULL, intervalDays INTEGER NOT NULL, reviewedAtMillis INTEGER NOT NULL, nextDueAtMillis INTEGER NOT NULL, note TEXT NOT NULL, FOREIGN KEY(blockId) REFERENCES rolling_study_blocks(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_rolling_study_review_logs_blockId ON rolling_study_review_logs(blockId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_rolling_study_review_logs_reviewedAtMillis ON rolling_study_review_logs(reviewedAtMillis)")
            }
        }

        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS exam_papers (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, note TEXT NOT NULL, examAtMillis INTEGER NOT NULL, createdAtMillis INTEGER NOT NULL, updatedAtMillis INTEGER NOT NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_exam_papers_examAtMillis ON exam_papers(examAtMillis)")
                database.execSQL("CREATE TABLE IF NOT EXISTS exam_questions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, paperId INTEGER NOT NULL, title TEXT NOT NULL, questionType TEXT NOT NULL, maxScore REAL NOT NULL, earnedScore REAL NOT NULL, knowledgePointsText TEXT NOT NULL, errorType TEXT NOT NULL, reflection TEXT NOT NULL, createdAtMillis INTEGER NOT NULL, FOREIGN KEY(paperId) REFERENCES exam_papers(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_exam_questions_paperId ON exam_questions(paperId)")
            }
        }

        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE exam_papers ADD COLUMN subject TEXT NOT NULL DEFAULT '其他'")
            }
        }

        private val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE mistakes ADD COLUMN errorCategory TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: NexusDatabase? = null

        fun getInstance(context: Context): NexusDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexusDatabase::class.java,
                    "nexus_learning.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19).build().also { INSTANCE = it }
            }
    }
}
