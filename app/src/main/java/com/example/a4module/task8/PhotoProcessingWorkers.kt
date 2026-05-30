package com.example.a4module.task8

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

/**
 * Задание 8: WorkManager - Последовательная цепочка обработки фото
 * 
 * Цепочка:
 * 1. Сжатие фото (Worker 1)
 * 2. Добавление водяного знака (Worker 2)
 * 3. Загрузка в облако (Worker 3)
 */

/**
 * Worker 1: Сжатие фото
 */
class CompressPhotoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    companion object {
        const val KEY_PROGRESS = "progress"
        const val KEY_STATUS = "status"
        const val KEY_FILE_PATH = "file_path"
    }
    
    override suspend fun doWork(): Result {
        return try {
            setProgress(workDataOf(KEY_STATUS to "Сжимаем фото..."))
            
            // Имитация сжатия с прогрессом
            for (i in 0..100 step 10) {
                delay(200)
                setProgress(workDataOf(
                    KEY_PROGRESS to i,
                    KEY_STATUS to "Сжимаем фото... $i%"
                ))
            }
            
            // Возвращаем путь к сжатому файлу
            val outputData = workDataOf(
                KEY_FILE_PATH to "/storage/photos/compressed_photo.jpg"
            )
            
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure(workDataOf(KEY_STATUS to "Ошибка сжатия: ${e.message}"))
        }
    }
}

/**
 * Worker 2: Добавление водяного знака
 */
class WatermarkWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            val inputPath = inputData.getString(CompressPhotoWorker.KEY_FILE_PATH)
                ?: return Result.failure(workDataOf(
                    CompressPhotoWorker.KEY_STATUS to "Ошибка: файл не найден"
                ))
            
            setProgress(workDataOf(CompressPhotoWorker.KEY_STATUS to "Добавляем водяной знак..."))
            
            // Имитация добавления водяного знака
            for (i in 0..100 step 15) {
                delay(150)
                setProgress(workDataOf(
                    CompressPhotoWorker.KEY_PROGRESS to i,
                    CompressPhotoWorker.KEY_STATUS to "Добавляем водяной знак... $i%"
                ))
            }
            
            val outputData = workDataOf(
                CompressPhotoWorker.KEY_FILE_PATH to "/storage/photos/watermarked_photo.jpg"
            )
            
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure(workDataOf(
                CompressPhotoWorker.KEY_STATUS to "Ошибка водяного знака: ${e.message}"
            ))
        }
    }
}

/**
 * Worker 3: Загрузка в облако
 */
class UploadPhotoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            val inputPath = inputData.getString(CompressPhotoWorker.KEY_FILE_PATH)
                ?: return Result.failure(workDataOf(
                    CompressPhotoWorker.KEY_STATUS to "Ошибка: файл не найден"
                ))
            
            setProgress(workDataOf(CompressPhotoWorker.KEY_STATUS to "Загружаем в облако..."))
            
            // Имитация загрузки
            for (i in 0..100 step 5) {
                delay(100)
                setProgress(workDataOf(
                    CompressPhotoWorker.KEY_PROGRESS to i,
                    CompressPhotoWorker.KEY_STATUS to "Загружаем в облако... $i%"
                ))
            }
            
            val outputData = workDataOf(
                CompressPhotoWorker.KEY_FILE_PATH to "https://cloud.example.com/photos/uploaded_photo.jpg",
                CompressPhotoWorker.KEY_STATUS to "Готово! Фото загружено"
            )
            
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure(workDataOf(
                CompressPhotoWorker.KEY_STATUS to "Ошибка загрузки: ${e.message}"
            ))
        }
    }
}
