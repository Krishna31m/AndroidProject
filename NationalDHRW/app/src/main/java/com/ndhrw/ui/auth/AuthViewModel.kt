package com.ndhrw.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.ndhrw.data.local.entity.HealthProfileEntity
import com.ndhrw.data.repository.HealthRepository
import com.ndhrw.utils.Resource
import com.ndhrw.utils.SecurityUtils
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val repository: HealthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _authState = MutableLiveData<Resource<String>>()
    val authState: LiveData<Resource<String>> = _authState

    private val _profileState = MutableLiveData<Resource<Unit>>()
    val profileState: LiveData<Resource<Unit>> = _profileState

    private val _userRole = MutableLiveData<String>()
    val userRole: LiveData<String> = _userRole

    var verificationId: String = ""

    fun sendOtp(phoneNumber: String, activity: android.app.Activity) {
        _authState.value = Resource.Loading
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    signInWithCredential(credential)
                }

                override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                    _authState.value = Resource.Error(e.message ?: "OTP failed")
                }

                override fun onCodeSent(verId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    verificationId = verId
                    _authState.value = Resource.Success("OTP_SENT")
                }
            }).build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyOtp(otp: String) {
        if (verificationId.isEmpty()) {
            _authState.value = Resource.Error("Session expired. Request OTP again.")
            return
        }
        _authState.value = Resource.Loading
        val credential = PhoneAuthProvider.getCredential(verificationId, otp)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        viewModelScope.launch {
            try {
                auth.signInWithCredential(credential).await()
                val uid = auth.currentUser?.uid ?: return@launch
                val snapshot = firestore.collection("health_profiles")
                    .whereEqualTo("uid", uid).get().await()
                if (snapshot.isEmpty) {
                    _authState.value = Resource.Success("NEW_USER")
                } else {
                    val role = snapshot.documents[0].getString("role") ?: "PATIENT"
                    updateSession(uid, role, snapshot.documents[0].getString("fullName") ?: "")
                    _authState.value = Resource.Success("EXISTING_USER_$role")
                }
            } catch (e: Exception) {
                _authState.value = Resource.Error(e.message ?: "Sign in failed")
            }
        }
    }

    fun createPatientProfile(
        email: String, pass: String, fullName: String, dob: String, gender: String, 
        bloodGroup: String, address: String, emergencyName: String,
        emergencyPhone: String, emergencyRelation: String
    ) {
        viewModelScope.launch {
            _profileState.value = Resource.Loading
            try {
                val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
                val uid = authResult.user?.uid ?: throw Exception("Auth failed")
                val healthId = SecurityUtils.generateHealthId()
                val profile = HealthProfileEntity(
                    healthId = healthId, uid = uid, fullName = fullName,
                    dateOfBirth = dob, gender = gender, bloodGroup = bloodGroup,
                    phone = "", email = email, address = address,
                    emergencyContactName = emergencyName, emergencyContactPhone = emergencyPhone,
                    emergencyContactRelation = emergencyRelation
                )
                when (val result = repository.saveProfile(profile)) {
                    is Resource.Success -> {
                        updateSession(uid, "PATIENT", fullName, healthId)
                        _profileState.value = Resource.Success(Unit)
                    }
                    is Resource.Error -> _profileState.value = Resource.Error(result.message)
                    else -> {}
                }
            } catch (e: Exception) {
                _profileState.value = Resource.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun createDoctorProfile(
        fullName: String, specialty: String, regNumber: String, hospital: String, email: String, pass: String
    ) {
        viewModelScope.launch {
            _profileState.value = Resource.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email, pass).await()
                val uid = result.user?.uid ?: throw Exception("Auth creation failed")
                
                val doctorData = mapOf(
                    "uid" to uid, "fullName" to fullName, "specialty" to specialty,
                    "registrationNumber" to regNumber, "hospital" to hospital,
                    "email" to email, "isVerified" to false,
                    "role" to "DOCTOR", "createdAt" to System.currentTimeMillis()
                )
                firestore.collection("doctors").document(uid).set(doctorData).await()
                firestore.collection("health_profiles").document(uid)
                    .set(mapOf("uid" to uid, "role" to "DOCTOR", "fullName" to fullName)).await()
                
                updateSession(uid, "DOCTOR", fullName)
                _profileState.value = Resource.Success(Unit)
            } catch (e: Exception) {
                _profileState.value = Resource.Error(e.message ?: "Failed to create doctor profile")
            }
        }
    }

    private fun updateSession(uid: String, role: String, name: String, healthId: String = "") {
        sessionManager.uid = uid
        sessionManager.userName = name
        sessionManager.userRole = role
        sessionManager.healthId = healthId
        sessionManager.isLoggedIn = true
        sessionManager.isProfileComplete = true
    }

    fun isUserLoggedIn() = auth.currentUser != null

    fun signOut() {
        auth.signOut()
        sessionManager.isLoggedIn = false
    }
}
