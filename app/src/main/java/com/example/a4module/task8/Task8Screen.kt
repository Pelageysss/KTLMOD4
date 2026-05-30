package com.example.a4module.task8

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.work.*
import java.util.UUID

/**
 * Задание 8: Экран обработки фото с WorkManager
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task8Screen() {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }
    
    var workId by remember { mutableStateOf<UUID?>(null) }
    var currentStatus by remember { mutableStateOf("Готов к обработке") }
    var currentProgress by remember { mutableStateOf(0) }
    var isWorking by remember { mutableStateOf(false) }
    var resultPath by remember { mutableStateOf<String?>(null) }
    var hasError by remember { mutableStateOf(false) }
    
    // Наблюдение за состоянием работы
    LaunchedEffect(workId) {
        workId?.let { id ->
            workManager.getWorkInfoByIdFlow(id).collect { workInfo ->
                when (workInfo?.state) {
                    WorkInfo.State.RUNNING -> {
                        isWorking = true
                        hasError = false
                        workInfo.progress.getString(CompressPhotoWorker.KEY_STATUS)?.let {
                            currentStatus = it
                        }
                        currentProgress = workInfo.progress.getInt(CompressPhotoWorker.KEY_PROGRESS, 0)
                    }
                    WorkInfo.State.SUCCEEDED -> {
                        isWorking = false
                        hasError = false
                        currentProgress = 100
                        resultPath = workInfo.outputData.getString(CompressPhotoWorker.KEY_FILE_PATH)
                        currentStatus = workInfo.outputData.getString(CompressPhotoWorker.KEY_STATUS)
                            ?: "Готово!"
                    }
                    WorkInfo.State.FAILED -> {
                        isWorking = false
                        hasError = true
                        currentStatus = workInfo.outputData.getString(CompressPhotoWorker.KEY_STATUS)
                            ?: "Ошибка обработки"
                    }
                    WorkInfo.State.CANCELLED -> {
                        isWorking = false
                        currentStatus = "Отменено"
                    }
                    else -> {}
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задание 8: WorkManager Chain") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Заголовок
            Text(
                text = "Обработка фото",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Сжатие → Водяной знак → Загрузка",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Статус
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        hasError -> MaterialTheme.colorScheme.errorContainer
                        isWorking -> MaterialTheme.colorScheme.primaryContainer
                        resultPath != null -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentStatus,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            hasError -> MaterialTheme.colorScheme.onErrorContainer
                            isWorking -> MaterialTheme.colorScheme.onPrimaryContainer
                            resultPath != null -> MaterialTheme.colorScheme.onTertiaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    
                    if (isWorking) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        LinearProgressIndicator(
                            progress = { currentProgress / 100f },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "$currentProgress%",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    resultPath?.let { path ->
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Путь: $path",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Этапы обработки
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Этапы обработки:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    ProcessingStep(
                        number = 1,
                        title = "Сжатие фото",
                        isActive = currentStatus.contains("Сжимаем"),
                        isCompleted = currentProgress > 0 && !currentStatus.contains("Сжимаем")
                    )
                    
                    ProcessingStep(
                        number = 2,
                        title = "Водяной знак",
                        isActive = currentStatus.contains("водяной"),
                        isCompleted = currentStatus.contains("Загружаем") || resultPath != null
                    )
                    
                    ProcessingStep(
                        number = 3,
                        title = "Загрузка в облако",
                        isActive = currentStatus.contains("Загружаем"),
                        isCompleted = resultPath != null
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Кнопка запуска
            Button(
                onClick = {
                    resultPath = null
                    hasError = false
                    currentProgress = 0
                    currentStatus = "Запуск обработки..."
                    
                    // Создаем цепочку Worker'ов
                    val compressWork = OneTimeWorkRequestBuilder<CompressPhotoWorker>()
                        .build()
                    
                    val watermarkWork = OneTimeWorkRequestBuilder<WatermarkWorker>()
                        .build()
                    
                    val uploadWork = OneTimeWorkRequestBuilder<UploadPhotoWorker>()
                        .build()
                    
                    // Запускаем цепочку
                    workManager
                        .beginUniqueWork(
                            "photo_processing",
                            ExistingWorkPolicy.REPLACE,
                            compressWork
                        )
                        .then(watermarkWork)
                        .then(uploadWork)
                        .enqueue()
                    
                    workId = uploadWork.id
                },
                enabled = !isWorking,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Начать обработку")
            }
            
            if (isWorking) {
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedButton(
                    onClick = {
                        workManager.cancelUniqueWork("photo_processing")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Отменить")
                }
            }
        }
    }
}

@Composable
fun ProcessingStep(
    number: Int,
    title: String,
    isActive: Boolean,
    isCompleted: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = when {
                isCompleted -> MaterialTheme.colorScheme.primary
                isActive -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier.size(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (isCompleted) "✓" else number.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        isCompleted -> MaterialTheme.colorScheme.onPrimary
                        isActive -> MaterialTheme.colorScheme.onTertiary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = when {
                isCompleted -> MaterialTheme.colorScheme.primary
                isActive -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        
        if (isActive) {
            Spacer(modifier = Modifier.width(8.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp
            )
        }
    }
}
