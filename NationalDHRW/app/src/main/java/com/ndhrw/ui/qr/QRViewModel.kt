package com.ndhrw.ui.qr

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder
import android.graphics.Bitmap
import com.ndhrw.data.local.entity.ConsentLogEntity
import com.ndhrw.data.local.entity.HealthProfileEntity
import com.ndhrw.data.repository.HealthRepository
import com.ndhrw.utils.Resource
import com.ndhrw.utils.SecurityUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class QRViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    private val _qrState = MutableLiveData<Resource<Bitmap>>()
    val qrState: LiveData<Resource<Bitmap>> = _qrState

    private val _patientState = MutableLiveData<Resource<HealthProfileEntity>>()
    val patientState: LiveData<Resource<HealthProfileEntity>> = _patientState

    private val _consentState = MutableLiveData<Resource<Unit>>()
    val consentState: LiveData<Resource<Unit>> = _consentState

    fun getConsents(healthId: String) = repository.getAllConsents(healthId).asLiveData()

    fun generateQR(
        healthId: String,
        ownerName: String,
        selectedRecordTypes: List<String>,
        expiryDurationMs: Long,
        purpose: String,
        accessorName: String = "Any Doctor"
    ) {
        viewModelScope.launch {
            _qrState.value = Resource.Loading
            try {
                val token = SecurityUtils.generateToken()
                val expiresAt = System.currentTimeMillis() + expiryDurationMs

                val qrContent = buildString {
                    append("NDHRW_QR|")
                    append("TOKEN:$token|")
                    append("ID:$healthId|")
                    append("EXP:$expiresAt")
                }

                val consent = ConsentLogEntity(
                    consentId = UUID.randomUUID().toString(),
                    patientHealthId = healthId,
                    accessorId = "SCAN_ACCESS",
                    accessorName = accessorName,
                    accessorType = "DOCTOR",
                    recordScope = selectedRecordTypes,
                    purpose = purpose,
                    grantedAt = System.currentTimeMillis(),
                    expiresAt = expiresAt,
                    qrToken = token
                )

                when (val result = repository.grantConsent(consent)) {
                    is Resource.Success -> {
                        val multiFormatWriter = MultiFormatWriter()
                        val bitMatrix = multiFormatWriter.encode(
                            qrContent, BarcodeFormat.QR_CODE, 512, 512
                        )
                        val barcodeEncoder = BarcodeEncoder()
                        val bitmap = barcodeEncoder.createBitmap(bitMatrix)
                        _qrState.value = Resource.Success(bitmap)
                    }
                    is Resource.Error -> _qrState.value = Resource.Error(result.message)
                    else -> {}
                }
            } catch (e: Exception) {
                _qrState.value = Resource.Error(e.message ?: "Failed to generate QR")
            }
        }
    }

    fun lookupPatientByQR(qrContent: String) {
        viewModelScope.launch {
            _patientState.value = Resource.Loading
            try {
                if (!qrContent.startsWith("NDHRW_QR|")) {
                    _patientState.value = Resource.Error("Invalid QR code format")
                    return@launch
                }
                val parts = qrContent.split("|")
                val token = parts.find { it.startsWith("TOKEN:") }?.removePrefix("TOKEN:") ?: ""
                val expStr = parts.find { it.startsWith("EXP:") }?.removePrefix("EXP:") ?: "0"
                val exp = expStr.toLongOrNull() ?: 0L

                if (System.currentTimeMillis() > exp) {
                    _patientState.value = Resource.Error("QR code has expired")
                    return@launch
                }

                _patientState.value = repository.getPatientByQRToken(token)
            } catch (e: Exception) {
                _patientState.value = Resource.Error(e.message ?: "QR scan failed")
            }
        }
    }

    fun revokeConsent(consentId: String) {
        viewModelScope.launch {
            _consentState.value = Resource.Loading
            _consentState.value = repository.revokeConsent(consentId)
        }
    }
}
