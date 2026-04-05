package com.ndhrw.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.ndhrw.data.local.Converters

// ─── Health Profile ───────────────────────────────────────────────────────────
@Entity(tableName = "health_profiles")
@TypeConverters(Converters::class)
data class HealthProfileEntity(
    @PrimaryKey val healthId: String,
    val uid: String,
    val fullName: String,
    val dateOfBirth: String,
    val gender: String,
    val bloodGroup: String,
    val phone: String,
    val email: String,
    val address: String,
    val profilePhotoUrl: String = "",
    val allergies: List<String> = emptyList(),
    val chronicConditions: List<String> = emptyList(),
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val emergencyContactRelation: String = "",
    val height: String = "",
    val weight: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// ─── Health Record ────────────────────────────────────────────────────────────
@Entity(tableName = "health_records")
@TypeConverters(Converters::class)
data class HealthRecordEntity(
    @PrimaryKey val recordId: String,
    val patientHealthId: String,
    val recordType: String,        // PRESCRIPTION, LAB_REPORT, DISCHARGE, VACCINATION, SCAN, OTHER
    val title: String,
    val description: String = "",
    val issuedBy: String = "",
    val issuedByHospital: String = "",
    val issuedDate: Long,
    val documentUrl: String = "",
    val documentLocalPath: String = "",
    val documentHash: String = "",
    val tags: List<String> = emptyList(),
    val isSynced: Boolean = false,
    val isShared: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Vital Record ─────────────────────────────────────────────────────────────
@Entity(tableName = "vitals")
data class VitalEntity(
    @PrimaryKey val vitalId: String,
    val patientHealthId: String,
    val vitalType: String,         // BP_SYSTOLIC, BP_DIASTOLIC, SUGAR, SPO2, WEIGHT, TEMP, HEART_RATE
    val value: Float,
    val value2: Float = 0f,        // Added for dual values like BP (Systolic/Diastolic)
    val unit: String,
    val notes: String = "",
    val recordedAt: Long = System.currentTimeMillis(),
    val source: String = "MANUAL"  // MANUAL, DEVICE
)

// ─── Medication ───────────────────────────────────────────────────────────────
@Entity(tableName = "medications")
@TypeConverters(Converters::class)
data class MedicationEntity(
    @PrimaryKey val medicationId: String,
    val patientHealthId: String,
    val prescriptionId: String = "",
    val drugName: String,
    val dosage: String,
    val frequency: String,         // ONCE_DAILY, TWICE_DAILY, THREE_TIMES, AS_NEEDED
    val timing: List<String> = emptyList(), // ["08:00", "20:00"]
    val startDate: Long,
    val endDate: Long = 0L,
    val instructions: String = "",
    val prescribedBy: String = "",
    val isActive: Boolean = true,
    val reminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Consent Log ──────────────────────────────────────────────────────────────
@Entity(tableName = "consent_logs")
@TypeConverters(Converters::class)
data class ConsentLogEntity(
    @PrimaryKey val consentId: String,
    val patientHealthId: String,
    val accessorId: String,
    val accessorName: String,
    val accessorType: String,      // DOCTOR, LAB, HOSPITAL, EMERGENCY
    val recordScope: List<String> = emptyList(), // record IDs or types shared
    val purpose: String = "",
    val grantedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long,
    val revokedAt: Long = 0L,
    val isActive: Boolean = true,
    val qrToken: String = ""
)

// ─── Vaccination ──────────────────────────────────────────────────────────────
@Entity(tableName = "vaccinations")
data class VaccinationEntity(
    @PrimaryKey val vaccinationId: String,
    val patientHealthId: String,
    val vaccineName: String,
    val dose: String,
    val administeredDate: Long,
    val administeredAt: String = "",
    val nextDueDate: Long = 0L,
    val batchNumber: String = "",
    val documentUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Appointment ──────────────────────────────────────────────────────────────
@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey val appointmentId: String,
    val patientHealthId: String,
    val doctorName: String,
    val specialty: String,
    val hospitalName: String,
    val appointmentDate: Long,
    val notes: String = "",
    val status: String = "UPCOMING", // UPCOMING, COMPLETED, CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)
