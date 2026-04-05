package com.ndhrw.utils

object Constants {
    const val FIRESTORE_USERS = "users"
    const val FIRESTORE_RECORDS = "health_records"
    const val FIRESTORE_VITALS = "vitals"
    const val FIRESTORE_MEDICATIONS = "medications"
    const val FIRESTORE_CONSENTS = "consents"

    const val STORAGE_RECORDS = "health_records"
    const val STORAGE_PROFILES = "profile_photos"

    const val QR_EXPIRY_30_MIN = 30 * 60 * 1000L
    const val QR_EXPIRY_1_HOUR = 60 * 60 * 1000L
    const val QR_EXPIRY_2_HOURS = 2 * 60 * 60 * 1000L
    const val QR_EXPIRY_24_HOURS = 24 * 60 * 60 * 1000L

    const val CHANNEL_MEDICATIONS = "medications_channel"
    const val CHANNEL_HEALTH = "health_channel"
    const val CHANNEL_RECORDS = "records_channel"
    const val CHANNEL_GENERAL = "general_channel"

    // Record Types
    const val RECORD_PRESCRIPTION = "PRESCRIPTION"
    const val RECORD_LAB_REPORT = "LAB_REPORT"
    const val RECORD_SCAN = "SCAN"
    const val RECORD_VACCINATION = "VACCINATION"
    const val RECORD_DISCHARGE = "DISCHARGE"
    const val RECORD_OTHER = "OTHER"

    const val PERM_CAMERA = android.Manifest.permission.CAMERA
    const val PERM_READ_STORAGE = android.Manifest.permission.READ_EXTERNAL_STORAGE
    const val PERM_READ_MEDIA = android.Manifest.permission.READ_MEDIA_IMAGES
}
