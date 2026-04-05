package com.ndhrw.ui.emergency

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.ndhrw.data.local.entity.HealthProfileEntity
import com.ndhrw.data.repository.HealthRepository
import com.ndhrw.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmergencyViewModel @Inject constructor(
    private val repository: HealthRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _emergencyState = MutableLiveData<Resource<HealthProfileEntity>>()
    val emergencyState: LiveData<Resource<HealthProfileEntity>> = _emergencyState

    fun loadEmergencyData() {
        _emergencyState.value = Resource.Loading
        viewModelScope.launch {
            _emergencyState.value = repository.getProfile()
        }
    }
}
