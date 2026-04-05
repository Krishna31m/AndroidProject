package com.ndhrw.presentation.qr

import androidx.lifecycle.*
import com.ndhrw.data.local.dao.ConsentDao
import com.ndhrw.data.local.entity.ConsentLogEntity
import com.ndhrw.data.repository.FirebaseRepository
import com.ndhrw.utils.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QRViewModel @Inject constructor(
    private val consentDao: ConsentDao,
    private val firebaseRepo: FirebaseRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _qrState = MutableLiveData<Resource<String>>()
    val qrState: LiveData<Resource<String>> = _qrState

    val activeConsents = consentDao.getActiveConsents(sessionManager.healthId).asLiveData()

    fun generateQR(expiryMinutes: Int, scope: String = "ALL") {
        _qrState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val token = generateUUID()
                val expiresAt = System.currentTimeMillis() + (expiryMinutes * 60 * 1000L)
                val consent = ConsentLogEntity(
                    consentId = generateUUID(),
                    patientHealthId = sessionManager.healthId,
                    accessorId = "",
                    accessorName = "Pending",
                    accessorType = "QR_SCAN",
                    recordScope = listOf(scope),
                    qrToken = token,
                    expiresAt = expiresAt
                )
                consentDao.insertConsent(consent)
                firebaseRepo.saveConsent(sessionManager.healthId, consent)
                
                // QR content = JSON with token + healthId
                val qrContent = """{"token":"$token","healthId":"${sessionManager.healthId}","exp":$expiresAt}"""
                _qrState.value = Resource.Success(qrContent)
            } catch (e: Exception) {
                _qrState.value = Resource.Error(e.message ?: "QR generation failed", e)
            }
        }
    }

    fun revokeConsent(consentId: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            consentDao.revokeConsent(consentId, now)
            firebaseRepo.revokeConsent(sessionManager.healthId, consentId)
        }
    }
}
