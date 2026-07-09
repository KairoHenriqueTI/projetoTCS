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

// Guarda o estado exibido pela tela relacionada a LoginUiState.
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorMessage: String = ""
)

// Controla o estado e as acoes da tela relacionada a LoginViewModel.
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = UserRepository(db.userDao())

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    // Atualiza o campo de estado relacionado a onEmailChange.
    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = "")
    }

    // Atualiza o campo de estado relacionado a onPasswordChange.
    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = "")
    }

    // Valida as credenciais e inicia a sessao do usuario.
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
