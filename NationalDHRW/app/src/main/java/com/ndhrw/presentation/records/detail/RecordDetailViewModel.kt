package com.ndhrw.presentation.records.detail
import androidx.lifecycle.*
import com.ndhrw.data.local.dao.HealthRecordDao
import com.ndhrw.data.local.entity.HealthRecordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordDetailViewModel @Inject constructor(private val recordDao: HealthRecordDao) : ViewModel() {
    private val _record = MutableLiveData<HealthRecordEntity?>()
    val record: LiveData<HealthRecordEntity?> = _record

    fun loadRecord(id: String) = viewModelScope.launch {
        _record.value = recordDao.getRecordById(id)
    }
}
