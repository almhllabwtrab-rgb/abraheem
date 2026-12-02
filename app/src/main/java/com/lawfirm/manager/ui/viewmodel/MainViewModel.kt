package com.lawfirm.manager.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lawfirm.manager.alarm.AlarmScheduler
import com.lawfirm.manager.data.local.AppDatabase
import com.lawfirm.manager.data.local.entity.*
import com.lawfirm.manager.data.preferences.AppSettings
import com.lawfirm.manager.data.preferences.SettingsManager
import com.lawfirm.manager.data.repository.LawFirmRepository
import com.lawfirm.manager.util.EncryptedBackupManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = LawFirmRepository(db.lawFirmDao())
    val settingsManager = SettingsManager(application)

    val settings: StateFlow<AppSettings> = settingsManager.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val allCases: StateFlow<List<CaseEntity>> = repository.allCases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingSessions: StateFlow<List<SessionEntity>> = repository.getUpcomingSessions(System.currentTimeMillis())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("الكل")
    val selectedCategory: StateFlow<String> = _selectedCategory

    val filteredCases: StateFlow<List<CaseEntity>> = combine(
        allCases,
        _searchQuery,
        _selectedCategory
    ) { cases, query, category ->
        cases.filter { c ->
            val matchesCat = category == "الكل" || c.caseType == category
            val matchesQuery = query.isBlank() ||
                c.caseNumber.contains(query, ignoreCase = true) ||
                c.clientName.contains(query, ignoreCase = true) ||
                c.opponentName.contains(query, ignoreCase = true) ||
                c.courtName.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setSelectedCategory(cat: String) { _selectedCategory.value = cat }

    fun getCaseById(caseId: Long): Flow<CaseEntity?> = repository.getCaseById(caseId)
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>> = repository.getSessionsForCase(caseId)
    fun getPaymentsForCase(caseId: Long): Flow<List<PaymentEntity>> = repository.getPaymentsForCase(caseId)
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>> = repository.getDocumentsForCase(caseId)

    fun saveCase(caseEntity: CaseEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insertCase(caseEntity)
            onSaved(id)
        }
    }

    fun deleteCase(caseEntity: CaseEntity) {
        viewModelScope.launch { repository.deleteCase(caseEntity) }
    }

    fun addOrUpdateSession(session: SessionEntity) {
        viewModelScope.launch {
            val sessionId = repository.insertSession(session)
            val savedSession = session.copy(id = sessionId)
            val caseEntity = repository.getCaseByIdSync(session.caseId)
            if (caseEntity != null && savedSession.alarmEnabled && !savedSession.isCompleted) {
                AlarmScheduler.scheduleSessionAlarm(
                    getApplication(),
                    savedSession,
                    caseEntity,
                    settings.value.alarmHour,
                    settings.value.alarmMinute
                )
            } else {
                AlarmScheduler.cancelSessionAlarm(getApplication(), sessionId)
            }
        }
    }

    fun deleteSession(session: SessionEntity) {
        viewModelScope.launch {
            AlarmScheduler.cancelSessionAlarm(getApplication(), session.id)
            repository.deleteSession(session)
        }
    }

    fun addPayment(payment: PaymentEntity) {
        viewModelScope.launch { repository.insertPayment(payment) }
    }

    fun deletePayment(payment: PaymentEntity) {
        viewModelScope.launch { repository.deletePayment(payment) }
    }

    fun addDocument(doc: DocumentEntity) {
        viewModelScope.launch { repository.insertDocument(doc) }
    }

    fun deleteDocument(doc: DocumentEntity) {
        viewModelScope.launch { repository.deleteDocument(doc) }
    }

    // Settings actions
    fun updateOfficeInfo(officeName: String, lawyerName: String, currency: String) {
        viewModelScope.launch { settingsManager.updateOfficeInfo(officeName, lawyerName, currency) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setDarkMode(enabled) }
    }

    fun toggleBiometric(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setBiometricEnabled(enabled) }
    }

    fun updateAlarmTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsManager.setAlarmTime(hour, minute)
            val futureSessions = repository.getFutureAlarmSessionsSync(System.currentTimeMillis())
            for (s in futureSessions) {
                val c = repository.getCaseByIdSync(s.caseId)
                if (c != null) {
                    AlarmScheduler.scheduleSessionAlarm(getApplication(), s, c, hour, minute)
                }
            }
        }
    }

    fun exportBackup(uri: Uri, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = EncryptedBackupManager.exportEncryptedBackup(getApplication(), uri, password)
            onResult(res.isSuccess)
        }
    }

    fun importBackup(uri: Uri, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = EncryptedBackupManager.importEncryptedBackup(getApplication(), uri, password)
            onResult(res.isSuccess)
        }
    }
}
