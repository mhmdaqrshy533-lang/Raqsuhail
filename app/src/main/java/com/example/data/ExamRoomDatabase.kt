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
import kotlinx.coroutines.flow.map

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val grade: String,
    val updatedAt: Long,
    val payloadJson: String
)

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExamEntity?

    @Query("SELECT * FROM exams ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getMostRecent(): ExamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ExamEntity)

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM exams")
    suspend fun count(): Int
}

@Database(entities = [ExamEntity::class], version = 1, exportSchema = false)
abstract class RaqeemDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao

    companion object {
        @Volatile
        private var INSTANCE: RaqeemDatabase? = null

        fun getInstance(context: Context): RaqeemDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RaqeemDatabase::class.java,
                    "raqeem_exams.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

data class SavedExamSummary(
    val id: String,
    val title: String,
    val subject: String,
    val grade: String,
    val updatedAt: Long
)

class ExamRepository(private val examDao: ExamDao) {
    val savedExams: Flow<List<SavedExamSummary>> = examDao.observeAll().map { entities ->
        entities.map {
            SavedExamSummary(
                id = it.id,
                title = it.title,
                subject = it.subject,
                grade = it.grade,
                updatedAt = it.updatedAt
            )
        }
    }

    suspend fun ensureSeeded(): ExamDocument {
        val existingCount = examDao.count()
        if (existingCount == 0) {
            val defaultDoc = DefaultExamFactory.createDefaultYarmoukExam()
            saveExam(defaultDoc)
            return defaultDoc
        }
        return loadMostRecent() ?: DefaultExamFactory.createDefaultYarmoukExam()
    }

    private suspend fun loadMostRecent(): ExamDocument? {
        val first = examDao.getMostRecent() ?: return null
        return ExamJsonSerializer.fromJson(first.payloadJson).getOrNull()
    }

    suspend fun loadExam(id: String): ExamDocument? {
        val entity = examDao.getById(id) ?: return null
        return ExamJsonSerializer.fromJson(entity.payloadJson).getOrNull()
    }

    suspend fun saveExam(doc: ExamDocument) {
        val stamped = doc.copy(updatedAt = System.currentTimeMillis())
        val entity = ExamEntity(
            id = stamped.id,
            title = stamped.metadata.examTitle.ifBlank { stamped.metadata.subject },
            subject = stamped.metadata.subject,
            grade = stamped.metadata.grade,
            updatedAt = stamped.updatedAt,
            payloadJson = ExamJsonSerializer.toJson(stamped)
        )
        examDao.upsert(entity)
    }

    suspend fun deleteExam(id: String) {
        examDao.deleteById(id)
    }
}
