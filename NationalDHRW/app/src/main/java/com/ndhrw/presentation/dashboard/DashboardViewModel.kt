package com.ndhrw.presentation.dashboard

import androidx.lifecycle.*
import com.ndhrw.data.local.dao.*
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userDao: UserDao,
    private val recordDao: HealthRecordDao,
    private val vitalDao: VitalDao,
    private val medDao: MedicationDao,
    private val sessionManager: SessionManager
) : ViewModel() {
    val user = userDao.getUserLive(sessionManager.uid)
    val allRecords = recordDao.getAllRecords(sessionManager.healthId).asLiveData()
    val activeMeds = medDao.getActiveMedications(sessionManager.healthId).asLiveData()
    val recentVitals = vitalDao.getAllVitals(sessionManager.healthId).asLiveData()
}
