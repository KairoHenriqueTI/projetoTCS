package com.senac.travelapp.ui.screen.login.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.senac.travelapp.data.local.AppDatabase
import com.senac.travelapp.data.local.entity.UserEntity
import com.senac.travelapp.data.repository.UserRepository
import com.senac.travelapp.phoneMask
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Guarda o estado exibido pela tela relacionada a RegisterUiState.
data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val errorMessage: String = "",
    val isLoading: Boolean = false,
    val success: Boolean = false
)

// Controla o estado e as acoes da tela relacionada a RegisterViewModel.
class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = UserRepository(db.userDao())

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    // Atualiza o campo de estado relacionado a onNameChange.
    fun onNameChange(value: String) { _uiState.value = _uiState.value.copy(name = value, errorMessage = "") }
    // Atualiza o campo de estado relacionado a onEmailChange.
    fun onEmailChange(value: String) { _uiState.value = _uiState.value.copy(email = value, errorMessage = "") }
    // Atualiza o campo de estado relacionado a onPhoneChange.
    fun onPhoneChange(value: String) {
        val masked = phoneMask(value)
        _uiState.value = _uiState.value.copy(phone = masked, errorMessage = "")
    }
    // Atualiza o campo de estado relacionado a onPasswordChange.
    fun onPasswordChange(value: String) { _uiState.value = _uiState.value.copy(password = value, errorMessage = "") }
    // Atualiza o campo de estado relacionado a onConfirmPasswordChange.
    fun onConfirmPasswordChange(value: String) { _uiState.value = _uiState.value.copy(confirmPassword = value, errorMessage = "") }

    // Valida os dados e cadastra um novo usuario.
    fun register() {
        val state = _uiState.value

        if (state.name.isBlank() || state.email.isBlank() || state.phone.isBlank() ||
            state.password.isBlank() || state.confirmPassword.isBlank()
        ) {
            _uiState.value = state.copy(errorMessage = "Preencha todos os campos")
            return
        }

        if (state.password != state.confirmPassword) {
            _uiState.value = state.copy(errorMessage = "As senhas não coincidem")
            return
        }

        _uiState.value = state.copy(isLoading = true)

        viewModelScope.launch {
            val result = repository.register(
                UserEntity(
                    name = state.name,
                    email = state.email,
                    phone = state.phone,
                    password = state.password
                )
            )
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, success = true)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Erro ao cadastrar"
                )
            }
        }
    }
}
