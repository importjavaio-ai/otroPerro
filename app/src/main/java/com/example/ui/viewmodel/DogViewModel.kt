package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.DogApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DogUiState(
    val currentImageUrl: String? = null,
    val currentBreed: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val history: List<String> = emptyList(),
    val currentIndex: Int = -1,
    val favorites: Set<String> = emptySet(),
    val showOnlyFavorites: Boolean = false
)

class DogViewModel(
    private val apiService: DogApiService = DogApiService.create()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DogUiState())
    val uiState: StateFlow<DogUiState> = _uiState.asStateFlow()

    init {
        // Fetch first dog image on launch
        fetchRandomDog()
    }

    fun fetchRandomDog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = apiService.getRandomDog()
                val imageUrl = response.imageUrl
                val breed = extractBreed(imageUrl)

                _uiState.update { state ->
                    val newHistory = state.history + imageUrl
                    val newIndex = newHistory.size - 1
                    state.copy(
                        currentImageUrl = imageUrl,
                        currentBreed = breed,
                        isLoading = false,
                        history = newHistory,
                        currentIndex = newIndex
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error al cargar el perrito: ${e.localizedMessage ?: "Conexión fallida"}"
                    )
                }
            }
        }
    }

    fun navigateToPrevious() {
        val state = _uiState.value
        if (state.currentIndex > 0) {
            val newIndex = state.currentIndex - 1
            val prevUrl = state.history[newIndex]
            _uiState.update {
                it.copy(
                    currentIndex = newIndex,
                    currentImageUrl = prevUrl,
                    currentBreed = extractBreed(prevUrl)
                )
            }
        }
    }

    fun navigateToNext() {
        val state = _uiState.value
        if (state.currentIndex < state.history.size - 1) {
            val newIndex = state.currentIndex + 1
            val nextUrl = state.history[newIndex]
            _uiState.update {
                it.copy(
                    currentIndex = newIndex,
                    currentImageUrl = nextUrl,
                    currentBreed = extractBreed(nextUrl)
                )
            }
        } else {
            // Fetch a brand new dog if at the end of history
            fetchRandomDog()
        }
    }

    fun toggleFavorite(url: String) {
        _uiState.update { state ->
            val newFavorites = if (state.favorites.contains(url)) {
                state.favorites - url
            } else {
                state.favorites + url
            }
            state.copy(favorites = newFavorites)
        }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { state ->
            state.copy(showOnlyFavorites = !state.showOnlyFavorites)
        }
    }

    fun selectHistoryItem(url: String) {
        val state = _uiState.value
        val index = state.history.indexOf(url)
        if (index != -1) {
            _uiState.update {
                it.copy(
                    currentIndex = index,
                    currentImageUrl = url,
                    currentBreed = extractBreed(url)
                )
            }
        }
    }

    fun extractBreed(url: String?): String {
        if (url.isNullOrBlank()) return ""
        val marker = "/breeds/"
        val index = url.indexOf(marker)
        if (index == -1) return "Perrito Bonito"
        val start = index + marker.length
        val end = url.indexOf("/", start)
        val rawBreed = if (end != -1) url.substring(start, end) else url.substring(start)
        
        // Try to prettify the breed name (e.g. "hound-english" -> "English Hound")
        val parts = rawBreed.split("-")
        val breedName = parts.reversed().joinToString(" ") { part ->
            part.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
        
        // Friendly translation of common breeds to Spanish for rich styling
        return when (val lower = breedName.lowercase()) {
            "beagle" -> "Beagle"
            "boxer" -> "Bóxer"
            "chihuahua" -> "Chihuahua"
            "collie" -> "Collie"
            "dachshund" -> "Teckel (Salchicha)"
            "dalmatian" -> "Dálmata"
            "husky" -> "Husky Siberiano"
            "poodle" -> "Caniche"
            "pug" -> "Pug"
            "retriever golden" -> "Golden Retriever"
            "retriever labrador" -> "Labrador Retriever"
            "rottweiler" -> "Rottweiler"
            "samoyed" -> "Samoyedo"
            "schnauzer" -> "Schnauzer"
            "shiba" -> "Shiba Inu"
            "pointer germanorthair" -> "Pointer Alemán"
            "pomeranian" -> "Pomerania"
            "mastiff English" -> "Mastín Inglés"
            "pinscher miniature" -> "Pinscher Miniatura"
            "bulldog French" -> "Bulldog Francés"
            "bulldog boston" -> "Boston Terrier"
            "sheepdog shetland" -> "Pastor de Shetland"
            "corgi cardigan" -> "Corgi Cardigan"
            "mastiff bull" -> "Bullmastiff"
            "terrier american" -> "Terrier Americano"
            "terrier australian" -> "Terrier Australiano"
            "terrier border" -> "Border Terrier"
            "terrier irish" -> "Terrier Irlandés"
            "terrier welsh" -> "Terrier Galés"
            "terrier westhighland" -> "West Highland White Terrier"
            "spaniel cocker" -> "Cocker Spaniel"
            "schipperke" -> "Schipperke"
            "great dane" -> "Gran Danés"
            else -> breedName
        }
    }
}
