package com.proyect.barberstudio.ui.screen.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.repository.UsuariosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Recibe el repositorio de usuarios para poder comprobar la cuenta.
class LoginViewModel(
    private val repositorio: UsuariosRepository
) : ViewModel() {

    //el estado vive en un MutableStateFlow. Es privado (con guion bajo): solo el ViewModel lo cambia.
    private val _uiState = MutableStateFlow(LoginUiState())

    //hacia afuera mostramos un StateFlow, que es de SOLO LECTURA. La pantalla lo puede leer, no cambiar.
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    //Se llama cada vez que el usuario escribe una letra en el correo.
    fun onEmailChange(nuevoEmail: String) {
        // update { } toma la foto actual ("it") y la reemplaza por una copia con el email nuevo.
        // También borramos el error: si está corrigiendo, no tiene sentido seguir mostrándolo en rojo.
        _uiState.update { it.copy(email = nuevoEmail, emailError = null, credencialesError = null) }
    }

    fun onPasswordChange(nuevaPassword: String) {
        _uiState.update { it.copy(password = nuevaPassword, passwordError = null, credencialesError = null) }
    }

    /**
     * Revisa los dos campos. Si alguno está mal, guarda el error en el estado (y la pantalla lo muestra).
     * Devuelve true si está todo bien, para que la pantalla sepa si puede navegar.
     */
    fun validar(): Boolean {
        val estado = _uiState.value // .value = la foto actual
        val email = estado.email.trim()

        val emailError = when {
            email.isBlank() -> R.string.error_email_vacio
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> R.string.error_email_invalido
            else -> null
        }

        val passwordError = when {
            estado.password.isBlank() -> R.string.error_contrasena_vacia
            estado.password.length < MIN_CARACTERES_CONTRASENA -> R.string.error_contrasena_corta
            else -> null
        }

        _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }

        return emailError == null && passwordError == null
    }

    // Lo llama el botón "Ingresar".
    // onExito recibe el email del usuario que entró, para que la app sepa quién es.
    fun iniciarSesion(onExito: (String) -> Unit) {
        // 1) Reviso el formato. Si algo está mal, validar() ya dejó el error en pantalla.
        val formularioValido = validar()
        if (!formularioValido) {
            return
        }

        // 2) Si ya se está buscando, no hago nada.
        val actual = _uiState.value
        if (actual.cargando) {
            return
        }
        _uiState.value = actual.copy(cargando = true, credencialesError = null)

        val email = actual.email.trim()
        val contrasena = actual.password

        // 3) Buscar en la base tarda: lo hago en una corrutina y en un hilo de fondo (IO).
        viewModelScope.launch {
            val usuario = withContext(Dispatchers.IO) {
                repositorio.iniciarSesion(email, contrasena)
            }

            if (usuario == null) {
                // 4a) No existe la cuenta o la contraseña no coincide.
                //     Un solo mensaje para los dos casos, así nadie puede averiguar qué emails tienen cuenta.
                val ahora = _uiState.value
                _uiState.value = ahora.copy(
                    cargando = false,
                    credencialesError = R.string.error_credenciales
                )
            } else {
                // 4b) Todo coincide: limpio el formulario (para que al cerrar sesión no quede la contraseña escrita)
                //     y aviso a la pantalla con el email del usuario.
                _uiState.value = LoginUiState()
                onExito(usuario.email)
            }
        }
    }

    companion object {
        const val MIN_CARACTERES_CONTRASENA = 6
    }
}