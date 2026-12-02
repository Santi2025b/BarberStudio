package com.proyect.barberstudio.ui.screen.auth

import androidx.annotation.StringRes

data class LoginUiState(
    val email: String="",
    val password: String ="",
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    // Error de "email o contraseña incorrectos": se muestra arriba del botón Ingresar
    @StringRes val credencialesError: Int? = null,
    // true mientras se busca la cuenta: el botón se desactiva
    val cargando: Boolean = false
)