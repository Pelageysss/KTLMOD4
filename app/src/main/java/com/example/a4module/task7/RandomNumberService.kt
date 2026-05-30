package com.example.a4module.task7

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

/**
 * Задание 7: Bind Service - Случайное число каждую секунду
 * 
 * Функционал:
 * - Приложение подключается к сервису
 * - Сервис каждую секунду генерирует случайное число 0..100
 * - UI показывает последнее число
 * - Кнопки «Подключиться» / «Отключиться»
 */
class RandomNumberService : Service() {
    
    private val binder = RandomNumberBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var generatorJob: Job? = null
    
    private val _randomNumber = MutableStateFlow(0)
    val randomNumber: StateFlow<Int> = _randomNumber.asStateFlow()
    
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()
    
    inner class RandomNumberBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }
    
    override fun onBind(intent: Intent?): IBinder {
        startGenerating()
        return binder
    }
    
    override fun onUnbind(intent: Intent?): Boolean {
        stopGenerating()
        return super.onUnbind(intent)
    }
    
    private fun startGenerating() {
        if (_isGenerating.value) return
        
        _isGenerating.value = true
        generatorJob = serviceScope.launch {
            while (isActive) {
                _randomNumber.value = Random.nextInt(0, 101)
                delay(1000)
            }
        }
    }
    
    private fun stopGenerating() {
        generatorJob?.cancel()
        _isGenerating.value = false
    }
    
    override fun onDestroy() {
        super.onDestroy()
        generatorJob?.cancel()
        serviceScope.cancel()
    }
}
