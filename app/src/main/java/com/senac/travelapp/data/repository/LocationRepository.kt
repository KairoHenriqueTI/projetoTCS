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
import kotlin.coroutines.resume

// Representa os dados usados por LocationInfo.
data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val city: String?
)

// Centraliza as operacoes de dados relacionadas a LocationRepository.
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


    // Busca a localizacao atual e tenta identificar a cidade pelo Geocoder.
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

        return LocationInfo(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracy = location.accuracy,
            city = city
        )
    }

    // Recupera a ultima localizacao conhecida sem forcar nova leitura do GPS.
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

    // Solicita uma unica localizacao atual com timeout para evitar espera infinita.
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

    // Usa o LocationManager tradicional quando o Fused Location falha.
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

    // Converte latitude e longitude em nome de cidade usando o Geocoder do Android.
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

    // Emite atualizacoes continuas de localizacao enquanto houver observadores ativos.
    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    fun locationFlow(): Flow<Location> = callbackFlow {
        val callback = object : LocationCallback() {
            // Recebe a nova localizacao entregue pelo Fused Location Provider.
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { trySend(it) }
            }
        }
        fusedClient.requestLocationUpdates(locationRequest, callback, Looper.getMainLooper())
        awaitClose { fusedClient.removeLocationUpdates(callback) }
    }.flowOn(Dispatchers.IO)

    // Emite localizacao junto com a cidade resolvida pelo Geocoder.
    @RequiresPermission(anyOf = [
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ])
    fun locationWithCityFlow(): Flow<LocationInfo> =
        locationFlow()
            .map { location ->
                val city = getCityFromCoordinates(location.latitude, location.longitude)
                LocationInfo(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    city = city
                )
            }
            .distinctUntilChangedBy { it.city }
}
