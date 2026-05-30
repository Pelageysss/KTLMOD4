package com.example.a4module.task2

import kotlinx.coroutines.*
import java.io.File
import java.security.MessageDigest

/**
 * Задание 2: Поиск дубликатов в больших файлах с timeout и отменой
 * 
 * Консольная программа, которая:
 * 1. Принимает путь к директории
 * 2. Находит все json-файлы в директории и поддиректориях
 * 3. Для каждого файла вычисляет SHA-256 содержимого
 * 4. Запускает поиск параллельно
 * 5. Ищет файлы-дубликаты по SHA-256
 * 6. Имеет общий таймаут n секунд
 * 7. При истечении времени отменяет все корутины
 */

/**
 * Вычисление SHA-256 хеша содержимого файла
 */
suspend fun calculateSHA256(file: File): String = withContext(Dispatchers.IO) {
    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = file.readBytes()
    // Имитация долгой операции для демонстрации
    delay(100)
    val hashBytes = digest.digest(bytes)
    hashBytes.joinToString("") { "%02x".format(it) }
}

/**
 * Рекурсивный поиск всех JSON файлов в директории
 */
fun findJsonFiles(directory: File): List<File> {
    val jsonFiles = mutableListOf<File>()
    
    if (!directory.exists() || !directory.isDirectory) {
        return emptyList()
    }
    
    directory.walkTopDown().forEach { file ->
        if (file.isFile && file.extension.lowercase() == "json") {
            jsonFiles.add(file)
        }
    }
    
    return jsonFiles
}

/**
 * Поиск дубликатов с таймаутом
 */
suspend fun findDuplicatesWithTimeout(
    directoryPath: String,
    timeoutSeconds: Long = 10
): Map<String, List<File>>? = withTimeoutOrNull(timeoutSeconds * 1000) {
    
    val directory = File(directoryPath)
    
    if (!directory.exists()) {
        println("Директория не существует: $directoryPath")
        return@withTimeoutOrNull null
    }
    
    println("Поиск JSON файлов в: $directoryPath")
    val jsonFiles = findJsonFiles(directory)
    
    if (jsonFiles.isEmpty()) {
        println("JSON файлы не найдены")
        return@withTimeoutOrNull emptyMap()
    }
    
    println("Найдено ${jsonFiles.size} JSON файлов")
    println("Вычисление хешей...")
    
    // Параллельное вычисление хешей для всех файлов
    val fileHashes = coroutineScope {
        jsonFiles.map { file ->
            async {
                try {
                    val hash = calculateSHA256(file)
                    file to hash
                } catch (e: Exception) {
                    println("Ошибка при обработке ${file.name}: ${e.message}")
                    null
                }
            }
        }.awaitAll().filterNotNull()
    }
    
    // Группировка файлов по хешу
    val hashGroups = fileHashes
        .groupBy({ it.second }, { it.first })
        .filter { it.value.size > 1 } // Оставляем только дубликаты
    
    hashGroups
}

/**
 * Основная функция для запуска задания 2
 */
fun runTask2(directoryPath: String = ".", timeoutSeconds: Long = 10) {
    println("=".repeat(60))
    println("Задание 2: Поиск дубликатов файлов с timeout")
    println("=".repeat(60))
    
    runBlocking {
        println("\nДиректория: $directoryPath")
        println("Таймаут: $timeoutSeconds секунд")
        println("-".repeat(40))
        
        val result = findDuplicatesWithTimeout(directoryPath, timeoutSeconds)
        
        if (result == null) {
            println("\n⚠ Поиск прерван по таймауту!")
            println("Попробуйте увеличить время или уменьшить количество файлов.")
        } else if (result.isEmpty()) {
            println("\n✓ Дубликаты не найдены")
        } else {
            println("\n" + "=".repeat(40))
            println("НАЙДЕНЫ ДУБЛИКАТЫ:")
            println("=".repeat(40))
            
            result.forEach { (hash, files) ->
                println("\nГруппа дубликатов (SHA-256: ${hash.take(16)}...):")
                files.forEach { file ->
                    println("  - ${file.absolutePath}")
                }
            }
            
            println("\n" + "-".repeat(40))
            println("Всего групп дубликатов: ${result.size}")
            println("Всего файлов-дубликатов: ${result.values.sumOf { it.size }}")
        }
    }
    
    println("\n" + "=".repeat(60))
}

/**
 * Демонстрационная функция с созданием тестовых файлов
 */
fun runTask2Demo() {
    println("=".repeat(60))
    println("Задание 2: ДЕМО - Поиск дубликатов файлов")
    println("=".repeat(60))
    
    // Создаем временную директорию с тестовыми файлами
    val tempDir = File(System.getProperty("java.io.tmpdir"), "task2_demo")
    tempDir.mkdirs()
    
    // Создаем тестовые JSON файлы
    val file1 = File(tempDir, "users1.json")
    val file2 = File(tempDir, "users2.json") // Дубликат file1
    val file3 = File(tempDir, "config.json")
    val file4 = File(tempDir, "settings.json") // Дубликат file3
    val file5 = File(tempDir, "unique.json")
    
    val usersContent = """{"users": [{"id": 1, "name": "Alice"}, {"id": 2, "name": "Bob"}]}"""
    val configContent = """{"version": "1.0", "debug": true}"""
    val uniqueContent = """{"data": "unique content here"}"""
    
    file1.writeText(usersContent)
    file2.writeText(usersContent) // Тот же контент = дубликат
    file3.writeText(configContent)
    file4.writeText(configContent) // Тот же контент = дубликат
    file5.writeText(uniqueContent)
    
    // Создаем поддиректорию с файлами
    val subDir = File(tempDir, "subdir")
    subDir.mkdirs()
    val file6 = File(subDir, "nested.json")
    file6.writeText(usersContent) // Еще один дубликат users
    
    println("\nСозданы тестовые файлы в: ${tempDir.absolutePath}")
    println("- users1.json, users2.json (дубликаты)")
    println("- config.json, settings.json (дубликаты)")
    println("- unique.json (уникальный)")
    println("- subdir/nested.json (дубликат users)")
    
    // Запускаем поиск
    runTask2(tempDir.absolutePath, 5)
    
    // Очистка
    tempDir.deleteRecursively()
    println("\nТестовые файлы удалены.")
}

// Для запуска как консольного приложения
fun main() {
    runTask2Demo()
}
