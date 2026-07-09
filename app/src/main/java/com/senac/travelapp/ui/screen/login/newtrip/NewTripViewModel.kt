package com.senac.travelapp.ui.screen.login.newtrip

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
import com.senac.travelapp.decimalInput
import com.senac.travelapp.decimalTextToDouble

data class NewTripUiState(
    val destination: String = "",
    val type: String = "Lazer",
    val startDate: String = "",
    val endDate: String = "",
    val budget: String = "",
    val errorMessage: String = "",
    val isLoading: Boolean = false,
    val success: Boolean = false
)

class NewTripViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = TripRepository(db.tripDao())

    private val _uiState = MutableStateFlow(NewTripUiState())
    val uiState: StateFlow<NewTripUiState> = _uiState

    fun onDestinationChange(v: String) { _uiState.value = _uiState.value.copy(destination = v, errorMessage = "") }
    fun onTypeChange(v: String) { _uiState.value = _uiState.value.copy(type = v) }
    fun onStartDateChange(v: String) { _uiState.value = _uiState.value.copy(startDate = v, errorMessage = "") }
    fun onEndDateChange(v: String) { _uiState.value = _uiState.value.copy(endDate = v, errorMessage = "") }
    fun onBudgetChange(v: String) {
        _uiState.value = _uiState.value.copy(budget = decimalInput(v), errorMessage = "")
    }

    fun save() {
        val state = _uiState.value
        if (state.destination.isBlank() || state.startDate.isBlank() ||
            state.endDate.isBlank() || state.budget.isBlank()
        ) {
            _uiState.value = state.copy(errorMessage = "Preencha todos os campos")
            return
        }
        val budgetValue = decimalTextToDouble(state.budget)
        if (budgetValue <= 0.0) {
            _uiState.value = state.copy(errorMessage = "Orçamento inválido")
            return
        }
        _uiState.value = state.copy(isLoading = true)
        viewModelScope.launch {
            repository.insert(
                TripEntity(
                    destination = state.destination,
                    type = state.type,
                    startDate = state.startDate,
                    endDate = state.endDate,
                    budget = budgetValue,
                    userId = UserSession.userId
                )
            )
            _uiState.value = _uiState.value.copy(isLoading = false, success = true)
        }
    }
}
