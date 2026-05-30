package com.example.a4module.task14

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * Задание 14: Компас с сенсорами
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task14Screen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    
    val rotationVectorSensor = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    
    val sensorEventListener = remember {
        object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientationAngles = FloatArray(3)
            
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    SensorManager.getOrientation(rotationMatrix, orientationAngles)
                    
                    // Конвертируем радианы в градусы
                    azimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                    if (azimuth < 0) {
                        azimuth += 360f
                    }
                }
            }
            
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
    }
    
    // Управление жизненным циклом сенсора
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (rotationVectorSensor != null) {
                        sensorManager.registerListener(
                            sensorEventListener,
                            rotationVectorSensor,
                            SensorManager.SENSOR_DELAY_GAME
                        )
                    } else {
                        hasSensor = false
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    sensorManager.unregisterListener(sensorEventListener)
                }
                else -> {}
            }
        }
        
        lifecycleOwner.lifecycle.addObserver(observer)
        
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.unregisterListener(sensorEventListener)
        }
    }
    
    // Анимация поворота стрелки
    val animatedAzimuth by animateFloatAsState(
        targetValue = azimuth,
        animationSpec = tween(durationMillis = 100),
        label = "azimuth_animation"
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задание 14: Компас") },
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
            if (!hasSensor) {
                // Сообщение об ошибке
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = "Устройство не поддерживает датчик ориентации",
                        modifier = Modifier.padding(24.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Заголовок
                Text(
                    text = "Компас",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Компас
                Box(
                    modifier = Modifier.size(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CompassView(azimuth = animatedAzimuth)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Азимут
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Азимут",
                            style = MaterialTheme.typography.labelLarge
                        )
                        
                        Text(
                            text = "${azimuth.toInt()}°",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Text(
                            text = getDirectionName(azimuth),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Компонент компаса
 */
@Composable
fun CompassView(azimuth: Float) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurfaceVariant
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = minOf(centerX, centerY) - 20f
        
        // Фон компаса
        drawCircle(
            color = surfaceColor,
            radius = radius,
            center = Offset(centerX, centerY)
        )
        
        // Внешний круг
        drawCircle(
            color = primaryColor,
            radius = radius,
            center = Offset(centerX, centerY),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
        )
        
        // Метки направлений
        val directions = listOf("N", "E", "S", "W")
        val angles = listOf(0f, 90f, 180f, 270f)
        
        // Стрелка компаса (поворачивается в противоположную сторону азимута)
        rotate(degrees = -azimuth, pivot = Offset(centerX, centerY)) {
            // Красная часть (север)
            val northPath = Path().apply {
                moveTo(centerX, centerY - radius * 0.7f)
                lineTo(centerX - 20f, centerY)
                lineTo(centerX + 20f, centerY)
                close()
            }
            drawPath(northPath, Color.Red)
            
            // Серая часть (юг)
            val southPath = Path().apply {
                moveTo(centerX, centerY + radius * 0.7f)
                lineTo(centerX - 20f, centerY)
                lineTo(centerX + 20f, centerY)
                close()
            }
            drawPath(southPath, Color.Gray)
            
            // Центральный круг
            drawCircle(
                color = onSurfaceColor,
                radius = 15f,
                center = Offset(centerX, centerY)
            )
        }
    }
}

/**
 * Получение названия направления по азимуту
 */
private fun getDirectionName(azimuth: Float): String {
    return when {
        azimuth >= 337.5 || azimuth < 22.5 -> "Север (N)"
        azimuth >= 22.5 && azimuth < 67.5 -> "Северо-восток (NE)"
        azimuth >= 67.5 && azimuth < 112.5 -> "Восток (E)"
        azimuth >= 112.5 && azimuth < 157.5 -> "Юго-восток (SE)"
        azimuth >= 157.5 && azimuth < 202.5 -> "Юг (S)"
        azimuth >= 202.5 && azimuth < 247.5 -> "Юго-запад (SW)"
        azimuth >= 247.5 && azimuth < 292.5 -> "Запад (W)"
        azimuth >= 292.5 && azimuth < 337.5 -> "Северо-запад (NW)"
        else -> "Неизвестно"
    }
}
