package com.proyect.barberstudio.ui.screen.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyect.barberstudio.data.repository.UsuariosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Recibe el repositorio de usuarios y el email del que inició sesión, para mostrar sus datos.
class ProfileViewModel(
    private val repositorio: UsuariosRepository,
    private val emailUsuario: String
) : ViewModel() {

    // El estado se expone a la vista, pero solo se puede modificar desde aquí
    var profileUiState by mutableStateOf(ProfileUiState())
        private set //sig que la vista nunca modifica los datos por si misma

    // Apenas se crea el ViewModel, busca los datos del usuario
    init {
        cargarUsuario()
    }

    // Busca la cuenta en la base y copia nombre, email y teléfono al estado.
    private fun cargarUsuario() {
        viewModelScope.launch {
            val usuario = withContext(Dispatchers.IO) {
                repositorio.obtenerUsuario(emailUsuario)
            }

            // Si se encontró, copio sus datos al estado. Si no, el perfil queda vacío.
            if (usuario != null) {
                profileUiState = ProfileUiState(
                    name = usuario.nombre,
                    email = usuario.email,
                    phone = usuario.telefono
                )
            }
        }
    }

    // unico canal de entrada para los eventos de la vista
    fun onEvent(event: ProfileUiEvent) {
        when (event) {
            is ProfileUiEvent.OnEditProfileClick -> { /* Lógica de navegación */ }
            is ProfileUiEvent.OnPersonalDataClick -> { /* Lógica de navegación */ }
            is ProfileUiEvent.OnNotificationsClick -> { /* Lógica de navegación */ }
            is ProfileUiEvent.OnHistoryClick -> { /* Lógica de navegación */ }
            // Cerrar sesión es navegación: lo resuelve ProfileScreen avisándole a AppNavigation.
            is ProfileUiEvent.OnLogoutClick -> { }
        }
    }
}
