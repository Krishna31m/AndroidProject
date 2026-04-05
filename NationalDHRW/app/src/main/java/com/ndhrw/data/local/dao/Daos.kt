package com.ndhrw.data.local.dao

import androidx.room.*
import com.ndhrw.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: HealthProfileEntity)

    @Update
    suspend fun updateProfile(profile: HealthProfileEntity)

    @Query("SELECT * FROM health_profiles WHERE healthId = :healthId LIMIT 1")
    suspend fun getProfileById(healthId: String): HealthProfileEntity?

    @Query("SELECT * FROM health_profiles WHERE uid = :uid LIMIT 1")
    suspend fun getProfileByUid(uid: String): HealthProfileEntity?

    @Query("SELECT * FROM health_profiles WHERE uid = :uid LIMIT 1")
    fun getProfileFlow(uid: String): Flow<HealthProfileEntity?>

    @Query("SELECT * FROM health_profiles")
    fun getAllProfiles(): Flow<List<HealthProfileEntity>>

    @Query("DELETE FROM health_profiles WHERE healthId = :healthId")
    suspend fun deleteProfile(healthId: String)
}

@Dao
interface HealthRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HealthRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<HealthRecordEntity>)

    @Update
    suspend fun updateRecord(record: HealthRecordEntity)

    @Delete
    suspend fun deleteRecord(record: HealthRecordEntity)

    @Query("SELECT * FROM health_records WHERE patientHealthId = :healthId ORDER BY issuedDate DESC")
    fun getAllRecords(healthId: String): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE patientHealthId = :healthId AND recordType = :type ORDER BY issuedDate DESC")
    fun getRecordsByType(healthId: String, type: String): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE patientHealthId = :healthId AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR issuedBy LIKE '%' || :query || '%' OR issuedByHospital LIKE '%' || :query || '%') ORDER BY issuedDate DESC")
    fun searchRecords(healthId: String, query: String): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE recordId = :recordId LIMIT 1")
    suspend fun getRecordById(recordId: String): HealthRecordEntity?

    @Query("SELECT COUNT(*) FROM health_records WHERE patientHealthId = :healthId")
    fun getRecordCount(healthId: String): Flow<Int>

    @Query("SELECT * FROM health_records WHERE patientHealthId = :healthId ORDER BY issuedDate DESC LIMIT 5")
    fun getRecentRecords(healthId: String): Flow<List<HealthRecordEntity>>

    @Query("UPDATE health_records SET isSynced = 1, documentUrl = :url WHERE recordId = :recordId")
    suspend fun markSynced(recordId: String, url: String)
}

@Dao
interface VitalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVital(vital: VitalEntity)

    @Query("SELECT * FROM vitals WHERE patientHealthId = :healthId ORDER BY recordedAt DESC")
    fun getAllVitals(healthId: String): Flow<List<VitalEntity>>

    @Query("SELECT * FROM vitals WHERE patientHealthId = :healthId AND vitalType = :type ORDER BY recordedAt DESC")
    fun getVitalsByType(healthId: String, type: String): Flow<List<VitalEntity>>

    @Query("SELECT * FROM vitals WHERE patientHealthId = :healthId ORDER BY recordedAt DESC LIMIT 1")
    fun getLatestVital(healthId: String): Flow<VitalEntity?>
}

@Dao
interface VaccinationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaccination(vaccination: VaccinationEntity)

    @Query("SELECT * FROM vaccinations WHERE patientHealthId = :healthId ORDER BY administeredDate DESC")
    fun getAllVaccinations(healthId: String): Flow<List<VaccinationEntity>>
}

@Dao
interface AppointmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    @Query("SELECT * FROM appointments WHERE patientHealthId = :healthId ORDER BY appointmentDate DESC")
    fun getAllAppointments(healthId: String): Flow<List<AppointmentEntity>>
}
