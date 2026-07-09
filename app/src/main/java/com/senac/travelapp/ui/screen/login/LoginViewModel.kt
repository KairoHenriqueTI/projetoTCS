package com.senac.travelapp.ui.screen.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.senac.travelapp.UserSession
import com.senac.travelapp.data.local.AppDatabase
import com.senac.travelapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorMessage: String = ""
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = UserRepository(db.userDao())

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = "")
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = "")
    }

    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Preencha todos os campos")
            return
        }
        viewModelScope.launch {
            val user = repository.login(state.email, state.password)
            if (user != null) {
                UserSession.userId = user.id
                UserSession.userName = user.name
                onSuccess()
            } else {
                _uiState.value = state.copy(errorMessage = "E-mail ou senha incorretos")
            }
        }
    }
}