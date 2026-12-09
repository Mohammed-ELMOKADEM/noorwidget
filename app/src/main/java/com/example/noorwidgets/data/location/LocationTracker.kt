package com.example.noorwidgets.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class DetectedLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val countryCode: String
)

class LocationTracker(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Result<DetectedLocation> = withContext(Dispatchers.IO) {
        runCatching {
            val tokenSource = CancellationTokenSource()
            val location = fusedClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                .await()
                ?: fusedClient.lastLocation.await()
                ?: error("Unable to determine device location.")

            val (city, countryCode) = reverseGeocode(location.latitude, location.longitude)
            DetectedLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                cityName = city,
                countryCode = countryCode
            )
        }
    }

    private suspend fun reverseGeocode(lat: Double, lon: Double): Pair<String, String> {
        if (!Geocoder.isPresent()) return "Current Location" to ""
        val geocoder = Geocoder(context, Locale.getDefault())

        val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(lat, lon, 1) { addresses ->
                    cont.resume(addresses.firstOrNull())
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocation(lat, lon, 1)?.firstOrNull() }.getOrNull()
        }

        val city = address?.locality
            ?: address?.subAdminArea
            ?: address?.adminArea
            ?: "Current Location"
        val country = address?.countryCode ?: ""
        return city to country
    }
}
