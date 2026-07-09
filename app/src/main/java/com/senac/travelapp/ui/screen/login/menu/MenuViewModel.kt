package com.senac.travelapp.ui.screen.login.menu

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.senac.travelapp.UserSession
import com.senac.travelapp.data.local.AppDatabase
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.data.repository.LocationRepository
import com.senac.travelapp.data.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Guarda o estado exibido pela tela relacionada a MenuUiState.
data class MenuUiState(
    val currentCity: String? = null,
    val currentTrip: TripEntity? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isLoadingLocation: Boolean = false,
    val locationError: String? = null
)

// Controla o estado e as acoes da tela relacionada a MenuViewModel.
class MenuViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration().build()

    private val tripRepository = TripRepository(db.tripDao())
    private val locationRepository = LocationRepository(application)

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState

    // Busca a localizacao atual e identifica a viagem em andamento.
    fun loadLocationAndTrip() {
        val hasPermission = ContextCompat.checkSelfPermission(
            getApplication(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    getApplication(),
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            _uiState.value = _uiState.value.copy(locationError = "Sem permissão de GPS")
            return
        }

        _uiState.value = _uiState.value.copy(isLoadingLocation = true)

        viewModelScope.launch {
            // Observa a localização em tempo real. Assim que o GPS fixar, a UI atualiza.
            locationRepository.locationWithCityFlow().collectLatest { info ->
                Log.d("MenuViewModel", "GPS Fix: ${info.latitude}, ${info.longitude} em ${info.city}")
                
                val trips = tripRepository.getTripsByUser(UserSession.userId)
                
                // Tenta encontrar a viagem
                val validTrip = trips.firstOrNull { trip ->
                    val cityMatches = info.city?.let { matchesDestination(trip.destination, it) } ?: false
                    cityMatches && isWithinDateRange(trip.startDate, trip.endDate)
                } ?: trips.firstOrNull { isWithinDateRange(it.startDate, it.endDate) }

                _uiState.value = _uiState.value.copy(
                    isLoadingLocation = false,
                    currentCity = info.city ?: "Local desconhecido",
                    currentTrip = validTrip,
                    latitude = info.latitude,
                    longitude = info.longitude,
                    locationError = null
                )
            }
        }
    }

    // Executa a acao principal de matchesDestination.
    private fun matchesDestination(destination: String, city: String): Boolean {
        val normalizedDest = normalizeText(destination)
        val normalizedCity = normalizeText(city)
        return normalizedDest.contains(normalizedCity) || normalizedCity.contains(normalizedDest)
    }

    // Executa a acao principal de normalizeText.
    private fun normalizeText(value: String): String {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
            .trim()
    }

    // Executa a acao principal de isWithinDateRange.
    private fun isWithinDateRange(startDate: String, endDate: String): Boolean {
        return try {
            val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val today = LocalDate.now()
            val start = LocalDate.parse(startDate, fmt)
            val end = LocalDate.parse(endDate, fmt)
            // Para facilitar o mapa aparecer, incluímos viagens que começam hoje ou já estão rolando
            !today.isBefore(start) && !today.isAfter(end)
        } catch (e: Exception) {
            Log.e("MenuViewModel", "Erro data: ${e.message}")
            false
        }
    }
}
