package com.proyect.barberstudio.ui.screen.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.repository.UsuariosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Recibe el repositorio de usuarios para poder guardar la cuenta.
class RegisterViewModel(
    private val repositorio: UsuariosRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())

    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        val actual = _uiState.value
        // El email no lleva espacios: si el usuario escribe uno, lo saco.
        val sinEspacios = nuevoEmail.replace(" ", "")
        if (sinEspacios.length > MAX_CARACTERES_EMAIL) {
            return
        }
        _uiState.value = actual.copy(email = sinEspacios, emailError = null)
    }

    fun onPasswordChange(nuevoPassword: String) {
        val actual = _uiState.value
        if (nuevoPassword.length > MAX_CARACTERES_CONTRASENA) {
            return
        }
        _uiState.value = actual.copy(password = nuevoPassword, passwordError = null)
    }

    fun onNombreChange(nuevoNombre: String) {
        val actual = _uiState.value
        // Si se pasa del máximo, ignoro la tecla y el campo queda como estaba.
        if (nuevoNombre.length > MAX_CARACTERES_NOMBRE) {
            return
        }
        _uiState.value = actual.copy(nombre = nuevoNombre, nombreError = null)
    }

    fun onTelefonoChange(nuevoTelefono: String) {
        val actual = _uiState.value
        // Me quedo solo con los números: letras, espacios, guiones o + no entran al campo.
        var soloNumeros = ""
        for (caracter in nuevoTelefono) {
            if (caracter.isDigit()) {
                soloNumeros = soloNumeros + caracter
            }
        }
        // Si con esta tecla se pasa de 10 números, la ignoro.
        if (soloNumeros.length > CANTIDAD_NUMEROS_TELEFONO) {
            return
        }
        _uiState.value = actual.copy(telefono = soloNumeros, telefonoError = null)
    }

    // Devuelve true si el nombre tiene solo letras (con tildes y ñ) y espacios.
    private fun tieneSoloLetras(texto: String): Boolean {
        for (caracter in texto) {
            val esLetra = caracter.isLetter()
            val esEspacio = caracter == ' '
            if (!esLetra && !esEspacio) {
                return false
            }
        }
        return true
    }

    fun validar(): Boolean {
        val estado = _uiState.value
        val email = estado.email.trim()
        val nombre = estado.nombre.trim()
        val telefono = estado.telefono.trim()
        val password = estado.password

        // Para cada campo me quedo con el primer error que encuentre, o null si está bien.
        val nombreError = when {
            nombre.isBlank() -> R.string.error_nombre_vacio
            nombre.length < MIN_CARACTERES_NOMBRE -> R.string.error_nombre_corto
            !tieneSoloLetras(nombre) -> R.string.error_nombre_solo_letras
            else -> null
        }

        val telefonoError = when {
            telefono.isBlank() -> R.string.error_telefono_vacio
            telefono.length != CANTIDAD_NUMEROS_TELEFONO -> R.string.error_telefono_invalido
            else -> null
        }

        val emailError = when {
            email.isBlank() -> R.string.error_email_vacio
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> R.string.error_email_invalido
            else -> null
        }

        val passwordError = when {
            password.isBlank() -> R.string.error_contrasena_vacia
            password.contains(" ") -> R.string.error_contrasena_espacios
            password.length < MIN_CARACTERES_CONTRASENA -> R.string.error_contrasena_corta
            else -> null
        }

        val actual = _uiState.value
        _uiState.value = actual.copy(
            nombreError = nombreError,
            telefonoError = telefonoError,
            emailError = emailError,
            passwordError = passwordError
        )

        val todoBien = nombreError == null && telefonoError == null && emailError == null && passwordError == null
        return todoBien
    }

    // Lo llama el botón "Crear cuenta".
    // onExito es lo que la pantalla quiere hacer cuando la cuenta se guardó bien (volver al Login).
    fun registrar(onExito: () -> Unit) {
        // 1) Reviso el formato de los campos. Si algo está mal, validar() ya dejó el error en pantalla.
        val formularioValido = validar()
        if (!formularioValido) {
            return
        }

        // 2) Si ya se está guardando, no hago nada (así no se crea la cuenta dos veces).
        val actual = _uiState.value
        if (actual.guardando) {
            return
        }
        _uiState.value = actual.copy(guardando = true)

        // 3) Preparo los datos sin espacios de más a los costados.
        val nombre = actual.nombre.trim()
        val email = actual.email.trim()
        val telefono = actual.telefono.trim()
        val contrasena = actual.password

        // 4) Guardar en la base tarda: lo hago en una corrutina y en un hilo de fondo (IO).
        viewModelScope.launch {
            val seRegistro = withContext(Dispatchers.IO) {
                repositorio.registrar(nombre, email, telefono, contrasena)
            }

            if (seRegistro) {
                // 5a) Se guardó: limpio el formulario y aviso a la pantalla.
                _uiState.value = RegisterUiState()
                onExito()
            } else {
                // 5b) Ya existía una cuenta con ese email: muestro el error debajo del campo email.
                val ahora = _uiState.value
                _uiState.value = ahora.copy(
                    guardando = false,
                    emailError = R.string.error_email_ya_registrado
                )
            }
        }
    }
    companion object {
        const val MIN_CARACTERES_NOMBRE = 2
        const val MAX_CARACTERES_NOMBRE = 40
        // Celular argentino sin 0 ni 15: código de área + número, por ejemplo 3854123456.
        const val CANTIDAD_NUMEROS_TELEFONO = 10
        const val MAX_CARACTERES_EMAIL = 60
        const val MIN_CARACTERES_CONTRASENA = 6
        const val MAX_CARACTERES_CONTRASENA = 20
    }
}