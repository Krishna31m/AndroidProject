package com.ndhrw.data.local.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val healthId: String,
    val uid: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val dob: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val profilePhotoUrl: String = "",
    val allergies: String = "[]",
    val chronicConditions: String = "[]",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
