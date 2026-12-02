package com.proyect.barberstudio.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.proyect.barberstudio.data.DatosDePrueba
import com.proyect.barberstudio.data.model.Turno
import com.proyect.barberstudio.ui.screen.home.InicioScreen
import com.proyect.barberstudio.ui.screen.home.ProfileScreen
import com.proyect.barberstudio.ui.screen.reservar.ReservarTurnoScreen
import com.proyect.barberstudio.ui.screen.turnos.MisTurnosScreen
import com.proyect.barberstudio.ui.screen.turnos.TurnosViewModel
import kotlinx.serialization.Serializable
import com.proyect.barberstudio.ui.screen.reservar.ReservaViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.proyect.barberstudio.data.local.AppDatabase
import com.proyect.barberstudio.data.remote.RetrofitClient
import com.proyect.barberstudio.data.repository.BarberosRepositoryRemoto
import com.proyect.barberstudio.data.repository.TurnosRepositoryRoom
import com.proyect.barberstudio.ui.components.PantallaCargando
import com.proyect.barberstudio.ui.components.PantallaError
import com.proyect.barberstudio.ui.screen.reservar.BarberosViewModel
import com.proyect.barberstudio.ui.screen.mapa.ComoLlegarScreen
import com.proyect.barberstudio.data.repository.UsuariosRepositoryRoom
import com.proyect.barberstudio.ui.screen.profile.ProfileViewModel


// ": NavKey" = estos destinos se pueden guardar en la pila
sealed interface DestinoMain : NavKey {
    // @Serializable en cada destino = Kotlin sabe convertirlo a datos para guardarlo al girar
    @Serializable data object Inicio : DestinoMain
    @Serializable data object Reservar : DestinoMain
    @Serializable data object MisTurnos : DestinoMain
    @Serializable data object Perfil : DestinoMain
    @Serializable data object ComoLlegar : DestinoMain //no está en la barra de abajo
}

// elementos de la barra de navegacion
sealed class BottomBarItem(val destino: DestinoMain, val titulo: String, val icono: ImageVector) {
    object Inicio : BottomBarItem(DestinoMain.Inicio, "Inicio", Icons.Default.Home)
    object Reservar : BottomBarItem(DestinoMain.Reservar, "Reservar", Icons.Default.DateRange)
    object MisTurnos : BottomBarItem(DestinoMain.MisTurnos, "Mis turnos", Icons.Default.AccessTime)
    object Perfil : BottomBarItem(DestinoMain.Perfil, "Perfil", Icons.Default.Person)

    //se agrupa esos botones en una lista para usar un bucle foreach mas abajo
    companion object {
        val items = listOf(Inicio, Reservar, MisTurnos, Perfil)
    }
}

