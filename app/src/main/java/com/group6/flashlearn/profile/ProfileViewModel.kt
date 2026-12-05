package com.group6.flashlearn.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProfileRepository(application)

    /** null until DataStore has been read once (a few ms after launch). */
    val profile: StateFlow<UserProfile?> =
        repository.profile.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun save(profile: UserProfile) {
        viewModelScope.launch { repository.save(profile) }
    }
}
