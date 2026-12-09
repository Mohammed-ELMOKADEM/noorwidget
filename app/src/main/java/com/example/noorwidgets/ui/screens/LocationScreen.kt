package com.example.noorwidgets.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.location.CityDatabase
import com.example.noorwidgets.data.model.UserPreferences
import com.example.noorwidgets.widget.WidgetUpdater
import kotlinx.coroutines.launch

@Composable
fun LocationScreen(
    app: NoorWidgetsApplication,
    prefs: UserPreferences,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var manualCity by remember(prefs.cityName) { mutableStateOf(prefs.cityName) }
    var manualLat by remember(prefs.latitude) { mutableStateOf(prefs.latitude.toString()) }
    var manualLon by remember(prefs.longitude) { mutableStateOf(prefs.longitude.toString()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isDetecting by remember { mutableStateOf(false) }

    val matchingCities = remember(searchQuery) {
        CityDatabase.search(context, searchQuery).take(15)
    }

    suspend fun applyLocation(
        lat: Double,
        lon: Double,
        city: String,
        countryCode: String
    ) {
        app.container.preferencesRepository.updateLocation(
            latitude = lat,
            longitude = lon,
            cityName = city,
            countryCode = countryCode
        )
        if (countryCode.isNotBlank()) {
            val suggestedMethod = CityDatabase.defaultMethodForCountry(countryCode)
            app.container.preferencesRepository.updateCalculationSettings(
                calculationMethod = suggestedMethod,
                madhab = prefs.madhab,
                highLatitudeRule = prefs.highLatitudeRule
            )
        }
        WidgetUpdater.updateAllWidgets(app)
        app.container.alarmScheduler.scheduleNextFromPreferences()
        statusMessage = "Location updated to $city"
    }

    fun detectGps() {
        isDetecting = true
        statusMessage = null
        scope.launch {
            val result = app.container.locationTracker.getCurrentLocation()
            isDetecting = false
            result.onSuccess { detected ->
                applyLocation(
                    lat = detected.latitude,
                    lon = detected.longitude,
                    city = detected.cityName,
                    countryCode = detected.countryCode
                )
            }.onFailure { err ->
                statusMessage = err.message ?: "Failed to detect location"
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            detectGps()
        } else {
            statusMessage = "Location permission denied. Select a city offline below."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${prefs.cityName}${if (prefs.countryCode.isNotBlank()) " (${prefs.countryCode})" else ""}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "Coordinates: ${"%.4f".format(prefs.latitude)}, ${"%.4f".format(prefs.longitude)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        val hasFine = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val hasCoarse = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasFine || hasCoarse) {
                            detectGps()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    },
                    enabled = !isDetecting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isDetecting) "Detecting GPS..." else "Detect Current Location (GPS)")
                }

                statusMessage?.let { msg ->
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Offline City Search
        Text("Offline World Cities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search city or country code (e.g. MA, Paris)...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                matchingCities.forEachIndexed { index, city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    applyLocation(city.latitude, city.longitude, city.name, city.countryCode)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${city.name}, ${city.countryCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "${"%.2f".format(city.latitude)}, ${"%.2f".format(city.longitude)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (index < matchingCities.lastIndex) {
                        HorizontalDivider()
                    }
                }
            }
        }

        // Manual Coordinates
        Text("Manual Coordinates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = manualCity,
            onValueChange = { manualCity = it },
            label = { Text("City Label") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = manualLat,
                onValueChange = { manualLat = it },
                label = { Text("Latitude") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = manualLon,
                onValueChange = { manualLon = it },
                label = { Text("Longitude") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedButton(
            onClick = {
                val lat = manualLat.toDoubleOrNull()
                val lon = manualLon.toDoubleOrNull()
                if (lat == null || lon == null || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
                    statusMessage = "Enter valid latitude (-90..90) and longitude (-180..180)."
                } else {
                    scope.launch {
                        applyLocation(
                            lat = lat,
                            lon = lon,
                            city = manualCity.ifBlank { "Custom Location" },
                            countryCode = ""
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Manual Coordinates")
        }

        Spacer(Modifier.height(12.dp))
    }
}
