package com.ndhrw.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.ndhrw.data.local.entity.HealthProfileEntity
import com.ndhrw.data.local.entity.HealthRecordEntity
import com.ndhrw.data.local.entity.MedicationEntity
import com.ndhrw.data.local.entity.VitalEntity
import com.ndhrw.data.repository.HealthRepository
import com.ndhrw.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HealthRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _profileState = MutableLiveData<Resource<HealthProfileEntity>>()
    val profileState: LiveData<Resource<HealthProfileEntity>> = _profileState

    private val _syncState = MutableLiveData<Resource<Unit>>()
    val syncState: LiveData<Resource<Unit>> = _syncState

    var healthId: String = ""
        private set

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = Resource.Loading
            val result = repository.getProfile()
            if (result is Resource.Success) {
                healthId = result.data.healthId
            }
            _profileState.value = result
        }
    }

    fun getProfileFlow() = repository.getProfileFlow().asLiveData()

    fun getRecentRecords(healthId: String) =
        repository.getRecentRecords(healthId).asLiveData()

    fun getActiveMedications(healthId: String) =
        repository.getActiveMedications(healthId).asLiveData()

    fun syncData() {
        viewModelScope.launch {
            _syncState.value = Resource.Loading
            _syncState.value = repository.syncRecordsFromFirebase(healthId)
        }
    }

    fun getCurrentUserUid() = auth.currentUser?.uid
}
