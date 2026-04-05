package com.ndhrw
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.ndhrw.utils.Constants
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NDHRWApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        val firebaseAppCheck = FirebaseAppCheck.getInstance()
        if (BuildConfig.DEBUG) {
            firebaseAppCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } else {
            firebaseAppCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        }
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            listOf(
                NotificationChannel(Constants.CHANNEL_MEDICATIONS, "Medication Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Reminds you to take your medicines"
                },
                NotificationChannel(Constants.CHANNEL_RECORDS, "Health Records", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Notifications about new health records"
                },
                NotificationChannel(Constants.CHANNEL_GENERAL, "General", NotificationManager.IMPORTANCE_LOW)
            ).forEach { manager.createNotificationChannel(it) }
        }
    }
}
