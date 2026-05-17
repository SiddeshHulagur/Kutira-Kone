package com.kutirakone.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakone.data.model.User
import com.kutirakone.data.repo.KutiraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: KutiraRepository) : ViewModel() {
    val currentUser: StateFlow<User?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        checkLogin()
    }

    private fun checkLogin() {
        viewModelScope.launch {
            repository.currentUserId.collectLatest { uid ->
                if (uid == null) {
                    repository.anonymousLogin()
                }
                _isLoading.value = false
            }
        }
    }
}
