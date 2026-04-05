package com.ndhrw.data.local.dao

import androidx.room.*
import com.ndhrw.data.local.entity.ConsentLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsent(consent: ConsentLogEntity)

    @Update
    suspend fun updateConsent(consent: ConsentLogEntity)

    @Query("SELECT * FROM consent_logs WHERE patientHealthId = :healthId ORDER BY grantedAt DESC")
    fun getAllConsents(healthId: String): Flow<List<ConsentLogEntity>>

    @Query("SELECT * FROM consent_logs WHERE patientHealthId = :healthId AND isActive = 1 ORDER BY grantedAt DESC")
    fun getActiveConsents(healthId: String): Flow<List<ConsentLogEntity>>

    @Query("UPDATE consent_logs SET revokedAt = :revokedAt, isActive = 0 WHERE consentId = :id")
    suspend fun revokeConsent(id: String, revokedAt: Long)

    @Query("SELECT * FROM consent_logs WHERE qrToken = :token AND isActive = 1 LIMIT 1")
    suspend fun getConsentByToken(token: String): ConsentLogEntity?
}
