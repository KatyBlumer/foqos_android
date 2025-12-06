package dev.ambitionsoftware.foqos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.ambitionsoftware.foqos.data.*
import dev.ambitionsoftware.foqos.util.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(
    private val database: FoqosDatabase,
    application: Application
) : AndroidViewModel(application) {

    private val sessionManager = SessionManager.getInstance(application, database)
    private val profileDao = database.blockedProfileDao()
    private val sessionDao = database.blockedProfileSessionDao()

    val profiles: StateFlow<List<BlockedProfile>> = profileDao.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<BlockedProfile?> = sessionManager.getActiveProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _selectedProfileId = MutableStateFlow<String?>(null)
    val selectedProfile: StateFlow<BlockedProfile?> = _selectedProfileId
        .flatMapLatest { profileId ->
            if (profileId != null) {
                profileDao.getProfileByIdFlow(profileId)
            } else {
                flowOf(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _activeSession = MutableStateFlow<BlockedProfileSession?>(null)
    val activeSession: StateFlow<BlockedProfileSession?> = _activeSession.asStateFlow()

    init {
        viewModelScope.launch {
            activeProfile.collect { profile ->
                if (profile != null && profile.currentSessionId != null) {
                    sessionDao.getSessionByIdFlow(profile.currentSessionId!!).collect {
                        _activeSession.value = it
                    }
                } else {
                    _activeSession.value = null
                }
            }
        }
    }

    fun createProfile(profile: BlockedProfile) {
        viewModelScope.launch {
            profileDao.insertProfile(profile)
        }
    }

    fun updateProfile(profile: BlockedProfile) {
        viewModelScope.launch {
            profileDao.updateProfile(profile)
        }
    }

    fun deleteProfile(profile: BlockedProfile) {
        viewModelScope.launch {
            sessionDao.deleteSessionsForProfile(profile.id)
            profileDao.deleteProfile(profile)
        }
    }

    fun startSession(profileId: String) {
        viewModelScope.launch {
            sessionManager.startSession(profileId)
        }
    }

    fun stopSession(profileId: String, isEmergency: Boolean = false) {
        viewModelScope.launch {
            sessionManager.stopSession(profileId, isEmergency)
        }
    }

    fun pauseSession() {
        viewModelScope.launch {
            activeSession.value?.let { session ->
                sessionManager.pauseSession(session.id)
            }
        }
    }

    fun resumeSession() {
        viewModelScope.launch {
            activeSession.value?.let { session ->
                sessionManager.resumeSession(session.id)
            }
        }
    }

    fun handleNfcTag(tagData: String) {
        viewModelScope.launch {
            // Try to find profile by NFC tag
            val profile = profileDao.getProfileByNfcTag(tagData)
            profile?.let {
                if (it.isActive) {
                    stopSession(it.id)
                } else {
                    startSession(it.id)
                }
            }
        }
    }

    fun handleQrCode(qrData: String) {
        viewModelScope.launch {
            val profile = profileDao.getProfileByQrCode(qrData)
            profile?.let {
                if (it.isActive) {
                    stopSession(it.id)
                } else {
                    startSession(it.id)
                }
            }
        }
    }

    fun handleDeepLink(profileId: String) {
        viewModelScope.launch {
            val profile = profileDao.getProfileById(profileId)
            profile?.let {
                if (it.isActive) {
                    stopSession(it.id)
                } else {
                    startSession(it.id)
                }
            }
        }
    }

    fun selectProfile(profileId: String?) {
        _selectedProfileId.value = profileId
    }
}

class MainViewModelFactory(
    private val database: FoqosDatabase,
    private val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(database, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
