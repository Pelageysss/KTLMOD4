package com.example.a4module.task10

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Задание 10: Определение местоположения и обратное геокодирование
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Task10Screen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var address by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Проверка разрешений
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задание 10: Геолокация") },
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
                text = "Мой адрес",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Карточка с результатом
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        errorMessage != null -> MaterialTheme.colorScheme.errorContainer
                        address != null -> MaterialTheme.colorScheme.primaryContainer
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
                    if (isLoading) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Определение местоположения...")
                    } else if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                    } else if (address != null) {
                        Text(
                            text = address!!,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        HorizontalDivider()
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Координаты
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Широта",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "%.6f".format(latitude),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Долгота",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "%.6f".format(longitude),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Нажмите кнопку для определения адреса",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Кнопка
            Button(
                onClick = {
                    if (!hasLocationPermission) {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    } else {
                        scope.launch {
                            getLocationAndAddress(
                                context = context,
                                onLoading = { isLoading = it },
                                onResult = { lat, lng, addr ->
                                    latitude = lat
                                    longitude = lng
                                    address = addr
                                    errorMessage = null
                                },
                                onError = { error ->
                                    errorMessage = error
                                    address = null
                                }
                            )
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (hasLocationPermission) "Получить мой адрес" else "Разрешить доступ к геолокации")
            }
            
            // Предупреждение о разрешениях
            if (!hasLocationPermission) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Text(
                        text = "Для определения адреса необходим доступ к геолокации",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun getLocationAndAddress(
    context: Context,
    onLoading: (Boolean) -> Unit,
    onResult: (Double, Double, String) -> Unit,
    onError: (String) -> Unit
) {
    onLoading(true)
    
    try {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        val cancellationTokenSource = CancellationTokenSource()
        
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                val lat = location.latitude
                val lng = location.longitude
                
                // Обратное геокодирование
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        geocoder.getFromLocation(lat, lng, 1) { addresses ->
                            if (addresses.isNotEmpty()) {
                                val address = addresses[0]
                                val addressText = buildString {
                                    address.thoroughfare?.let { append(it) }
                                    address.subThoroughfare?.let { append(", $it") }
                                    appendLine()
                                    address.locality?.let { append(it) }
                                    address.adminArea?.let { append(", $it") }
                                    appendLine()
                                    address.countryName?.let { append(it) }
                                }
                                onResult(lat, lng, addressText.trim())
                            } else {
                                onResult(lat, lng, "Адрес не найден")
                            }
                            onLoading(false)
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(lat, lng, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val address = addresses[0]
                            val addressText = buildString {
                                address.thoroughfare?.let { append(it) }
                                address.subThoroughfare?.let { append(", $it") }
                                appendLine()
                                address.locality?.let { append(it) }
                                address.adminArea?.let { append(", $it") }
                                appendLine()
                                address.countryName?.let { append(it) }
                            }
                            onResult(lat, lng, addressText.trim())
                        } else {
                            onResult(lat, lng, "Адрес не найден")
                        }
                        onLoading(false)
                    }
                } catch (e: Exception) {
                    onResult(lat, lng, "Ошибка геокодирования: ${e.message}")
                    onLoading(false)
                }
            } else {
                onError("Не удалось получить местоположение")
                onLoading(false)
            }
        }.addOnFailureListener { e ->
            onError("Ошибка: ${e.message}")
            onLoading(false)
        }
    } catch (e: Exception) {
        onError("Ошибка: ${e.message}")
        onLoading(false)
    }
}
