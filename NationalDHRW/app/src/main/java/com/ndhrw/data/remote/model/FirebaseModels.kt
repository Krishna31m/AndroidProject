package com.ndhrw.data.remote.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// ─── Firebase Firestore Models ────────────────────────────────────────────────

data class FirebaseHealthProfile(
    @DocumentId val healthId: String = "",
    val uid: String = "",
    val fullName: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val profilePhotoUrl: String = "",
    val allergies: List<String> = emptyList(),
    val chronicConditions: List<String> = emptyList(),
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val emergencyContactRelation: String = "",
    val height: String = "",
    val weight: String = "",
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null
)

data class FirebaseHealthRecord(
    @DocumentId val recordId: String = "",
    val patientHealthId: String = "",
    val recordType: String = "",
    val title: String = "",
    val description: String = "",
    val issuedBy: String = "",
    val issuedByHospital: String = "",
    val issuedDate: Long = 0L,
    val documentUrl: String = "",
    val documentHash: String = "",
    val tags: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Date? = null
)

data class FirebaseConsent(
    @DocumentId val consentId: String = "",
    val patientHealthId: String = "",
    val accessorId: String = "",
    val accessorName: String = "",
    val accessorType: String = "",
    val recordScope: List<String> = emptyList(),
    val purpose: String = "",
    val grantedAt: Long = 0L,
    val expiresAt: Long = 0L,
    val revokedAt: Long = 0L,
    val isActive: Boolean = true,
    val qrToken: String = ""
)

data class FirebaseVital(
    @DocumentId val vitalId: String = "",
    val patientHealthId: String = "",
    val vitalType: String = "",
    val value: Float = 0f,
    val value2: Float = 0f,
    val unit: String = "",
    val notes: String = "",
    val recordedAt: Long = 0L
)

data class FirebaseMedication(
    @DocumentId val medicationId: String = "",
    val patientHealthId: String = "",
    val prescriptionId: String = "",
    val drugName: String = "",
    val dosage: String = "",
    val frequency: String = "",
    val timing: List<String> = emptyList(),
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val instructions: String = "",
    val prescribedBy: String = "",
    val isActive: Boolean = true
)

data class FirebaseDoctor(
    @DocumentId val doctorId: String = "",
    val uid: String = "",
    val fullName: String = "",
    val specialty: String = "",
    val registrationNumber: String = "",
    val hospital: String = "",
    val phone: String = "",
    val email: String = "",
    val isVerified: Boolean = false,
    @ServerTimestamp val createdAt: Date? = null
)

data class QRAccessToken(
    val token: String = "",
    val patientHealthId: String = "",
    val grantedBy: String = "",
    val recordScope: List<String> = emptyList(),
    val expiresAt: Long = 0L,
    val isUsed: Boolean = false
)
