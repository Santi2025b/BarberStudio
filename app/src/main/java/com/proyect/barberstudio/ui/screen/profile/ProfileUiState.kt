package com.proyect.barberstudio.ui.screen.profile

// Arranca vacío: ProfileViewModel lo llena con los datos del usuario que inició sesión.
data class ProfileUiState(
    val name:  String = "",
    val email: String = "",
    val phone: String = "",
)
