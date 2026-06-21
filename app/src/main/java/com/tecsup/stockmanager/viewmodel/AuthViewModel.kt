package com.tecsup.stockmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.stockmanager.data.auth.AuthRepository
import com.tecsup.stockmanager.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val correo: String = "",
    val contrasena: String = "",
    val esRegistro: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val autenticado: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onCorreoChange(value: String) {
        _uiState.value = _uiState.value.copy(correo = value, error = null)
    }

    fun onContrasenaChange(value: String) {
        _uiState.value = _uiState.value.copy(contrasena = value, error = null)
    }

    fun alternarModo() {
        _uiState.value = _uiState.value.copy(esRegistro = !_uiState.value.esRegistro, error = null)
    }

    fun enviar() {
        val state = _uiState.value
        if (state.correo.isBlank() || state.contrasena.isBlank()) {
            _uiState.value = state.copy(error = "Completa correo y contraseña")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val resultado = if (state.esRegistro) {
                authRepository.registrar(state.correo.trim(), state.contrasena)
            } else {
                authRepository.iniciarSesion(state.correo.trim(), state.contrasena)
            }

            resultado.fold(
                onSuccess = {
                    // Trae el inventario del usuario desde Firestore antes de entrar a la lista
                    productRepository.sincronizarDesdeFirestore(authRepository.uidActual())
                    _uiState.value = _uiState.value.copy(isLoading = false, autenticado = true)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = error.message)
                }
            )
        }
    }
}
