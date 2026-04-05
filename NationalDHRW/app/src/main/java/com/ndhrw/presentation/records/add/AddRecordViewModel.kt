package com.ndhrw.presentation.records.add
import android.net.Uri
import androidx.lifecycle.*
import com.ndhrw.data.local.dao.HealthRecordDao
import com.ndhrw.data.local.entity.HealthRecordEntity
import com.ndhrw.data.repository.FirebaseRepository
import com.ndhrw.utils.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddRecordViewModel @Inject constructor(
    private val recordDao: HealthRecordDao,
    private val firebaseRepo: FirebaseRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _saveState = MutableLiveData<Resource<Unit>>()
    val saveState: LiveData<Resource<Unit>> = _saveState

    fun saveRecord(
        title: String, type: String, issuedBy: String, hospitalName: String,
        description: String, date: Long, fileUri: Uri?, fileType: String
    ) {
        if (title.isEmpty()) { _saveState.value = Resource.Error("Title required"); return }
        _saveState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val id = generateUUID()
                val localPath = fileUri?.path ?: ""
                val record = HealthRecordEntity(
                    recordId = id,
                    patientHealthId = sessionManager.healthId,
                    recordType = type,
                    title = title,
                    issuedBy = issuedBy,
                    issuedByHospital = hospitalName,
                    description = description,
                    issuedDate = date,
                    documentLocalPath = localPath,
                    isSynced = false
                )
                recordDao.insertRecord(record)
                
                // Upload to Firebase asynchronously
                if (localPath.isNotEmpty()) {
                    val remotePath = "${Constants.STORAGE_RECORDS}/${sessionManager.healthId}/$id"
                    val uploadRes = firebaseRepo.uploadFile(localPath, remotePath)
                    if (uploadRes is Resource.Success) {
                        recordDao.markSynced(id, uploadRes.data)
                    }
                }

                firebaseRepo.saveRecordToFirestore(record)
                _saveState.value = Resource.Success(Unit)
            } catch (e: Exception) {
                _saveState.value = Resource.Error(e.message ?: "Failed to save record", e)
            }
        }
    }
}
