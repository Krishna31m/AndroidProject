package com.ndhrw.ui.wallet

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.ndhrw.data.local.entity.HealthRecordEntity
import com.ndhrw.data.local.entity.MedicationEntity
import com.ndhrw.data.local.entity.VaccinationEntity
import com.ndhrw.data.local.entity.VitalEntity
import com.ndhrw.data.repository.HealthRepository
import com.ndhrw.utils.Constants
import com.ndhrw.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    private val _recordState = MutableLiveData<Resource<HealthRecordEntity>>()
    val recordState: LiveData<Resource<HealthRecordEntity>> = _recordState

    private val _deleteState = MutableLiveData<Resource<Unit>>()
    val deleteState: LiveData<Resource<Unit>> = _deleteState

    private val _vitalState = MutableLiveData<Resource<Unit>>()
    val vitalState: LiveData<Resource<Unit>> = _vitalState

    private val _medState = MutableLiveData<Resource<Unit>>()
    val medState: LiveData<Resource<Unit>> = _medState

    // Records by type
    fun getAllRecords(healthId: String) = repository.getAllRecords(healthId).asLiveData()
    fun getRecordsByType(healthId: String, type: String) = repository.getRecordsByType(healthId, type).asLiveData()
    fun getPrescriptions(healthId: String) = repository.getRecordsByType(healthId, Constants.RECORD_PRESCRIPTION).asLiveData()
    fun getLabReports(healthId: String) = repository.getRecordsByType(healthId, Constants.RECORD_LAB_REPORT).asLiveData()
    fun getScans(healthId: String) = repository.getRecordsByType(healthId, Constants.RECORD_SCAN).asLiveData()
    fun getDischarges(healthId: String) = repository.getRecordsByType(healthId, Constants.RECORD_DISCHARGE).asLiveData()

    // Vitals
    fun getVitalsByType(healthId: String, type: String) = repository.getVitalsByType(healthId, type).asLiveData()
    fun getAllVitals(healthId: String) = repository.getAllVitals(healthId).asLiveData()

    // Medications
    fun getActiveMedications(healthId: String) = repository.getActiveMedications(healthId).asLiveData()
    fun getAllMedications(healthId: String) = repository.getAllMedications(healthId).asLiveData()

    // Vaccinations
    fun getVaccinations(healthId: String) = repository.getAllVaccinations(healthId).asLiveData()

    fun addRecord(
        healthId: String,
        title: String,
        type: String,
        description: String,
        issuedBy: String,
        hospital: String,
        issuedDate: Long,
        documentUri: Uri? = null,
        tags: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _recordState.value = Resource.Loading
            val record = HealthRecordEntity(
                recordId = UUID.randomUUID().toString(),
                patientHealthId = healthId,
                recordType = type,
                title = title,
                description = description,
                issuedBy = issuedBy,
                issuedByHospital = hospital,
                issuedDate = issuedDate,
                tags = tags
            )
            _recordState.value = repository.saveRecord(record, documentUri)
        }
    }

    fun deleteRecord(record: HealthRecordEntity) {
        viewModelScope.launch {
            _deleteState.value = Resource.Loading
            _deleteState.value = repository.deleteRecord(record)
        }
    }

    fun addVital(healthId: String, type: String, value: Float, unit: String, notes: String = "") {
        viewModelScope.launch {
            _vitalState.value = Resource.Loading
            val vital = VitalEntity(
                vitalId = UUID.randomUUID().toString(),
                patientHealthId = healthId,
                vitalType = type,
                value = value,
                unit = unit,
                notes = notes
            )
            _vitalState.value = repository.saveVital(vital)
        }
    }

    fun addMedication(
        healthId: String, drugName: String, dosage: String, frequency: String,
        timing: List<String>, startDate: Long, endDate: Long, instructions: String,
        prescribedBy: String
    ) {
        viewModelScope.launch {
            _medState.value = Resource.Loading
            val med = MedicationEntity(
                medicationId = UUID.randomUUID().toString(),
                patientHealthId = healthId,
                drugName = drugName, dosage = dosage, frequency = frequency,
                timing = timing, startDate = startDate, endDate = endDate,
                instructions = instructions, prescribedBy = prescribedBy
            )
            _medState.value = repository.saveMedication(med)
        }
    }

    fun stopMedication(medicationId: String) {
        viewModelScope.launch { repository.deactivateMedication(medicationId) }
    }

    fun addVaccination(healthId: String, name: String, dose: String, date: Long, place: String, nextDue: Long) {
        viewModelScope.launch {
            val vaccination = VaccinationEntity(
                vaccinationId = UUID.randomUUID().toString(),
                patientHealthId = healthId,
                vaccineName = name, dose = dose,
                administeredDate = date, administeredAt = place, nextDueDate = nextDue
            )
            repository.saveVaccination(vaccination)
        }
    }
}
