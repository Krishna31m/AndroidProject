package com.krishna.varunaapp.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val causes: String,
    val symptoms: String,
    val prevention: String,
    val severity: String,
    val keywords: String
)

