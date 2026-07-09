package com.senac.travelapp.data.repository

import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.coroutines.resume

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val city: String?
)

class LocationRepository(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    private val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        10_000L
    ).apply {
        setMinUpdateDistanceMeters(10f)
        setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
        setWaitForAccurateLocation(true)
    }.build()


    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    suspend fun getCurrentLocationInfo(): LocationInfo? {
        Log.d("LocationRepo", "Solicitando localização atual...")
        
        // 1. Tentar Fused Location
        var location = getLastKnownLocation() ?: requestSingleLocation()
        
        // 2. Fallback para LocationManager (GPS/Network tradicional)
        if (location == null) {
            Log.d("LocationRepo", "Fused falhou, tentando LocationManager...")
            location = getFallbackLocation()
        }
        
        if (location == null) {
            Log.w("LocationRepo", "Falha total ao obter localização")
            return null
        }

        Log.d("LocationRepo", "Localização encontrada: ${location.latitude}, ${location.longitude}")
        
        val city = getCityFromCoordinates(location.latitude, location.longitude)
            ?: findNearestCity(location.latitude, location.longitude)
            
        return LocationInfo(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracy = location.accuracy,
            city = city
        )
    }

    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    private suspend fun getLastKnownLocation(): Location? = withTimeoutOrNull(2_000L) {
        suspendCancellableCoroutine { continuation ->
            fusedClient.lastLocation
                .addOnSuccessListener { continuation.resume(it) }
                .addOnFailureListener { continuation.resume(null) }
        }
    }

    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    private suspend fun requestSingleLocation(): Location? = withTimeoutOrNull(15_000L) {
        suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellation.token)
                .addOnSuccessListener { continuation.resume(it) }
                .addOnFailureListener { continuation.resume(null) }
            continuation.invokeOnCancellation { cancellation.cancel() }
        }
    }

    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    private fun getFallbackLocation(): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return try {
            val gpsLoc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val netLoc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            
            if (gpsLoc != null && netLoc != null) {
                if (gpsLoc.time > netLoc.time) gpsLoc else netLoc
            } else {
                gpsLoc ?: netLoc
            }
        } catch (e: Exception) {
            Log.e("LocationRepo", "Erro no fallback LocationManager", e)
            null
        }
    }

    private val brazilianCities = listOf(
        Pair("Blumenau", Pair(-26.9194, -49.0661)),
        Pair("Florianópolis", Pair(-27.5954, -48.5480)),
        Pair("São Paulo", Pair(-23.5505, -46.6333)),
        Pair("Rio de Janeiro", Pair(-22.9068, -43.1729)),
        Pair("Curitiba", Pair(-25.4284, -49.2733)),
        Pair("Porto Alegre", Pair(-30.0346, -51.2177)),
        Pair("Joinville", Pair(-26.3044, -48.8487)),
        Pair("Itajaí", Pair(-26.9078, -48.6619)),
        Pair("Balneário Camboriú", Pair(-26.9908, -48.6348)),
        Pair("Brusque", Pair(-27.0983, -48.9169)),
        Pair("Chapecó", Pair(-27.1005, -52.6150)),
        Pair("Criciúma", Pair(-28.6775, -49.3700)),
        Pair("Lages", Pair(-27.8153, -50.3266)),
        Pair("Belo Horizonte", Pair(-19.9167, -43.9345)),
        Pair("Salvador", Pair(-12.9714, -38.5014)),
        Pair("Brasília", Pair(-15.7801, -47.9292)),
        Pair("Manaus", Pair(-3.1190, -60.0217)),
        Pair("Fortaleza", Pair(-3.7172, -38.5433)),
        Pair("Recife", Pair(-8.0476, -34.8770)),
        Pair("Goiânia", Pair(-16.6869, -49.2648))
    )

    private suspend fun getCityFromCoordinates(
        latitude: Double,
        longitude: Double
    ): String? = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            var result: String? = null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val latch = CountDownLatch(1)
                geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                    val addr = addresses.firstOrNull()
                    result = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                    latch.countDown()
                }
                latch.await(5, TimeUnit.SECONDS)
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                val addr = addresses?.firstOrNull()
                result = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
            }
            result
        } catch (e: Exception) {
            Log.e("LocationRepo", "Erro Geocoder: ${e.message}")
            null
        }
    }

    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    fun locationFlow(): Flow<Location> = callbackFlow {
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { trySend(it) }
            }
        }
        fusedClient.requestLocationUpdates(locationRequest, callback, Looper.getMainLooper())
        awaitClose { fusedClient.removeLocationUpdates(callback) }
    }.flowOn(Dispatchers.IO)

    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    fun locationWithCityFlow(): Flow<LocationInfo> =
        locationFlow()
            .map { location ->
                val city = getCityFromCoordinates(location.latitude, location.longitude)
                    ?: findNearestCity(location.latitude, location.longitude)
                LocationInfo(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    city = city
                )
            }
            .distinctUntilChangedBy { it.city }

    private fun findNearestCity(lat: Double, lng: Double): String {
        return brazilianCities.minByOrNull { (_, coords) ->
            haversineDistance(lat, lng, coords.first, coords.second)
        }?.first ?: "Desconhecida"
    }

    private fun haversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
