package com.kutirakone.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakone.data.model.Scrap
import com.kutirakone.data.repo.KutiraRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ScrapViewModel(private val repository: KutiraRepository) : ViewModel() {
    private val _allScraps = MutableStateFlow<List<Scrap>>(emptyList())
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedMaterial = MutableStateFlow("All")
    val selectedMaterial: StateFlow<String> = _selectedMaterial

    val filteredScraps: StateFlow<List<Scrap>> = combine(
        _allScraps, _searchQuery, _selectedMaterial
    ) { scraps, query, material ->
        scraps.filter { scrap ->
            val matchesQuery = scrap.title.contains(query, ignoreCase = true) || 
                             scrap.description.contains(query, ignoreCase = true)
            val matchesMaterial = material == "All" || scrap.material == material
            val withinRadius = scrap.distance <= 5.0
            matchesQuery && matchesMaterial && withinRadius
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val myUploads: StateFlow<List<Scrap>> = repository.currentUserId
        .flatMapLatest { uid ->
            if (uid != null) repository.listenToMyUploads(uid)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            repository.listenToScraps().collect {
                _allScraps.value = it
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onMaterialSelected(material: String) {
        _selectedMaterial.value = material
    }

    fun getScrapById(id: String): Scrap? {
        return _allScraps.value.find { it.id == id } ?: myUploads.value.find { it.id == id }
    }

    fun deleteScrap(scrapId: String) {
        viewModelScope.launch {
            repository.deleteScrap(scrapId)
        }
    }

    fun uploadScrap(
        title: String,
        description: String,
        material: String,
        size: String,
        type: String,
        price: String,
        wantedMaterial: String,
        imageUri: Uri,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val scrap = Scrap(
                    title = title,
                    description = description,
                    material = material,
                    size = size,
                    scrapType = type,
                    price = price,
                    wantedMaterial = wantedMaterial,
                    latitude = 12.9716 + (Math.random() - 0.5) * 0.05, // Tighten random near Bangalore (~5km)
                    longitude = 77.5946 + (Math.random() - 0.5) * 0.05,
                    ownerName = "Me", // Will be updated in repo
                    isAvailable = true
                )
                repository.uploadScrap(scrap, imageUri)
                onResult(true)
            } catch (e: Exception) {
                Log.e("ScrapViewModel", "Upload failed", e)
                onResult(false)
            }
        }
    }
}
