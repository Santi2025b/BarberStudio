package com.proyect.barberstudio.ui.screen.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.repository.UsuariosRepository
import com.proyect.barberstudio.ui.screen.auth.LoginViewModel.Companion.MIN_CARACTERES_CONTRASENA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Recibe el repositorio de usuarios para poder guardar la cuenta.
class RegisterViewModel(
    private val repositorio: UsuariosRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())

    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String){
        _uiState.update { it.copy(email = nuevoEmail, emailError = null) }
    }
    fun onPasswordChange(nuevoPassword: String){
        _uiState.update { it.copy(password = nuevoPassword, passwordError = null) }
    }
    fun onNombreChange(nuevoEmail: String){
        _uiState.update { it.copy(nombre = nuevoEmail, nombreError = null) }
    }
    fun onTelefonoChange(nuevoTelefono: String){
        _uiState.update { it.copy(telefono = nuevoTelefono, telefonoError = null) }
    }

    fun validar(): Boolean{
        val estado = _uiState.value
        val email = estado.email.trim()
        val nombre = estado.nombre.trim()
        val telefono = estado.telefono.trim()

        val emailError = when{
            email.isBlank() -> R.string.error_email_vacio
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> R.string.error_email_invalido
            else -> null
        }
        val nombreError = when{
            nombre.isBlank() -> R.string.error_nombre_vacio
            nombre.length < 2 -> R.string.error_nombre_corto
            else -> null
        }

        val passwordError = when {
            estado.password.isBlank() -> R.string.error_contrasena_vacia
            estado.password.length < MIN_CARACTERES_CONTRASENA -> R.string.error_contrasena_corta
            else -> null
        }
        val telefonoError = when {
            telefono.count(){ it.isDigit() } < MIN_CARACTERES_TELEFONO -> R.string.error_telefono_invalido
            else -> null
        }

        _uiState.update { it.copy(emailError= emailError, passwordError = passwordError, telefonoError = telefonoError, nombreError = nombreError  ) }

        return emailError == null  && nombreError == null && telefonoError == null && passwordError == null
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
        const val MIN_CARACTERES_CONTRASENA = 6
        const val MIN_CARACTERES_TELEFONO = 8
    }
}