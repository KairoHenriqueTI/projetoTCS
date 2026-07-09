package com.senac.travelapp.ui.screen.login.mytrips

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.senac.travelapp.UserSession
import com.senac.travelapp.data.local.AppDatabase
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.data.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Guarda o estado exibido pela tela relacionada a MyTripsUiState.
data class MyTripsUiState(
    val trips: List<TripEntity> = emptyList()
)

// Controla o estado e as acoes da tela relacionada a MyTripsViewModel.
class MyTripsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = TripRepository(db.tripDao())

    private val _uiState = MutableStateFlow(MyTripsUiState())
    val uiState: StateFlow<MyTripsUiState> = _uiState

    // Carrega as viagens do usuario logado.
    fun loadTrips() {
        viewModelScope.launch {
            val trips = repository.getTripsByUser(UserSession.userId)
            _uiState.value = MyTripsUiState(trips = trips)
        }
    }

    // Atualiza os dados de uma viagem existente.
    fun update(trip: TripEntity) {
        viewModelScope.launch {
            repository.update(trip)
            loadTrips()
        }
    }

    // Remove uma viagem existente do banco local.
    fun delete(trip: TripEntity) {
        viewModelScope.launch {
            repository.delete(trip)
            loadTrips()
        }
    }
}
