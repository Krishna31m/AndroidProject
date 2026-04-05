package com.ndhrw.presentation.vitals
import androidx.lifecycle.*
import com.ndhrw.data.local.dao.VitalDao
import com.ndhrw.data.local.entity.VitalEntity
import com.ndhrw.data.repository.FirebaseRepository
import com.ndhrw.utils.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VitalsViewModel @Inject constructor(
    private val vitalDao: VitalDao,
    private val firebaseRepo: FirebaseRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    val allVitals = vitalDao.getAllVitals(sessionManager.healthId).asLiveData()
    val bpVitals = vitalDao.getVitalsByType(sessionManager.healthId, "BP").asLiveData()
    val sugarVitals = vitalDao.getVitalsByType(sessionManager.healthId, "BLOOD_SUGAR").asLiveData()
    val spo2Vitals = vitalDao.getVitalsByType(sessionManager.healthId, "SPO2").asLiveData()

    private val _saveState = MutableLiveData<Resource<Unit>>()
    val saveState: LiveData<Resource<Unit>> = _saveState

    fun addVital(type: String, value: Float, value2: Float = 0f, unit: String, note: String) {
        _saveState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val vital = VitalEntity(
                    vitalId = generateUUID(), patientHealthId = sessionManager.healthId,
                    vitalType = type, value = value, value2 = value2, unit = unit, notes = note
                )
                vitalDao.insertVital(vital)
                firebaseRepo.saveVital(sessionManager.healthId, vital)
                _saveState.value = Resource.Success(Unit)
            } catch (e: Exception) {
                _saveState.value = Resource.Error(e.message ?: "Failed to save vital", e)
            }
        }
    }
}
