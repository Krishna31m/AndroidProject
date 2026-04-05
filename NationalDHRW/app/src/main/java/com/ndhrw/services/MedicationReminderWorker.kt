package com.ndhrw.services

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.ndhrw.R
import com.ndhrw.ui.MainActivity
import com.ndhrw.utils.Constants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class MedicationReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val medicationName = inputData.getString(KEY_MED_NAME) ?: return Result.failure()
        val dosage = inputData.getString(KEY_DOSAGE) ?: ""
        showMedicationNotification(medicationName, dosage)
        return Result.success()
    }

    private fun showMedicationNotification(name: String, dosage: String) {
        val intent = Intent(applicationContext, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            applicationContext, Constants.CHANNEL_MEDICATIONS
        )
            .setSmallIcon(R.drawable.ic_medication)
            .setContentTitle("💊 Medication Reminder")
            .setContentText("Time to take $name${if (dosage.isNotEmpty()) " - $dosage" else ""}")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Time to take your medication: $name $dosage"))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.notify(name.hashCode(), notification)
    }

    companion object {
        const val KEY_MED_NAME = "medication_name"
        const val KEY_DOSAGE = "dosage"
        const val KEY_MED_ID = "medication_id"

        fun scheduleReminder(
            context: Context,
            medicationId: String,
            medicationName: String,
            dosage: String,
            delayMinutes: Long
        ) {
            val data = workDataOf(
                KEY_MED_NAME to medicationName,
                KEY_DOSAGE to dosage,
                KEY_MED_ID to medicationId
            )
            val request = OneTimeWorkRequestBuilder<MedicationReminderWorker>()
                .setInputData(data)
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .addTag("medication_$medicationId")
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }

        fun cancelReminder(context: Context, medicationId: String) {
            WorkManager.getInstance(context).cancelAllWorkByTag("medication_$medicationId")
        }
    }
}
