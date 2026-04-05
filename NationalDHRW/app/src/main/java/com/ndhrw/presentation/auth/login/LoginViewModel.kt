package com.ndhrw.presentation.auth.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ndhrw.data.local.dao.UserDao
import com.ndhrw.data.local.entity.UserEntity
import com.ndhrw.data.repository.FirebaseRepository
import com.ndhrw.utils.Constants
import com.ndhrw.utils.Resource
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userDao: UserDao,
    private val firebaseRepo: FirebaseRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<Unit>>()
    val loginState: LiveData<Resource<Unit>> = _loginState

    fun loginWithEmail(email: String, pass: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, pass).await()
                val user = result.user ?: throw Exception("Login failed")
                fetchAndHandleUserData(user.uid)
                _loginState.value = Resource.Success(Unit)
            } catch (e: Exception) {
                _loginState.value = Resource.Error(e.message ?: "Login failed")
            }
        }
    }

    fun resetPassword(email: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email).await()
                _loginState.value = Resource.Success(Unit)
            } catch (e: Exception) {
                _loginState.value = Resource.Error(e.message ?: "Reset failed")
            }
        }
    }

    private suspend fun fetchAndHandleUserData(uid: String) {
        try {
            // Check health_profiles for role and basic info
            val profileDoc = firestore.collection("health_profiles").document(uid).get().await()
            
            if (profileDoc.exists()) {
                val role = profileDoc.getString("role") ?: "PATIENT"
                val name = profileDoc.getString("fullName") ?: ""
                
                sessionManager.uid = uid
                sessionManager.userRole = role
                sessionManager.userName = name
                sessionManager.isLoggedIn = true
                sessionManager.isProfileComplete = true

                if (role == "PATIENT") {
                    // Fetch full patient details from 'users' collection
                    val userDoc = firestore.collection(Constants.FIRESTORE_USERS).document(uid).get().await()
                    if (userDoc.exists()) {
                        val user = UserEntity(
                            healthId = userDoc.getString("healthId") ?: "",
                            uid = uid,
                            name = userDoc.getString("name") ?: name,
                            phone = userDoc.getString("phone") ?: "",
                            dob = userDoc.getString("dob") ?: "",
                            gender = userDoc.getString("gender") ?: "",
                            bloodGroup = userDoc.getString("bloodGroup") ?: "",
                            address = userDoc.getString("address") ?: ""
                        )
                        userDao.insertUser(user)
                        sessionManager.healthId = user.healthId
                    }
                } else if (role == "DOCTOR") {
                    // Doctor specific session handling
                    sessionManager.healthId = "" // Doctors don't have a patient Health ID
                }
            } else {
                // No profile found, user might need to complete registration
                sessionManager.uid = uid
                sessionManager.isLoggedIn = true
                sessionManager.isProfileComplete = false
            }
        } catch (e: Exception) {
            // Fallback for existing structure or errors
            sessionManager.uid = uid
            sessionManager.isLoggedIn = true
            sessionManager.isProfileComplete = false
        }
    }
}
