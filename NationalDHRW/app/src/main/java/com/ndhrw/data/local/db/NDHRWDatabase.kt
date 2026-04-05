package com.ndhrw.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ndhrw.data.local.Converters
import com.ndhrw.data.local.dao.*
import com.ndhrw.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        HealthProfileEntity::class,
        HealthRecordEntity::class,
        VitalEntity::class,
        MedicationEntity::class,
        ConsentLogEntity::class,
        VaccinationEntity::class,
        AppointmentEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NDHRWDatabase : RoomDatabase() {
    abstract fun healthProfileDao(): HealthProfileDao
    abstract fun healthRecordDao(): HealthRecordDao
    abstract fun vitalDao(): VitalDao
    abstract fun medicationDao(): MedicationDao
    abstract fun consentDao(): ConsentDao
    abstract fun vaccinationDao(): VaccinationDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: NDHRWDatabase? = null

        fun getInstance(context: Context): NDHRWDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NDHRWDatabase::class.java,
                    "ndhrw_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
