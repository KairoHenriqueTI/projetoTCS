package com.senac.travelapp.ui.screen.login.report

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

// Guarda o estado exibido pela tela relacionada a ReportUiState.
data class ReportUiState(
    val trips: List<TripEntity> = emptyList(),
    val isLoading: Boolean = false
)

// Controla o estado e as acoes da tela relacionada a ReportViewModel.
class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = TripRepository(db.tripDao())

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState

    // Carrega os dados usados no relatorio de viagens.
    fun loadReport() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val trips = repository.getTripsByUser(UserSession.userId)
            _uiState.value = ReportUiState(trips = trips, isLoading = false)
        }
    }
}
