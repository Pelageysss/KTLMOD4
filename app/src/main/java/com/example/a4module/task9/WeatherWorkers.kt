package com.example.a4module.task9

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.a4module.R
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Задание 9: WorkManager - Параллельная обработка погоды с уведомлениями
 * 
 * Функционал:
 * - Параллельная загрузка погоды для 3-4 городов
 * - Уведомление обновляется по мере выполнения
 * - Финальный Worker объединяет результаты
 */

const val CHANNEL_ID = "weather_channel"
const val NOTIFICATION_ID = 100

/**
 * Worker для загрузки погоды одного города
 */
class CityWeatherWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    companion object {
        const val KEY_CITY = "city"
        const val KEY_TEMPERATURE = "temperature"
        const val KEY_CONDITION = "condition"
    }
    
    override suspend fun doWork(): Result {
        val city = inputData.getString(KEY_CITY) ?: return Result.failure()
        
        return try {
            // Имитация загрузки погоды (1-3 секунды)
            delay(Random.nextLong(1000, 3000))
            
            // Генерируем случайную погоду
            val temperature = Random.nextInt(-10, 30)
            val conditions = listOf("Солнечно", "Облачно", "Дождь", "Снег", "Туман")
            val condition = conditions.random()
            
            val outputData = workDataOf(
                KEY_CITY to city,
                KEY_TEMPERATURE to temperature,
                KEY_CONDITION to condition
            )
            
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure(workDataOf(KEY_CITY to city))
        }
    }
}

/**
 * Worker для объединения результатов и показа финального уведомления
 */
class WeatherReportWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    companion object {
        const val KEY_REPORT = "report"
        const val KEY_AVERAGE_TEMP = "average_temp"
    }
    
    override suspend fun doWork(): Result {
        createNotificationChannel()
        
        // Показываем уведомление о формировании отчёта
        setForeground(createForegroundInfo("Формируем отчёт..."))
        
        delay(1000)
        
        // Собираем данные из входных данных
        val cities = listOf("Москва", "Лондон", "Нью-Йорк", "Токио")
        val temperatures = mutableListOf<Int>()
        val reports = mutableListOf<String>()
        
        cities.forEachIndexed { index, city ->
            val temp = inputData.getInt("temp_$index", 0)
            val condition = inputData.getString("condition_$index") ?: "Неизвестно"
            temperatures.add(temp)
            reports.add("$city: ${temp}°C, $condition")
        }
        
        val averageTemp = if (temperatures.isNotEmpty()) {
            temperatures.average().toInt()
        } else {
            0
        }
        
        // Показываем финальное уведомление
        showFinalNotification(averageTemp, reports)
        
        val outputData = workDataOf(
            KEY_REPORT to reports.joinToString("\n"),
            KEY_AVERAGE_TEMP to averageTemp
        )
        
        return Result.success(outputData)
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Прогноз погоды",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Уведомления о погоде"
            }
            
            val notificationManager = applicationContext.getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createForegroundInfo(message: String): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("Прогноз погоды")
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
        
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }
    
    private fun showFinalNotification(averageTemp: Int, reports: List<String>) {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("Отчёт готов!")
            .setContentText("Средняя температура: ${averageTemp}°C")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Средняя температура: ${averageTemp}°C\n\n${reports.joinToString("\n")}"))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = applicationContext.getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID + 1, notification)
    }
}
