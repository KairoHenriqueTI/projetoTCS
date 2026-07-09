package com.senac.travelapp.ui.screen.login.itinerary

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.senac.travelapp.UserSession
import com.senac.travelapp.data.local.AppDatabase
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.data.repository.ItineraryRepository
import com.senac.travelapp.data.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Guarda o estado exibido pela tela relacionada a ItineraryUiState.
data class ItineraryUiState(
    val trips: List<TripEntity> = emptyList(),
    val selectedTripId: Int? = null,
    val selectedTripTitle: String = "",
    val interests: String = "principais pontos turísticos, gastronomia, transporte e melhores horários",
    val isLoading: Boolean = false,
    val itineraryResult: String? = null,
    val isReadingItinerary: Boolean = false,
    val savedItineraries: Map<Int, String> = emptyMap(),
    val errorMessage: String = ""
)

// Controla o estado e as acoes da tela relacionada a ItineraryViewModel.
class ItineraryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).build()

    private val itineraryRepository = ItineraryRepository()
    private val tripRepository = TripRepository(db.tripDao())
    private val prefs = application.getSharedPreferences("saved_itineraries", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(ItineraryUiState())
    val uiState: StateFlow<ItineraryUiState> = _uiState

    // Atualiza o campo de estado relacionado a onInterestsChange.
    fun onInterestsChange(v: String) { _uiState.value = _uiState.value.copy(interests = v, errorMessage = "") }

    // Carrega as viagens do usuario logado.
    fun loadTrips() {
        viewModelScope.launch {
            val trips = tripRepository.getTripsByUser(UserSession.userId)
            _uiState.value = _uiState.value.copy(
                trips = trips,
                savedItineraries = loadSavedItineraries(trips),
                errorMessage = ""
            )
        }
    }

    // Gera um roteiro de viagem usando o servico de IA.
    fun generateItinerary(trip: TripEntity) {
        val state = _uiState.value
        val interests = state.interests.ifBlank {
            "principais pontos turísticos, gastronomia, transporte e melhores horários"
        }

        _uiState.value = state.copy(
            selectedTripId = trip.id,
            selectedTripTitle = trip.destination,
            isLoading = true,
            errorMessage = "",
            itineraryResult = null
        )
        viewModelScope.launch {
            val result = itineraryRepository.generateItinerary(
                destination = trip.destination,
                startDate = trip.startDate,
                endDate = trip.endDate,
                interests = interests,
                budget = trip.budget,
                type = trip.type
            )
            result.onSuccess { itinerary ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    itineraryResult = itinerary,
                    isReadingItinerary = true
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message ?: "Erro desconhecido")
            }
        }
    }

    // Salva o roteiro atual para consulta posterior.
    fun saveCurrentItinerary() {
        val state = _uiState.value
        val tripId = state.selectedTripId
        val itinerary = state.itineraryResult
        if (tripId == null || itinerary.isNullOrBlank()) {
            _uiState.value = state.copy(errorMessage = "Gere um roteiro antes de salvar.")
            return
        }

        prefs.edit().putString(keyForTrip(tripId), itinerary).apply()
        _uiState.value = state.copy(
            savedItineraries = state.savedItineraries + (tripId to itinerary),
            errorMessage = "Roteiro salvo para ${state.selectedTripTitle}."
        )
    }

    // Abre um roteiro salvo no modo de leitura.
    fun openSavedItinerary(trip: TripEntity) {
        val saved = prefs.getString(keyForTrip(trip.id), null)
        if (saved.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Essa viagem ainda não tem roteiro salvo.")
            return
        }
        _uiState.value = _uiState.value.copy(
            selectedTripId = trip.id,
            selectedTripTitle = trip.destination,
            itineraryResult = saved,
            isReadingItinerary = true,
            errorMessage = ""
        )
    }

    // Fecha o modo de leitura do roteiro.
    fun closeItineraryReader() {
        _uiState.value = _uiState.value.copy(isReadingItinerary = false)
    }

    // Executa a acao principal de loadSavedItineraries.
    private fun loadSavedItineraries(trips: List<TripEntity>): Map<Int, String> =
        trips.mapNotNull { trip ->
            prefs.getString(keyForTrip(trip.id), null)?.let { trip.id to it }
        }.toMap()

    // Executa a acao principal de keyForTrip.
    private fun keyForTrip(tripId: Int) = "trip_${UserSession.userId}_$tripId"
}
