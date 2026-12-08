package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.preferences.CmsSettings
import com.example.data.repository.AdminDashboardStats
import com.example.data.repository.SafeenatRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: SafeenatRepository) : ViewModel() {

    private val _loggedInAdmin = MutableStateFlow<AdminAccountEntity?>(null)
    val loggedInAdmin: StateFlow<AdminAccountEntity?> = _loggedInAdmin.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _stats = MutableStateFlow<AdminDashboardStats?>(null)
    val stats: StateFlow<AdminDashboardStats?> = _stats.asStateFlow()

    val allDuas: StateFlow<List<DuaEntity>> = repository.observeAllDuasAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHadiths: StateFlow<List<HadithEntity>> = repository.observeAllHadithsAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEvents: StateFlow<List<CalendarEventEntity>> = repository.observeAllCalendarEventsAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.observeAllAnnouncementsAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReciters: StateFlow<List<AudioReciterEntity>> = repository.observeAllRecitersAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAdmins: StateFlow<List<AdminAccountEntity>> = repository.observeAllAdmins()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cmsSettings: StateFlow<CmsSettings> = repository.cmsSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CmsSettings())

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginError.value = null
            val account = repository.authenticateAdmin(username, password)
            if (account == null) {
                _loginError.value = "Invalid username or password."
            } else {
                _loggedInAdmin.value = account
                refreshStats()
            }
        }
    }

    fun logout() {
        _loggedInAdmin.value = null
        _statusMessage.value = null
        _loginError.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun refreshStats() {
        viewModelScope.launch {
            _stats.value = repository.getAdminStats()
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        val admin = _loggedInAdmin.value ?: return
        viewModelScope.launch {
            val res = repository.changeAdminPassword(admin.username, currentPassword, newPassword)
            _statusMessage.value = res.fold(
                onSuccess = { "Password updated securely." },
                onFailure = { it.message ?: "Failed to update password." }
            )
        }
    }

    fun createAdmin(username: String, displayName: String, role: String, password: String) {
        if (_loggedInAdmin.value?.role != "SUPER_ADMIN") {
            _statusMessage.value = "Only Super Admins can create admin accounts."
            return
        }
        viewModelScope.launch {
            val res = repository.createAdminAccount(username, displayName, role, password)
            _statusMessage.value = res.fold(
                onSuccess = { "Admin account '$username' saved." },
                onFailure = { it.message ?: "Failed to create admin." }
            )
        }
    }

    fun deleteAdmin(username: String) {
        if (_loggedInAdmin.value?.role != "SUPER_ADMIN") return
        viewModelScope.launch {
            repository.deleteAdminAccount(username)
            _statusMessage.value = "Admin account removed."
        }
    }

    fun updateCms(transform: (CmsSettings) -> CmsSettings, message: String = "Settings saved.") {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.updateCmsSettings(transform)
            _statusMessage.value = message
            refreshStats()
        }
    }

    fun saveDua(dua: DuaEntity) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.saveDua(dua)
            _statusMessage.value = "Dua '${dua.titleEn}' saved."
            refreshStats()
        }
    }

    fun toggleDuaPublished(dua: DuaEntity) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.toggleDuaPublished(dua)
            refreshStats()
        }
    }

    fun deleteDua(duaId: Long) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.deleteDua(duaId)
            _statusMessage.value = "Dua deleted."
            refreshStats()
        }
    }

    fun saveHadith(hadith: HadithEntity) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.saveHadith(hadith)
            _statusMessage.value = "Hadith saved."
            refreshStats()
        }
    }

    fun deleteHadith(id: Long) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.deleteHadith(id)
            _statusMessage.value = "Hadith deleted."
            refreshStats()
        }
    }

    fun saveCalendarEvent(event: CalendarEventEntity) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.saveCalendarEvent(event)
            _statusMessage.value = "Calendar event saved."
            refreshStats()
        }
    }

    fun deleteCalendarEvent(id: Long) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.deleteCalendarEvent(id)
            _statusMessage.value = "Calendar event deleted."
            refreshStats()
        }
    }

    fun saveAnnouncement(ann: AnnouncementEntity) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.saveAnnouncement(ann)
            _statusMessage.value = "Announcement saved."
            refreshStats()
        }
    }

    fun deleteAnnouncement(id: Long) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.deleteAnnouncement(id)
            _statusMessage.value = "Announcement deleted."
            refreshStats()
        }
    }

    fun toggleReciterEnabled(reciter: AudioReciterEntity) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.saveReciter(reciter.copy(isEnabled = !reciter.isEnabled))
            refreshStats()
        }
    }

    fun saveReciter(reciter: AudioReciterEntity) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.saveReciter(reciter)
            _statusMessage.value = "Audio source saved."
            refreshStats()
        }
    }

    fun deleteReciter(id: String) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            repository.deleteReciter(id)
            _statusMessage.value = "Audio source removed."
            refreshStats()
        }
    }

    suspend fun exportBackup(): String = repository.exportBackupJson()

    fun importBackup(json: String) {
        if (_loggedInAdmin.value == null) return
        viewModelScope.launch {
            val res = repository.importBackupJson(json)
            _statusMessage.value = res.fold(
                onSuccess = { it },
                onFailure = { "Restore failed: ${it.localizedMessage}" }
            )
            refreshStats()
        }
    }

    class Factory(private val repository: SafeenatRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(repository) as T
        }
    }
}
