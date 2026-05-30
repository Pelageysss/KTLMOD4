package com.example.a4module.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a4module.task10.Task10Screen
import com.example.a4module.task11.Task11Screen
import com.example.a4module.task12.Task12Screen
import com.example.a4module.task13.Task13Screen
import com.example.a4module.task14.Task14Screen
import com.example.a4module.task3.Task3Screen
import com.example.a4module.task4.Task4Screen
import com.example.a4module.task5.Task5Screen
import com.example.a4module.task6.Task6Screen
import com.example.a4module.task7.Task7Screen
import com.example.a4module.task8.Task8Screen
import com.example.a4module.task9.Task9Screen

/**
 * Навигация приложения
 */

sealed class Screen(val route: String, val title: String, val description: String) {
    object Home : Screen("home", "Главная", "Список заданий")
    object Task3 : Screen("task3", "Задание 3", "Поиск GitHub репозиториев с debounce")
    object Task4 : Screen("task4", "Задание 4", "Социальная лента с постами")
    object Task5 : Screen("task5", "Задание 5", "Foreground Service - Счётчик времени")
    object Task6 : Screen("task6", "Задание 6", "Background Service - Таймер")
    object Task7 : Screen("task7", "Задание 7", "Bind Service - Случайные числа")
    object Task8 : Screen("task8", "Задание 8", "WorkManager - Цепочка обработки фото")
    object Task9 : Screen("task9", "Задание 9", "WorkManager - Параллельная загрузка погоды")
    object Task10 : Screen("task10", "Задание 10", "Геолокация и геокодирование")
    object Task11 : Screen("task11", "Задание 11", "AlarmManager - Напоминание о таблетке")
    object Task12 : Screen("task12", "Задание 12", "Cold Flow - Факты о животных")
    object Task13 : Screen("task13", "Задание 13", "StateFlow - Курс валют")
    object Task14 : Screen("task14", "Задание 14", "Компас с сенсорами")
}

val allTasks = listOf(
    Screen.Task3,
    Screen.Task4,
    Screen.Task5,
    Screen.Task6,
    Screen.Task7,
    Screen.Task8,
    Screen.Task9,
    Screen.Task10,
    Screen.Task11,
    Screen.Task12,
    Screen.Task13,
    Screen.Task14
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Task3.route) { Task3Screen() }
        composable(Screen.Task4.route) { Task4Screen() }
        composable(Screen.Task5.route) { Task5Screen() }
        composable(Screen.Task6.route) { Task6Screen() }
        composable(Screen.Task7.route) { Task7Screen() }
        composable(Screen.Task8.route) { Task8Screen() }
        composable(Screen.Task9.route) { Task9Screen() }
        composable(Screen.Task10.route) { Task10Screen() }
        composable(Screen.Task11.route) { Task11Screen() }
        composable(Screen.Task12.route) { Task12Screen() }
        composable(Screen.Task13.route) { Task13Screen() }
        composable(Screen.Task14.route) { Task14Screen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Модуль 4 - Практические задания") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Выберите задание:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Консольные задания (1-2)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Задания 1 и 2 — консольные программы на Kotlin.\nИх код находится в пакетах task1 и task2.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
            
            items(allTasks) { screen ->
                TaskCard(
                    screen = screen,
                    onClick = { navController.navigate(screen.route) }
                )
            }
        }
    }
}

@Composable
fun TaskCard(
    screen: Screen,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = screen.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = screen.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
