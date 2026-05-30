package com.example.a4module.task13

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Задание 13: StateFlow - Живой курс валют
 */

/**
 * ViewModel для курса валют с StateFlow
 */
class Task13ViewModel : ViewModel() {
    
    // StateFlow для текущего курса
    private val _exchangeRate = MutableStateFlow(90.0)
    val exchangeRate: StateFlow<Double> = _exchangeRate.asStateFlow()
    
    // StateFlow для предыдущего курса (для отображения изменения)
    private val _previousRate = MutableStateFlow(90.0)
    val previousRate: StateFlow<Double> = _previousRate.asStateFlow()
    
    // StateFlow для времени последнего обновления
    private val _lastUpdateTime = MutableStateFlow(System.currentTimeMillis())
    val lastUpdateTime: StateFlow<Long> = _lastUpdateTime.asStateFlow()
    
    init {
        // Запускаем автоматическое обновление каждые 5 секунд
        startAutoUpdate()
    }
    
    /**
     * Автоматическое обновление курса каждые 5 секунд
     */
    private fun startAutoUpdate() {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                generateNewRate()
            }
        }
    }
    
    /**
     * Генерация нового курса
     */
    fun generateNewRate() {
        _previousRate.value = _exchangeRate.value
        
        // Генерируем случайное изменение ±2.0
        val change = Random.nextDouble(-2.0, 2.0)
        val newRate = (_exchangeRate.value + change).coerceIn(85.0, 95.0)
        
        _exchangeRate.value = newRate
        _lastUpdateTime.value = System.currentTimeMillis()
    }
    
    /**
     * Принудительное обновление курса
     */
    fun forceUpdate() {
        generateNewRate()
    }
}

/**
 * Экран курса валют
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task13Screen(
    viewModel: Task13ViewModel = viewModel()
) {
    val exchangeRate by viewModel.exchangeRate.collectAsState()
    val previousRate by viewModel.previousRate.collectAsState()
    val lastUpdateTime by viewModel.lastUpdateTime.collectAsState()
    
    val rateChange = exchangeRate - previousRate
    val isUp = rateChange > 0
    val isDown = rateChange < 0
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задание 13: StateFlow") },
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
                text = "Курс USD/RUB",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Обновляется каждые 5 секунд",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Карточка с курсом
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Курс
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "%.2f".format(exchangeRate),
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Text(
                            text = " ₽",
                            fontSize = 32.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Изменение курса
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                isUp -> Icons.Default.KeyboardArrowUp
                                isDown -> Icons.Default.KeyboardArrowDown
                                else -> Icons.Default.KeyboardArrowUp
                            },
                            contentDescription = null,
                            tint = when {
                                isUp -> Color(0xFF4CAF50)
                                isDown -> Color(0xFFF44336)
                                else -> Color.Gray
                            },
                            modifier = Modifier.size(32.dp)
                        )
                        
                        Text(
                            text = "%+.2f".format(rateChange),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isUp -> Color(0xFF4CAF50)
                                isDown -> Color(0xFFF44336)
                                else -> Color.Gray
                            }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Время обновления
                    Text(
                        text = "Обновлено: ${formatTime(lastUpdateTime)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Индикатор автообновления
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Автообновление активно",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Кнопка обновления
            Button(
                onClick = { viewModel.forceUpdate() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Обновить сейчас")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Информация
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(
                    text = "StateFlow сохраняет значение при повороте экрана",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

/**
 * Форматирование времени
 */
private fun formatTime(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
    return format.format(date)
}
