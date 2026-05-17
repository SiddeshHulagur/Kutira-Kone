package com.kutirakone.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakone.data.model.Scrap
import com.kutirakone.data.model.SwapRequest
import com.kutirakone.data.repo.KutiraRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class RequestViewModel(private val repository: KutiraRepository) : ViewModel() {
    
    val incomingRequests: StateFlow<List<SwapRequest>> = repository.currentUserId
        .flatMapLatest { uid ->
            if (uid != null) repository.listenToIncomingRequests(uid)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val mySentRequests: StateFlow<List<SwapRequest>> = repository.currentUserId
        .flatMapLatest { uid ->
            if (uid != null) repository.listenToMyRequests(uid)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun sendRequest(scrap: Scrap, message: String, offeredMaterial: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val request = SwapRequest(
                    scrapId = scrap.id,
                    scrapName = scrap.title,
                    scrapImage = scrap.imageUrl,
                    ownerId = scrap.ownerId,
                    requesterName = "User", // Updated in repo
                    message = message,
                    offeredMaterial = offeredMaterial,
                    exchangeType = scrap.scrapType,
                    status = "pending"
                )
                repository.sendRequest(request)
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun updateStatus(requestId: String, status: String) {
        viewModelScope.launch {
            try {
                repository.updateRequestStatus(requestId, status)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
