package com.ndhrw.presentation.records.list
import androidx.lifecycle.*
import com.ndhrw.data.local.dao.HealthRecordDao
import com.ndhrw.data.local.entity.HealthRecordEntity
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RecordsViewModel @Inject constructor(
    private val recordDao: HealthRecordDao,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _filterType = MutableLiveData<String?>(null)

    val records: LiveData<List<HealthRecordEntity>> = _filterType.switchMap { type ->
        if (type == null) {
            recordDao.getAllRecords(sessionManager.healthId).asLiveData()
        } else {
            recordDao.getRecordsByType(sessionManager.healthId, type).asLiveData()
        }
    }

    private val _searchQuery = MutableLiveData("")
    val searchResults: LiveData<List<HealthRecordEntity>> = _searchQuery.switchMap { q ->
        if (q.isBlank()) {
            recordDao.getAllRecords(sessionManager.healthId).asLiveData()
        } else {
            recordDao.searchRecords(sessionManager.healthId, q).asLiveData()
        }
    }

    fun filterByType(type: String?) { _filterType.value = type }
    fun search(query: String) { _searchQuery.value = query }
}
