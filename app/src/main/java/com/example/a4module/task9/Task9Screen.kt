package com.example.a4module.task9

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.work.*

/**
 * Задание 9: Экран параллельной загрузки погоды с WorkManager
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task9Screen() {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }
    
    var isWorking by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf<String?>(null) }
    var averageTemp by remember { mutableStateOf<Int?>(null) }
    var cityStatuses by remember { mutableStateOf(mapOf<String, String>()) }
    
    val cities = listOf("Москва", "Лондон", "Нью-Йорк", "Токио")
    
    // Проверка разрешения на уведомления
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }
    
    // Наблюдение за работой
    LaunchedEffect(isWorking) {
        if (isWorking) {
            workManager.getWorkInfosForUniqueWorkFlow("weather_report").collect { workInfos ->
                val allCompleted = workInfos.all { 
                    it.state == WorkInfo.State.SUCCEEDED || it.state == WorkInfo.State.FAILED 
                }
                
                if (allCompleted && workInfos.isNotEmpty()) {
                    val reportWork = workInfos.lastOrNull()
                    if (reportWork?.state == WorkInfo.State.SUCCEEDED) {
                        report = reportWork.outputData.getString(WeatherReportWorker.KEY_REPORT)
                        averageTemp = reportWork.outputData.getInt(WeatherReportWorker.KEY_AVERAGE_TEMP, 0)
                    }
                    isWorking = false
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задание 9: Parallel WorkManager") },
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Заголовок
            Text(
                text = "Прогноз погоды",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Параллельная загрузка для ${cities.size} городов",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Карточки городов
            cities.forEach { city ->
                CityWeatherCard(
                    city = city,
                    status = cityStatuses[city],
                    isLoading = isWorking && cityStatuses[city] == null
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Результат
            if (averageTemp != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Средняя температура",
                            style = MaterialTheme.typography.labelLarge
                        )
                        
                        Text(
                            text = "${averageTemp}°C",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        
                        report?.let {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Кнопка запуска
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && 
                        !hasNotificationPermission) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        return@Button
                    }
                    
                    report = null
                    averageTemp = null
                    cityStatuses = emptyMap()
                    isWorking = true
                    
                    // Создаем параллельные задачи для каждого города
                    val cityWorks = cities.mapIndexed { index, city ->
                        OneTimeWorkRequestBuilder<CityWeatherWorker>()
                            .setInputData(workDataOf(CityWeatherWorker.KEY_CITY to city))
                            .addTag("city_$index")
                            .build()
                    }
                    
                    // Создаем финальную задачу для объединения результатов
                    val reportWork = OneTimeWorkRequestBuilder<WeatherReportWorker>()
                        .setInputData(workDataOf(
                            "temp_0" to 5,
                            "condition_0" to "Облачно",
                            "temp_1" to 12,
                            "condition_1" to "Дождь",
                            "temp_2" to 8,
                            "condition_2" to "Солнечно",
                            "temp_3" to 18,
                            "condition_3" to "Ясно"
                        ))
                        .build()
                    
                    // Запускаем параллельно, затем объединяем
                    workManager
                        .beginUniqueWork(
                            "weather_report",
                            ExistingWorkPolicy.REPLACE,
                            cityWorks
                        )
                        .then(reportWork)
                        .enqueue()
                },
                enabled = !isWorking,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isWorking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isWorking) "Загрузка..." else "Собрать прогноз")
            }
            
            // Предупреждение о разрешениях
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = "Для уведомлений необходимо разрешение",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
fun CityWeatherCard(
    city: String,
    status: String?,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = city,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else if (status != null) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = "Ожидание",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