//contenedor base
@Composable
fun MainScreen(
    // El email del usuario que inició sesión
    emailUsuario: String,
    // Qué hacer al tocar "Cerrar sesión" (lo decide AppNavigation: volver al Login)
    onCerrarSesion: () -> Unit
) {
    // rememberNavBackStack = una pila que sobrevive al girar el celular
    val backStack = rememberNavBackStack(DestinoMain.Inicio)

    // ANTES: val turnosViewModel: TurnosViewModel = viewModel()
    // CAMBIO: el ViewModel ahora recibe un repository, así que le damos una "receta" (factory)
    // para crearlo. Es lo mismo que hace el profe con HomeViewModel(userRepository).
    val context = LocalContext.current
    // La key con el email hace que cada usuario tenga su propio TurnosViewModel:
    // sin ella, al cambiar de cuenta se reutilizaría el del usuario anterior (con sus turnos).
    val turnosViewModel: TurnosViewModel = viewModel(
        key = "turnos-" + emailUsuario,
        factory = viewModelFactory {
            initializer {
                // 1) Consigo la base de datos (si ya existe, me da la misma)
                val baseDeDatos = AppDatabase.obtenerBaseDeDatos(context.applicationContext)
                // 2) Le pido el DAO de los turnos
                val turnoDao = baseDeDatos.turnoDao()
                // 3) Armo el repository con ese DAO
                val repositorio = TurnosRepositoryRoom(turnoDao)
                // 4) Creo el ViewModel con el repository y el email del usuario. Lo último del bloque es lo que se devuelve.
                TurnosViewModel(repositorio, emailUsuario)
            }
        }
    )

    val turnos by turnosViewModel.uiState.collectAsState() // turnos.proximos y turnos.pasados

    // El ViewModel de Perfil se crea acá arriba porque no solo lo usa Perfil:
    // de él también sale el nombre para el saludo de Inicio y para Reservar.
    // La key con el email hace que cada usuario tenga su propio ViewModel:
    // sin ella, al cambiar de cuenta se reutilizaría el del usuario anterior.
    val profileViewModel: ProfileViewModel = viewModel(
        key = "perfil-" + emailUsuario,
        factory = viewModelFactory {
            initializer {
                val baseDeDatos = AppDatabase.obtenerBaseDeDatos(context.applicationContext)
                val usuarioDao = baseDeDatos.usuarioDao()
                val repositorio = UsuariosRepositoryRoom(usuarioDao)
                ProfileViewModel(repositorio, emailUsuario)
            }
        }
    )

    // Del nombre completo ("Carlos Paz") me quedo con la primera palabra ("Carlos") para saludar.
    val nombreCompleto = profileViewModel.profileUiState.name
    val palabrasDelNombre = nombreCompleto.trim().split(" ")
    val primerNombre = palabrasDelNombre[0]

    // Barra de abajo: si ya estás en esa pestaña no hace nada; si no, deja solo Inicio y agrega la nueva
    fun irAPestana(destino: DestinoMain) {
        // 1) ¿Qué pantalla está arriba de la pila ahora? (null si la pila está vacía)
        val pantallaActual = backStack.lastOrNull()

        // 2) Si ya estoy en esa pestaña, no hago nada y salgo
        val yaEstoyAhi = pantallaActual == destino
        if (yaEstoyAhi) {
            return
        }

        // 3) Vacío la pila dejando SOLO Inicio (retainAll = "quedate solo con los que cumplan esto")
        backStack.retainAll { pantalla -> pantalla == DestinoMain.Inicio }

        // 4) Si el destino no es Inicio, lo pongo arriba de Inicio
        val esInicio = destino == DestinoMain.Inicio
        if (!esInicio) {
            backStack.add(destino)
        }
    }

    // La pestaña iluminada = la última de la pila, o sea la que estamos viendo en pantalla
    val pestanaActual = backStack.lastOrNull()

    // Botones de navegacion
    Scaffold(
        bottomBar = {
            //contenedor principal visual de la franja inferior de la app
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                BottomBarItem.items.forEach { item ->
                    //es el boton individual que se construye en cada vuelta del bucle
                    NavigationBarItem(
                        icon = { Icon(item.icono, contentDescription = item.titulo) },
                        label = { Text(item.titulo) },
                        selected = pestanaActual == item.destino,
                        onClick = { irAPestana(item.destino) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = {  //
                if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            modifier = Modifier.padding(innerPadding), // para que el contenido no quede tapado por la barra
            entryProvider = entryProvider {

                entry<DestinoMain.Inicio> {
                    // La tarjeta "Próxima visita" muestra el primer turno próximo del usuario.
                    // Si no tiene ninguno, queda null y la tarjeta no se muestra.
                    var proximoTurno: Turno? = null
                    if (turnos.proximos.isNotEmpty()) {
                        proximoTurno = turnos.proximos[0]
                    }
                    InicioScreen(
                        nombreUsuario = primerNombre,
                        proximoTurno = proximoTurno,
                        servicios = DatosDePrueba.servicios,
                        productos = DatosDePrueba.productos,
                        onReservarClick = { irAPestana(DestinoMain.Reservar) },
                        onServicioClick = { },
                        onProductoClick = { },
                        onVerTodosProductos = { },
                        onNotificacionesClick = { }
                    )
                }

                entry<DestinoMain.Reservar> {
                    // creamos el ViewModel de los barberos porque solo lo usa esta pantalla.
                    // Lleva factory porque recibe el repository.
                    val barberosViewModel: BarberosViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer {
                                // 1) el que hace las peticiones
                                val api = RetrofitClient.apiService
                                // 2) El repository que lo usa
                                val repositorio = BarberosRepositoryRemoto(api)
                                // 3) El ViewModel con ese repository. Lo último del bloque es lo que se devuelve.
                                BarberosViewModel(repositorio)
                            }
                        }
                    )
                    val estadoBarberos by barberosViewModel.uiState.collectAsState()

                    // según la foto, mostramos una de 3 cosas
                    if (estadoBarberos.cargando) {
                        PantallaCargando()
                    } else if (estadoBarberos.hayError) {
                        PantallaError(
                            onReintentar = { barberosViewModel.cargarBarberos() }
                        )
                    } else {
                        // creamos el vieModel dentro del entry.
                        // Con la key del email, una reserva a medio hacer no pasa de un usuario a otro.
                        val reservaViewModel: ReservaViewModel = viewModel(key = "reserva-" + emailUsuario)

                        ReservarTurnoScreen(
                            viewModel = reservaViewModel,
                            nombreUsuario = primerNombre,
                            servicios = DatosDePrueba.servicios,
                            // ANTES: barberos = DatosDePrueba.barberos,
                            barberos = estadoBarberos.barberos, // CAMBIO: vienen de la API
                            horarios = DatosDePrueba.horarios,
                            onTurnoConfirmado = { turno -> turnosViewModel.agregarTurno(turno) },
                            onVerMisTurnos = { irAPestana(DestinoMain.MisTurnos) },
                            onVolverAlInicio = { irAPestana(DestinoMain.Inicio) }
                        )
                    }
                }

                entry<DestinoMain.MisTurnos> {
                    MisTurnosScreen(
                        // CAMBIO: las listas salen del estado del ViewModel
                        turnosProximos = turnos.proximos,
                        turnosPasados = turnos.pasados,
                        // ANTES: { turno -> turnosProximos = turnosProximos - turno ; turnosPasados = ... }
                        // CAMBIO: le avisamos al ViewModel qué turno cancelar
                        onCancelarTurno = { turno -> turnosViewModel.cancelarTurno(turno) },
                        onVolverAReservar = { irAPestana(DestinoMain.Reservar) },
                        onReservarClick = { irAPestana(DestinoMain.Reservar) },
                        onNotificacionesClick = {}
                    )
                }

                entry<DestinoMain.Perfil> {
                    ProfileScreen(
                        viewModel = profileViewModel,
                        onCerrarSesionClick = onCerrarSesion,
                        //al tocar "Cómo llegar", agrego el mapa ARRIBA de Perfil en la pila
                        onComoLlegarClick = { backStack.add(DestinoMain.ComoLlegar) }
                    )
                }

                //la pantalla del mapa
                entry<DestinoMain.ComoLlegar> {
                    ComoLlegarScreen(
                        // La flecha de volver saca el mapa de la pila: queda Perfil arriba otra vez
                        onVolver = { backStack.removeLastOrNull() }
                    )
                }
            }
        )
    }
}

// pantalla temporal para llenar las vistas que todavía no hicimos
@Composable
fun PlaceholderScreen(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, style = MaterialTheme.typography.titleLarge)
    }
}