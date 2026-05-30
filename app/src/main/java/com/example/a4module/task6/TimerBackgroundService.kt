package com.example.a4module.task6

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.a4module.MainActivity
import com.example.a4module.R
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Задание 6: Background Service - Одноразовый таймер с уведомлением
 * 
 * Функционал:
 * - Пользователь вводит количество секунд
 * - Нажимает «Запустить таймер»
 * - Сервис ждёт указанное время и показывает уведомление «Таймер завершён!»
 * - Сервис сам себя останавливает
 */
class TimerBackgroundService : Service() {
    
    companion object {
        const val CHANNEL_ID = "background_timer_channel"
        const val NOTIFICATION_ID = 2
        const val EXTRA_SECONDS = "extra_seconds"
        
        private val _remainingSeconds = MutableStateFlow(0)
        val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()
        
        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()
        
        fun start(context: Context, seconds: Int) {
            val intent = Intent(context, TimerBackgroundService::class.java).apply {
                putExtra(EXTRA_SECONDS, seconds)
            }
            context.startService(intent)
        }
        
        fun stop(context: Context) {
            context.stopService(Intent(context, TimerBackgroundService::class.java))
        }
    }
    
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var timerJob: Job? = null
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val seconds = intent?.getIntExtra(EXTRA_SECONDS, 0) ?: 0
        
        if (seconds > 0 && !_isRunning.value) {
            startTimer(seconds)
        }
        
        return START_NOT_STICKY
    }
    
    private fun startTimer(totalSeconds: Int) {
        _remainingSeconds.value = totalSeconds
        _isRunning.value = true
        
        timerJob = serviceScope.launch {
            var remaining = totalSeconds
            
            while (remaining > 0 && isActive) {
                delay(1000)
                remaining--
                _remainingSeconds.value = remaining
            }
            
            if (isActive) {
                // Таймер завершён - показываем уведомление
                showCompletionNotification()
                _isRunning.value = false
                stopSelf()
            }
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Таймер",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления таймера"
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun showCompletionNotification() {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Таймер завершён!")
            .setContentText("Время вышло")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        timerJob?.cancel()
        serviceScope.cancel()
        _isRunning.value = false
        _remainingSeconds.value = 0
    }
}
