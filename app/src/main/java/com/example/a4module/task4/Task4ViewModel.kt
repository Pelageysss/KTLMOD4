package com.example.a4module.task4

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

/**
 * Состояние UI для социальной ленты
 */
data class SocialFeedUiState(
    val posts: List<PostWithDetails> = emptyList(),
    val isRefreshing: Boolean = false
)

/**
 * ViewModel для социальной ленты
 * 
 * Задание 4: Социальная лента с постами, аватарками и комментариями
 * - При запуске загружаются 8-15 постов
 * - Для каждого поста параллельно загружаются аватарка и комментарии
 * - Посты отображаются по мере готовности
 * - Есть кнопка "Обновить" для отмены текущих загрузок
 */
class Task4ViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(SocialFeedUiState())
    val uiState: StateFlow<SocialFeedUiState> = _uiState.asStateFlow()
    
    // Job для отслеживания всех загрузок (для отмены при обновлении)
    private var loadingJob: Job? = null
    
    // Список цветов для аватарок
    private val avatarColors = listOf(
        "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4",
        "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F",
        "#BB8FCE", "#85C1E9", "#F8B500", "#00CED1"
    )
    
    init {
        loadPosts()
    }
    
    /**
     * Загрузка постов с параллельной загрузкой деталей
     */
    fun loadPosts() {
        // Отменяем предыдущие загрузки
        loadingJob?.cancel()
        
        loadingJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            
            // Инициализируем посты в состоянии Loading
            val initialPosts = samplePosts.map { post ->
                PostWithDetails(
                    post = post,
                    avatarState = LoadingState.Loading,
                    commentsState = LoadingState.Loading
                )
            }
            _uiState.value = _uiState.value.copy(posts = initialPosts)
            
            // Для каждого поста запускаем параллельную загрузку деталей
            samplePosts.forEachIndexed { index, post ->
                launch {
                    loadPostDetails(index, post)
                }
            }
            
            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }
    
    /**
     * Загрузка деталей поста (аватарка + комментарии) параллельно
     */
    private suspend fun loadPostDetails(index: Int, post: SocialPost) = supervisorScope {
        // Параллельная загрузка аватарки и комментариев
        val avatarDeferred = async { loadAvatar(post.id) }
        val commentsDeferred = async { loadComments(post.id) }
        
        // Обновляем аватарку когда она готова
        try {
            val avatarResult = avatarDeferred.await()
            updatePostAvatar(index, avatarResult)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            updatePostAvatarError(index, e.message ?: "Ошибка загрузки аватарки")
        }
        
        // Обновляем комментарии когда они готовы
        try {
            val commentsResult = commentsDeferred.await()
            updatePostComments(index, commentsResult)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            updatePostCommentsError(index, e.message ?: "Ошибка загрузки комментариев")
        }
    }
    
    /**
     * Имитация загрузки аватарки
     */
    private suspend fun loadAvatar(postId: Int): String = withContext(Dispatchers.IO) {
        // Случайная задержка 500-2000 мс
        delay(Random.nextLong(500, 2000))
        
        // Случайный сбой с вероятностью 10%
        if (Random.nextInt(10) == 0) {
            throw Exception("Не удалось загрузить аватарку")
        }
        
        // Возвращаем случайный цвет
        avatarColors[postId % avatarColors.size]
    }
    
    /**
     * Имитация загрузки комментариев
     */
    private suspend fun loadComments(postId: Int): List<Comment> = withContext(Dispatchers.IO) {
        // Случайная задержка 800-3000 мс
        delay(Random.nextLong(800, 3000))
        
        // Случайный сбой с вероятностью 10%
        if (Random.nextInt(10) == 0) {
            throw Exception("Не удалось загрузить комментарии")
        }
        
        // Фильтруем комментарии по postId
        sampleComments.filter { it.postId == postId }
    }
    
    /**
     * Обновление аватарки поста
     */
    private fun updatePostAvatar(index: Int, color: String) {
        val currentPosts = _uiState.value.posts.toMutableList()
        if (index < currentPosts.size) {
            currentPosts[index] = currentPosts[index].copy(
                avatarState = LoadingState.Ready,
                avatarColor = color
            )
            _uiState.value = _uiState.value.copy(posts = currentPosts)
        }
    }
    
    /**
     * Обновление аватарки с ошибкой
     */
    private fun updatePostAvatarError(index: Int, error: String) {
        val currentPosts = _uiState.value.posts.toMutableList()
        if (index < currentPosts.size) {
            currentPosts[index] = currentPosts[index].copy(
                avatarState = LoadingState.Error(error)
            )
            _uiState.value = _uiState.value.copy(posts = currentPosts)
        }
    }
    
    /**
     * Обновление комментариев поста
     */
    private fun updatePostComments(index: Int, comments: List<Comment>) {
        val currentPosts = _uiState.value.posts.toMutableList()
        if (index < currentPosts.size) {
            currentPosts[index] = currentPosts[index].copy(
                commentsState = LoadingState.Ready,
                comments = comments
            )
            _uiState.value = _uiState.value.copy(posts = currentPosts)
        }
    }
    
    /**
     * Обновление комментариев с ошибкой
     */
    private fun updatePostCommentsError(index: Int, error: String) {
        val currentPosts = _uiState.value.posts.toMutableList()
        if (index < currentPosts.size) {
            currentPosts[index] = currentPosts[index].copy(
                commentsState = LoadingState.Error(error)
            )
            _uiState.value = _uiState.value.copy(posts = currentPosts)
        }
    }
    
    /**
     * Обновление ленты (отмена текущих загрузок и перезагрузка)
     */
    fun refresh() {
        loadPosts()
    }
    
    override fun onCleared() {
        super.onCleared()
        loadingJob?.cancel()
    }
}
