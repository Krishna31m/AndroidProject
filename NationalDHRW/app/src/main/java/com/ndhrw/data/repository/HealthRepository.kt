package com.ndhrw.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.ndhrw.data.local.db.NDHRWDatabase
import com.ndhrw.data.local.entity.*
import com.ndhrw.data.remote.model.*
import com.ndhrw.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthRepository @Inject constructor(
    private val database: NDHRWDatabase,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    private val currentUid get() = auth.currentUser?.uid ?: ""

    // ─── Profile ──────────────────────────────────────────────────────────────
    suspend fun saveProfile(profile: HealthProfileEntity): Resource<Unit> {
        return try {
            database.healthProfileDao().insertProfile(profile)
            val firebaseProfile = profile.toFirebase()
            firestore.collection("health_profiles")
                .document(profile.healthId)
                .set(firebaseProfile)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to save profile")
        }
    }

    suspend fun getProfile(): Resource<HealthProfileEntity> {
        return try {
            val localProfile = database.healthProfileDao().getProfileByUid(currentUid)
            if (localProfile != null) return Resource.Success(localProfile)

            val snapshot = firestore.collection("health_profiles")
                .whereEqualTo("uid", currentUid)
                .get().await()
            if (!snapshot.isEmpty) {
                val firebaseProfile = snapshot.documents[0].toObject(FirebaseHealthProfile::class.java)
                val entity = firebaseProfile?.toEntity()
                if (entity != null) {
                    database.healthProfileDao().insertProfile(entity)
                    Resource.Success(entity)
                } else Resource.Error("Profile not found")
            } else Resource.Error("Profile not found")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get profile")
        }
    }

    fun getProfileFlow(): Flow<HealthProfileEntity?> =
        database.healthProfileDao().getProfileFlow(currentUid)

    suspend fun updateProfile(profile: HealthProfileEntity): Resource<Unit> {
        return try {
            database.healthProfileDao().updateProfile(profile.copy(updatedAt = System.currentTimeMillis()))
            firestore.collection("health_profiles").document(profile.healthId)
                .set(profile.toFirebase()).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Update failed")
        }
    }

    // ─── Health Records ───────────────────────────────────────────────────────
    fun getAllRecords(healthId: String): Flow<List<HealthRecordEntity>> =
        database.healthRecordDao().getAllRecords(healthId)

    fun getRecordsByType(healthId: String, type: String): Flow<List<HealthRecordEntity>> =
        database.healthRecordDao().getRecordsByType(healthId, type)

    fun getRecentRecords(healthId: String): Flow<List<HealthRecordEntity>> =
        database.healthRecordDao().getRecentRecords(healthId)

    suspend fun saveRecord(record: HealthRecordEntity, documentUri: Uri? = null): Resource<HealthRecordEntity> {
        return try {
            var updatedRecord = record
            if (documentUri != null) {
                val storageRef = storage.reference
                    .child("records/${record.patientHealthId}/${record.recordId}")
                val uploadTask = storageRef.putFile(documentUri).await()
                val downloadUrl = storageRef.downloadUrl.await().toString()
                updatedRecord = record.copy(documentUrl = downloadUrl, isSynced = true)
            }
            database.healthRecordDao().insertRecord(updatedRecord)
            firestore.collection("health_records").document(record.recordId)
                .set(updatedRecord.toFirebase()).await()
            Resource.Success(updatedRecord)
        } catch (e: Exception) {
            database.healthRecordDao().insertRecord(record)
            Resource.Success(record)
        }
    }

    suspend fun deleteRecord(record: HealthRecordEntity): Resource<Unit> {
        return try {
            database.healthRecordDao().deleteRecord(record)
            firestore.collection("health_records").document(record.recordId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Delete failed")
        }
    }

    suspend fun syncRecordsFromFirebase(healthId: String): Resource<Unit> {
        return try {
            val snapshot = firestore.collection("health_records")
                .whereEqualTo("patientHealthId", healthId)
                .get().await()
            val records = snapshot.documents.mapNotNull {
                it.toObject(FirebaseHealthRecord::class.java)?.toEntity()
            }
            database.healthRecordDao().insertRecords(records)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Sync failed")
        }
    }

    // ─── Vitals ───────────────────────────────────────────────────────────────
    fun getAllVitals(healthId: String): Flow<List<VitalEntity>> =
        database.vitalDao().getAllVitals(healthId)

    fun getVitalsByType(healthId: String, type: String): Flow<List<VitalEntity>> =
        database.vitalDao().getVitalsByType(healthId, type)

    suspend fun saveVital(vital: VitalEntity): Resource<Unit> {
        return try {
            database.vitalDao().insertVital(vital)
            firestore.collection("vitals").document(vital.vitalId).set(vital).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            database.vitalDao().insertVital(vital)
            Resource.Success(Unit)
        }
    }

    // ─── Medications ──────────────────────────────────────────────────────────
    fun getActiveMedications(healthId: String): Flow<List<MedicationEntity>> =
        database.medicationDao().getActiveMedications(healthId)

    fun getAllMedications(healthId: String): Flow<List<MedicationEntity>> =
        database.medicationDao().getAllMedications(healthId)

    suspend fun saveMedication(medication: MedicationEntity): Resource<Unit> {
        return try {
            database.medicationDao().insertMedication(medication)
            firestore.collection("medications").document(medication.medicationId).set(medication).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            database.medicationDao().insertMedication(medication)
            Resource.Success(Unit)
        }
    }

    suspend fun deactivateMedication(medicationId: String): Resource<Unit> {
        return try {
            database.medicationDao().deactivateMedication(medicationId)
            firestore.collection("medications").document(medicationId)
                .update("isActive", false).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to deactivate")
        }
    }

    // ─── Consent ──────────────────────────────────────────────────────────────
    fun getAllConsents(healthId: String): Flow<List<ConsentLogEntity>> =
        database.consentDao().getAllConsents(healthId)

    suspend fun grantConsent(consent: ConsentLogEntity): Resource<Unit> {
        return try {
            database.consentDao().insertConsent(consent)
            firestore.collection("consents").document(consent.consentId).set(consent).await()
            // Store QR token for lookup
            firestore.collection("qr_tokens").document(consent.qrToken)
                .set(mapOf(
                    "consentId" to consent.consentId,
                    "patientHealthId" to consent.patientHealthId,
                    "expiresAt" to consent.expiresAt,
                    "isActive" to true
                )).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to grant consent")
        }
    }

    suspend fun revokeConsent(consentId: String): Resource<Unit> {
        return try {
            val now = System.currentTimeMillis()
            database.consentDao().revokeConsent(consentId, now)
            firestore.collection("consents").document(consentId)
                .update("isActive", false, "revokedAt", now).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to revoke")
        }
    }

    // ─── Vaccinations ─────────────────────────────────────────────────────────
    fun getAllVaccinations(healthId: String): Flow<List<VaccinationEntity>> =
        database.vaccinationDao().getAllVaccinations(healthId)

    suspend fun saveVaccination(vaccination: VaccinationEntity): Resource<Unit> {
        return try {
            database.vaccinationDao().insertVaccination(vaccination)
            firestore.collection("vaccinations").document(vaccination.vaccinationId).set(vaccination).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            database.vaccinationDao().insertVaccination(vaccination)
            Resource.Success(Unit)
        }
    }

    // ─── Doctor lookup via QR ─────────────────────────────────────────────────
    suspend fun getPatientByQRToken(token: String): Resource<HealthProfileEntity> {
        return try {
            val tokenDoc = firestore.collection("qr_tokens").document(token).get().await()
            if (!tokenDoc.exists()) return Resource.Error("Invalid QR code")
            val expiresAt = tokenDoc.getLong("expiresAt") ?: 0L
            if (System.currentTimeMillis() > expiresAt) return Resource.Error("QR code expired")
            val isActive = tokenDoc.getBoolean("isActive") ?: false
            if (!isActive) return Resource.Error("QR code has been revoked")
            val patientHealthId = tokenDoc.getString("patientHealthId") ?: return Resource.Error("Invalid token")
            val profileDoc = firestore.collection("health_profiles").document(patientHealthId).get().await()
            val profile = profileDoc.toObject(FirebaseHealthProfile::class.java)?.toEntity()
                ?: return Resource.Error("Patient not found")
            Resource.Success(profile)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "QR lookup failed")
        }
    }

    // ─── Generate Health ID ───────────────────────────────────────────────────
    fun generateHealthId(): String {
        val digits = (10000000000000L..99999999999999L).random()
        return "NDHRW-$digits"
    }
}

