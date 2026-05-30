package com.example.a4module.task12

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Задание 12: Cold Flow - Генератор случайных фактов о животных
 */

// Список фактов о животных
val animalFacts = listOf(
    "Коровы могут спать стоя, но видят сны только лёжа.",
    "У осьминога три сердца и голубая кровь.",
    "Слоны — единственные животные, которые не умеют прыгать.",
    "Язык синего кита весит столько же, сколько слон.",
    "Крокодилы не могут высовывать язык.",
    "У жирафа такое же количество шейных позвонков, как у человека — 7.",
    "Дельфины спят с одним открытым глазом.",
    "Муравьи никогда не спят.",
    "Страус может бегать быстрее лошади.",
    "Кошки проводят 70% своей жизни во сне.",
    "У морских коньков потомство вынашивает самец.",
    "Пчёлы могут узнавать человеческие лица.",
    "Собаки понимают около 250 слов и жестов.",
    "Фламинго розовые из-за креветок в их рационе.",
    "Коалы спят до 22 часов в сутки."
)

/**
 * ViewModel для генератора фактов
 */
class Task12ViewModel : ViewModel() {
    
    private var _currentFact = mutableStateOf<String?>(null)
    val currentFact: String? get() = _currentFact.value
    
    private var _isLoading = mutableStateOf(false)
    val isLoading: Boolean get() = _isLoading.value
    
    /**
     * Cold Flow - генерирует случайный факт
     * Каждый collect запускает генерацию заново
     */
    fun getRandomFact(): Flow<String> = flow {
        // Случайная задержка 1.5-3 секунды для имитации загрузки
        delay(Random.nextLong(1500, 3000))
        
        // Выбираем случайный факт
        val fact = animalFacts.random()
        emit(fact)
    }
    
    /**
     * Запуск генерации нового факта
     */
    fun generateNewFact() {
        viewModelScope.launch {
            _isLoading.value = true
            getRandomFact().collect { fact ->
                _currentFact.value = fact
                _isLoading.value = false
            }
        }
    }
}

/**
 * Экран генератора фактов о животных
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task12Screen(
    viewModel: Task12ViewModel = viewModel()
) {
    val currentFact = viewModel.currentFact
    val isLoading = viewModel.isLoading
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задание 12: Cold Flow") },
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
                text = "Факты о животных",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Cold Flow генерирует новый факт при каждом нажатии",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Карточка с фактом
            AnimatedContent(
                targetState = currentFact to isLoading,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "fact_animation"
            ) { (fact, loading) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            loading -> MaterialTheme.colorScheme.surfaceVariant
                            fact != null -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            loading -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator()
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Загрузка факта...",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                            fact != null -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "🐾",
                                        style = MaterialTheme.typography.displayMedium
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = fact,
                                        style = MaterialTheme.typography.titleLarge,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = "Нажмите кнопку для получения факта",
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Кнопка
            Button(
                onClick = { viewModel.generateNewFact() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (currentFact == null) "Новый факт!" else "Ещё факт!",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Информация
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(
                    text = "Всего фактов в базе: ${animalFacts.size}",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}
