package com.example.noorwidgets.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.UserPreferences
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ToolsScreen(
    app: NoorWidgetsApplication,
    prefs: UserPreferences,
    state: PrayerWidgetState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val tasbihCount by app.container.preferencesRepository.tasbihCountFlow
        .collectAsStateWithLifecycle(initialValue = 0)
    val qadaCounts by app.container.preferencesRepository.qadaCountsFlow
        .collectAsStateWithLifecycle(initialValue = emptyMap())

    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        computeQiblaBearing(prefs.latitude, prefs.longitude)
    }
    var deviceAzimuth by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnet = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMagnet = true
                    }
                }
                if (hasGravity && hasMagnet) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        deviceAzimuth = (deg + 360f) % 360f
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (accel != null && magnet != null) {
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val needleRotation = (qiblaBearing - deviceAzimuth + 360f) % 360f

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Fasting & Sunnah Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Sunnah & Fasting Tracker", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    state.sunnahFastingLabel ?: "No special Sunnah fast today — Ayyam al-Bid are the 13th, 14th & 15th of ${state.hijriMonthNameEn}.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Qibla Compass
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Qibla Compass", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Bearing from ${prefs.cityName}: ${qiblaBearing.roundToInt()}° from True North",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val primaryColor = MaterialTheme.colorScheme.primary
                val ringColor = MaterialTheme.colorScheme.outlineVariant
                Canvas(modifier = Modifier.size(160.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2.2f
                    drawCircle(color = ringColor, radius = radius, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f))
                    rotate(degrees = needleRotation, pivot = center) {
                        drawLine(
                            color = primaryColor,
                            start = center,
                            end = Offset(center.x, center.y - radius + 14f),
                            strokeWidth = 10f
                        )
                        drawCircle(color = Color(0xFFF59E0B), radius = 12f, center = Offset(center.x, center.y - radius + 14f))
                    }
                    drawCircle(color = primaryColor, radius = 8f, center = center)
                }

                Text(
                    "Keep away from metal surfaces for best magnetometer accuracy.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tasbih Counter
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Tasbih Counter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    tasbihCount.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Cycle: ${tasbihCount % 33}/33",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { scope.launch { app.container.preferencesRepository.setTasbihCount(0) } },
                        modifier = Modifier.weight(1f)
                    ) { Text("Reset") }
                    Button(
                        onClick = { scope.launch { app.container.preferencesRepository.setTasbihCount(tasbihCount + 1) } },
                        modifier = Modifier.weight(2f)
                    ) { Text("SubhanAllah (+1)") }
                }
            }
        }

        // Qada Tracker
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Qada (Missed Prayers) Counter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha").forEach { prayer ->
                    val count = qadaCounts[prayer] ?: 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(prayer, style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = { scope.launch { app.container.preferencesRepository.updateQadaCount(prayer, -1) } }) {
                                Text("−", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(count.toString(), fontWeight = FontWeight.Bold)
                            IconButton(onClick = { scope.launch { app.container.preferencesRepository.updateQadaCount(prayer, +1) } }) {
                                Text("+", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

private fun computeQiblaBearing(latDeg: Double, lonDeg: Double): Float {
    val kaabaLat = Math.toRadians(21.4225)
    val kaabaLon = Math.toRadians(39.8262)
    val userLat = Math.toRadians(latDeg)
    val userLon = Math.toRadians(lonDeg)
    val dLon = kaabaLon - userLon
    val y = sin(dLon) * cos(kaabaLat)
    val x = cos(userLat) * sin(kaabaLat) - sin(userLat) * cos(kaabaLat) * cos(dLon)
    val bearing = Math.toDegrees(atan2(y, x))
    return ((bearing + 360.0) % 360.0).toFloat()
}
