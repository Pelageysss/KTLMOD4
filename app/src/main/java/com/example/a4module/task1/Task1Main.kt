package com.example.a4module.task1

import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.system.measureTimeMillis

/**
 * Задание 1: Параллельная загрузка и обработка нескольких источников данных
 * 
 * Консольная программа, которая:
 * 1. Запускает три независимые «долгие» операции параллельно
 * 2. Выводит результат только после завершения всех задач
 * 3. Измеряет общее время выполнения
 * 4. Обрабатывает случайные сбои
 */

// Data classes для JSON
@Serializable
data class User(val id: Int, val name: String)

@Serializable
data class SalesItem(val product: String, val qty: Int, val revenue: Int)

@Serializable
data class SalesData(val today: String, val items: List<SalesItem>)

@Serializable
data class WeatherData(val city: String, val temp: Int, val condition: String)

// JSON данные (имитация файлов)
val usersJson = """
[
  {"id":1, "name":"Alice"},
  {"id":2, "name":"Bob"},
  {"id":3, "name":"Ivan"},
  {"id":4, "name":"Olga"}
]
"""

val salesJson = """
{
  "today": "2025-12-01",
  "items": [
    {"product":"Coffee", "qty":42, "revenue":1680},
    {"product":"Tea",    "qty":19, "revenue":475}
  ]
}
"""

val weatherJson = """
[
  {"city":"Moscow",    "temp":-18, "condition":"snow"},
  {"city":"New York",  "temp":-5,  "condition":"cloudy"},
  {"city":"Tokyo",     "temp":11, "condition":"rain"}
]
"""

val json = Json { ignoreUnknownKeys = true }

/**
 * Загрузка списка пользователей (delay 1800 мс)
 */
suspend fun loadUsers(): Result<List<String>> = withContext(Dispatchers.Default) {
    try {
        delay(1800)
        // Случайный сбой с вероятностью 20%
        if ((0..4).random() == 0) {
            throw Exception("Ошибка при загрузке пользователей: сервер недоступен")
        }
        val users = json.decodeFromString<List<User>>(usersJson)
        Result.success(users.map { it.name })
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * Загрузка статистики продаж за день (delay 1200 мс)
 */
suspend fun loadSalesStatistics(): Result<Map<String, Int>> = withContext(Dispatchers.Default) {
    try {
        delay(1200)
        // Случайный сбой с вероятностью 20%
        if ((0..4).random() == 0) {
            throw Exception("Ошибка при загрузке статистики продаж: база данных недоступна")
        }
        val sales = json.decodeFromString<SalesData>(salesJson)
        val statsMap = sales.items.associate { it.product to it.qty }
        Result.success(statsMap)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * Получение текущей погоды в 3 городах (delay 2500 мс)
 */
suspend fun loadWeather(): Result<List<String>> = withContext(Dispatchers.Default) {
    try {
        delay(2500)
        // Случайный сбой с вероятностью 20%
        if ((0..4).random() == 0) {
            throw Exception("Ошибка при загрузке погоды: API не отвечает")
        }
        val weatherList = json.decodeFromString<List<WeatherData>>(weatherJson)
        val formatted = weatherList.map { "${it.city}: ${it.temp}°C" }
        Result.success(formatted)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * Основная функция для запуска задания 1
 */
fun runTask1() {
    println("=" .repeat(60))
    println("Задание 1: Параллельная загрузка и обработка данных")
    println("=".repeat(60))
    
    val time = measureTimeMillis {
        runBlocking {
            println("\nЗапуск параллельных задач...")
            
            // Запускаем три задачи параллельно с помощью async
            val usersDeferred: Deferred<Result<List<String>>> = async { loadUsers() }
            val salesDeferred: Deferred<Result<Map<String, Int>>> = async { loadSalesStatistics() }
            val weatherDeferred: Deferred<Result<List<String>>> = async { loadWeather() }
            
            // Ожидаем завершения всех задач
            val usersResult = usersDeferred.await()
            val salesResult = salesDeferred.await()
            val weatherResult = weatherDeferred.await()
            
            // Выводим результаты
            println("\n" + "-".repeat(40))
            println("РЕЗУЛЬТАТЫ:")
            println("-".repeat(40))
            
            // Пользователи
            usersResult.fold(
                onSuccess = { users ->
                    println("\n✓ Пользователи загружены:")
                    users.forEach { println("  - $it") }
                },
                onFailure = { error ->
                    println("\n✗ ${error.message}")
                }
            )
            
            // Статистика продаж
            salesResult.fold(
                onSuccess = { sales ->
                    println("\n✓ Статистика продаж:")
                    sales.forEach { (product, qty) ->
                        println("  - $product: $qty шт.")
                    }
                },
                onFailure = { error ->
                    println("\n✗ ${error.message}")
                }
            )
            
            // Погода
            weatherResult.fold(
                onSuccess = { weather ->
                    println("\n✓ Погода в городах:")
                    weather.forEach { println("  - $it") }
                },
                onFailure = { error ->
                    println("\n✗ ${error.message}")
                }
            )
        }
    }
    
    println("\n" + "=".repeat(60))
    println("Общее время выполнения: ${time / 1000.0} секунд")
    println("(Ожидаемое время ~2.5 сек при параллельном выполнении)")
    println("=".repeat(60))
}

// Для запуска как консольного приложения
fun main() {
    runTask1()
}
