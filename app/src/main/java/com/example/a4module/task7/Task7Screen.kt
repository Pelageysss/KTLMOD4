package com.example.a4module.task7

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Задание 7: Экран со случайными числами от Bind Service
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task7Screen() {
    val context = LocalContext.current
    
    var service by remember { mutableStateOf<RandomNumberService?>(null) }
    var isBound by remember { mutableStateOf(false) }
    
    val randomNumber = service?.randomNumber?.collectAsState()?.value ?: 0
    val isGenerating = service?.isGenerating?.collectAsState()?.value ?: false
    
    val serviceConnection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                val localBinder = binder as RandomNumberService.RandomNumberBinder
                service = localBinder.getService()
                isBound = true
            }
            
            override fun onServiceDisconnected(name: ComponentName?) {
                service = null
                isBound = false
            }
        }
    }
    
    // Отключение при выходе с экрана
    DisposableEffect(Unit) {
        onDispose {
            if (isBound) {
                context.unbindService(serviceConnection)
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задание 7: Bind Service") },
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
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Заголовок
            Text(
                text = "Генератор случайных чисел",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Bind Service генерирует число каждую секунду",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Отображение числа
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isBound) 
                        MaterialTheme.colorScheme.secondaryContainer 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBound) randomNumber.toString() else "—",
                        fontSize = 96.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBound)
                            MaterialTheme.colorScheme.onSecondaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Индикатор состояния
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        
                        Text(
                            text = when {
                                !isBound -> "Сервис не подключен"
                                isGenerating -> "Генерация..."
                                else -> "Ожидание"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isBound)
                                MaterialTheme.colorScheme.secondary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Кнопки управления
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        val intent = Intent(context, RandomNumberService::class.java)
                        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
                    },
                    enabled = !isBound,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Подключиться")
                }
                
                Button(
                    onClick = {
                        if (isBound) {
                            context.unbindService(serviceConnection)
                            service = null
                            isBound = false
                        }
                    },
                    enabled = isBound,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Отключиться")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Информация
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(
                    text = "Диапазон чисел: 0 — 100\nОбновление: каждую секунду",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}
