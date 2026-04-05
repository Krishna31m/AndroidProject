package com.ndhrw.presentation.auth.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.ndhrw.data.local.entity.HealthProfileEntity
import com.ndhrw.data.repository.HealthRepository
import com.ndhrw.utils.Resource
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val healthRepository: HealthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _registerState = MutableLiveData<Resource<Unit>>()
    val registerState: LiveData<Resource<Unit>> = _registerState

    fun registerWithEmail(email: String, pass: String, name: String, dob: String, gender: String, bloodGroup: String, address: String) {
        _registerState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, pass).await()
                val uid = result.user?.uid ?: throw Exception("Registration failed")
                
                val healthId = healthRepository.generateHealthId()
                
                // Create the Health Profile entity
                val profile = HealthProfileEntity(
                    healthId = healthId,
                    uid = uid,
                    fullName = name,
                    dateOfBirth = dob,
                    gender = gender,
                    bloodGroup = bloodGroup,
                    phone = "", // Can be updated later
                    email = email,
                    address = address
                )
                
                // Save profile using HealthRepository (saves to both Room and Firestore/health_profiles)
                val saveResult = healthRepository.saveProfile(profile)
                
                if (saveResult is Resource.Success) {
                    sessionManager.uid = uid
                    sessionManager.healthId = healthId
                    sessionManager.userName = name
                    sessionManager.isProfileComplete = true
                    sessionManager.isLoggedIn = true
                    _registerState.value = Resource.Success(Unit)
                } else if (saveResult is Resource.Error) {
                    _registerState.value = Resource.Error(saveResult.message)
                }
            } catch (e: Exception) {
                _registerState.value = Resource.Error(e.message ?: "Registration failed")
            }
        }
    }
}
