package com.proyect.barberstudio.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.proyect.barberstudio.data.local.AppDatabase
import com.proyect.barberstudio.data.repository.UsuariosRepositoryRoom
import com.proyect.barberstudio.ui.screen.auth.LoginScreen
import com.proyect.barberstudio.ui.screen.auth.LoginViewModel
import com.proyect.barberstudio.ui.screen.auth.RegisterScreen
import com.proyect.barberstudio.ui.screen.auth.RegisterViewModel
import kotlinx.serialization.Serializable


// ANTES: sealed interface DestinoApp {
// CAMBIO: ": NavKey" = "estos destinos se pueden guardar en una pila de Navigation 3"
sealed interface DestinoApp : NavKey {
    // CAMBIO: @Serializable = Kotlin sabe convertir el destino a datos para guardarlo al girar
    @Serializable data object Login : DestinoApp
    @Serializable data object Registro : DestinoApp
    // La app principal, con la barra de abajo.
    // Es data class (no data object) porque lleva adentro el email del usuario que entró.
    @Serializable data class Main(val emailUsuario: String) : DestinoApp
}

@Composable
fun AppNavigation() {
    // ANTES: val backStack = remember { mutableStateListOf<DestinoApp>(DestinoApp.Login) }
    // CAMBIO: rememberNavBackStack crea la pila Y la guarda cuando se gira el celular.
    // Por dentro usa @Serializable para convertir cada destino en datos y después volver a armarlo.
    val backStack = rememberNavBackStack(DestinoApp.Login)

    // Lo necesitan las factories para abrir la base de datos.
    val context = LocalContext.current


    NavDisplay(
        backStack = backStack,
        // Botón Atrás del celular: saca la última pantalla, solo si hay más de una
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        // entryProvider: el "mapa". Para cada tipo de destino, qué pantalla se dibuja
        entryProvider = entryProvider {

            entry<DestinoApp.Login> {
                // Igual que en el Registro: el ViewModel recibe el repositorio, así que va con factory.
                val loginViewModel: LoginViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val baseDeDatos = AppDatabase.obtenerBaseDeDatos(context.applicationContext)
                            val usuarioDao = baseDeDatos.usuarioDao()
                            val repositorio = UsuariosRepositoryRoom(usuarioDao)
                            LoginViewModel(repositorio)
                        }
                    }
                )
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginClick = { email ->
                        // Vaciamos la pila y dejamos solo Main (con el email del que entró),
                        // así Atrás no vuelve al Login.
                        backStack.clear()
                        backStack.add(DestinoApp.Main(emailUsuario = email))
                    },
                    onNavigateToRegister = { backStack.add(DestinoApp.Registro) },
                    onForgotPasswordClick = { }
                )
            }

            entry<DestinoApp.Registro> {
                // El ViewModel recibe el repositorio de usuarios, por eso se crea con una factory.
                val registerViewModel: RegisterViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            // 1) La base de datos (si ya existe, devuelve la misma)
                            val baseDeDatos = AppDatabase.obtenerBaseDeDatos(context.applicationContext)
                            // 2) El DAO de usuarios
                            val usuarioDao = baseDeDatos.usuarioDao()
                            // 3) El repositorio que usa ese DAO
                            val repositorio = UsuariosRepositoryRoom(usuarioDao)
                            // 4) El ViewModel con ese repositorio (lo último del bloque es lo que se devuelve)
                            RegisterViewModel(repositorio)
                        }
                    }
                )
                RegisterScreen(
                    viewModel = registerViewModel,
                    onRegistered = { backStack.removeLastOrNull() }, // volver = sacar el último
                    onClose = { backStack.removeLastOrNull() }
                )
            }

            entry<DestinoApp.Main> { destino ->
                MainScreen(
                    // El email que viaja dentro del destino Main
                    emailUsuario = destino.emailUsuario,
                    onCerrarSesion = {
                        // Vaciamos la pila y dejamos solo el Login, así Atrás no vuelve a la app.
                        backStack.clear()
                        backStack.add(DestinoApp.Login)
                    }
                )
            }
        }
    )
}