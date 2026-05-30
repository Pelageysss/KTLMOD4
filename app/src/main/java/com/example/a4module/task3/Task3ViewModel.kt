package com.example.a4module.task3

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Состояние UI для экрана поиска
 */
data class SearchUiState(
    val query: String = "",
    val repositories: List<GitHubRepository> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * ViewModel для экрана поиска репозиториев GitHub с debounce
 */
class Task3ViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    
    // Job для отслеживания текущего поиска (для отмены при новом вводе)
    private var searchJob: Job? = null
    
    // Время debounce в миллисекундах
    private val debounceTime = 500L
    
    /**
     * Обновление поискового запроса с debounce
     */
    fun onQueryChange(newQuery: String) {
        _uiState.value = _uiState.value.copy(query = newQuery)
        
        // Отменяем предыдущий поиск
        searchJob?.cancel()
        
        if (newQuery.isBlank()) {
            _uiState.value = _uiState.value.copy(
                repositories = emptyList(),
                isLoading = false,
                errorMessage = null
            )
            return
        }
        
        // Запускаем новый поиск с debounce
        searchJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            // Debounce - ждем перед выполнением поиска
            delay(debounceTime)
            
            try {
                // Имитация сетевого запроса
                delay(800)
                
                val results = searchRepositories(newQuery)
                
                _uiState.value = _uiState.value.copy(
                    repositories = results,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка поиска: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Поиск репозиториев по запросу
     */
    private fun searchRepositories(query: String): List<GitHubRepository> {
        val lowerQuery = query.lowercase()
        return sampleRepositories.filter { repo ->
            repo.full_name.lowercase().contains(lowerQuery) ||
            repo.description?.lowercase()?.contains(lowerQuery) == true ||
            repo.language?.lowercase()?.contains(lowerQuery) == true
        }.sortedByDescending { it.stargazers_count }
    }
    
    /**
     * Очистка поиска
     */
    fun clearSearch() {
        searchJob?.cancel()
        _uiState.value = SearchUiState()
    }
}