// ─── Extension Mappers ────────────────────────────────────────────────────────
fun HealthProfileEntity.toFirebase() = FirebaseHealthProfile(
    healthId = healthId, uid = uid, fullName = fullName, dateOfBirth = dateOfBirth,
    gender = gender, bloodGroup = bloodGroup, phone = phone, email = email,
    address = address, profilePhotoUrl = profilePhotoUrl, allergies = allergies,
    chronicConditions = chronicConditions, emergencyContactName = emergencyContactName,
    emergencyContactPhone = emergencyContactPhone, emergencyContactRelation = emergencyContactRelation,
    height = height, weight = weight
)

fun FirebaseHealthProfile.toEntity() = HealthProfileEntity(
    healthId = healthId, uid = uid, fullName = fullName, dateOfBirth = dateOfBirth,
    gender = gender, bloodGroup = bloodGroup, phone = phone, email = email,
    address = address, profilePhotoUrl = profilePhotoUrl, allergies = allergies,
    chronicConditions = chronicConditions, emergencyContactName = emergencyContactName,
    emergencyContactPhone = emergencyContactPhone, emergencyContactRelation = emergencyContactRelation,
    height = height, weight = weight
)

fun HealthRecordEntity.toFirebase() = FirebaseHealthRecord(
    recordId = recordId, patientHealthId = patientHealthId, recordType = recordType,
    title = title, description = description, issuedBy = issuedBy,
    issuedByHospital = issuedByHospital, issuedDate = issuedDate,
    documentUrl = documentUrl, documentHash = documentHash, tags = tags
)

fun FirebaseHealthRecord.toEntity() = HealthRecordEntity(
    recordId = recordId, patientHealthId = patientHealthId, recordType = recordType,
    title = title, description = description, issuedBy = issuedBy,
    issuedByHospital = issuedByHospital, issuedDate = issuedDate,
    documentUrl = documentUrl, documentHash = documentHash, tags = tags, isSynced = true
)
