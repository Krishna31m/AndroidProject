package com.ndhrw.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.ndhrw.data.local.entity.*
import com.ndhrw.utils.Constants
import com.ndhrw.utils.Resource
import kotlinx.coroutines.tasks.await
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    suspend fun saveUserToFirestore(user: UserEntity): Resource<Unit> = try {
        firestore.collection(Constants.FIRESTORE_USERS).document(user.uid).set(user, SetOptions.merge()).await()
        Resource.Success(Unit)
    } catch (e: Exception) { Resource.Error(e.message ?: "Failed to save user", e) }

    suspend fun getUserFromFirestore(uid: String): Resource<Map<String, Any>?> = try {
        val doc = firestore.collection(Constants.FIRESTORE_USERS).document(uid).get().await()
        Resource.Success(if (doc.exists()) doc.data else null)
    } catch (e: Exception) { Resource.Error(e.message ?: "Failed to fetch user", e) }

    suspend fun saveRecordToFirestore(record: HealthRecordEntity): Resource<String> = try {
        val docRef = firestore.collection(Constants.FIRESTORE_USERS)
            .document(record.patientHealthId)
            .collection(Constants.FIRESTORE_RECORDS)
            .document(record.recordId)
        docRef.set(record, SetOptions.merge()).await()
        Resource.Success(record.recordId)
    } catch (e: Exception) { Resource.Error(e.message ?: "Failed to save record", e) }

    suspend fun getRecordsFromFirestore(healthId: String): Resource<List<Map<String, Any>>> = try {
        val snap = firestore.collection(Constants.FIRESTORE_USERS)
            .document(healthId)
            .collection(Constants.FIRESTORE_RECORDS)
            .get().await()
        Resource.Success(snap.documents.mapNotNull { it.data })
    } catch (e: Exception) { Resource.Error(e.message ?: "Failed to fetch records", e) }

    suspend fun uploadFile(localPath: String, remotePath: String): Resource<String> = try {
        val file = File(localPath)
        val ref = storage.reference.child(remotePath)
        ref.putFile(android.net.Uri.fromFile(file)).await()
        val url = ref.downloadUrl.await().toString()
        Resource.Success(url)
    } catch (e: Exception) { Resource.Error(e.message ?: "Upload failed", e) }

    suspend fun deleteRecord(healthId: String, recordId: String): Resource<Unit> = try {
        firestore.collection(Constants.FIRESTORE_USERS)
            .document(healthId)
            .collection(Constants.FIRESTORE_RECORDS)
            .document(recordId).delete().await()
        Resource.Success(Unit)
    } catch (e: Exception) { Resource.Error(e.message ?: "Delete failed", e) }

    suspend fun saveVital(healthId: String, vital: VitalEntity): Resource<Unit> = try {
        firestore.collection(Constants.FIRESTORE_USERS)
            .document(healthId)
            .collection(Constants.FIRESTORE_VITALS)
            .document(vital.vitalId).set(vital).await()
        Resource.Success(Unit)
    } catch (e: Exception) { Resource.Error(e.message ?: "Failed", e) }

    suspend fun saveConsent(healthId: String, consent: ConsentLogEntity): Resource<Unit> = try {
        firestore.collection(Constants.FIRESTORE_USERS)
            .document(healthId)
            .collection(Constants.FIRESTORE_CONSENTS)
            .document(consent.consentId).set(consent).await()
        Resource.Success(Unit)
    } catch (e: Exception) { Resource.Error(e.message ?: "Failed", e) }

    suspend fun revokeConsent(healthId: String, consentId: String): Resource<Unit> = try {
        firestore.collection(Constants.FIRESTORE_USERS)
            .document(healthId)
            .collection(Constants.FIRESTORE_CONSENTS)
            .document(consentId)
            .update(mapOf("isActive" to false, "revokedAt" to System.currentTimeMillis())).await()
        Resource.Success(Unit)
    } catch (e: Exception) { Resource.Error(e.message ?: "Failed", e) }
}
