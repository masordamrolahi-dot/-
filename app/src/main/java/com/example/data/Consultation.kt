package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "consultations")
data class Consultation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val symptoms: String,
    val primarySpecialistId: String,
    val primarySpecialistName: String,
    val commissionOutput: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageType: String? = null // e.g. "Chest X-Ray", "Brain MRI", "Knee X-Ray", "Skin Lesion"
)

@Dao
interface ConsultationDao {
    @Query("SELECT * FROM consultations ORDER BY timestamp DESC")
    fun getAllConsultations(): Flow<List<Consultation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsultation(consultation: Consultation)

    @Query("DELETE FROM consultations WHERE id = :id")
    suspend fun deleteConsultationById(id: Int)

    @Query("DELETE FROM consultations")
    suspend fun clearAll()
}

@Database(entities = [Consultation::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun consultationDao(): ConsultationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "simorgan_medical_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                super.toString()
                INSTANCE = instance
                instance
            }
        }
    }
}

class ConsultationRepository(private val consultationDao: ConsultationDao) {
    val allConsultations: Flow<List<Consultation>> = consultationDao.getAllConsultations()

    suspend fun insert(consultation: Consultation) {
        consultationDao.insertConsultation(consultation)
    }

    suspend fun deleteById(id: Int) {
        consultationDao.deleteConsultationById(id)
    }

    suspend fun clearAll() {
        consultationDao.clearAll()
    }
}
