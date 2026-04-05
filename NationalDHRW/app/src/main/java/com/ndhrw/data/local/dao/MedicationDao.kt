package com.ndhrw.data.local.dao

import androidx.room.*
import com.ndhrw.data.local.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity)

    @Update
    suspend fun updateMedication(medication: MedicationEntity)

    @Delete
    suspend fun deleteMedication(medication: MedicationEntity)

    @Query("SELECT * FROM medications WHERE patientHealthId = :healthId AND isActive = 1 ORDER BY createdAt DESC")
    fun getActiveMedications(healthId: String): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE patientHealthId = :healthId ORDER BY createdAt DESC")
    fun getAllMedications(healthId: String): Flow<List<MedicationEntity>>

    @Query("UPDATE medications SET isActive = 0 WHERE medicationId = :id")
    suspend fun deactivateMedication(id: String)
}
