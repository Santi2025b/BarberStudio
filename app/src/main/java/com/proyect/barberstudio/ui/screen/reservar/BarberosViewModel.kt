package com.proyect.barberstudio.ui.screen.reservar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyect.barberstudio.data.repository.BarberosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Pide los barberos al repository y arma la foto para Reservar.
// Recibe el repository por el constructor: por eso en MainScreen se crea repository con una factory.
class BarberosViewModel(private val repositorio: BarberosRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(BarberosUiState())
    val uiState: StateFlow<BarberosUiState> = _uiState.asStateFlow()

    // "init" corre una vez, apenas se crea el ViewModel: ahí empezamos a descargar.
    init {
        cargarBarberos()
    }

    // Es pública porque también la llama el botón "Reintentar".
    fun cargarBarberos() {
        // 1) Leo la foto y pongo "cargando" y saco el error, por si venía de un intento fallido.
        val actual = _uiState.value
        _uiState.value = actual.copy(cargando = true, hayError = false)

        // 2) Arranco una corrutina: por si la descarga tarda, no tiene que trabar la pantalla
        viewModelScope.launch {
            try {
                // 3) Pido los barberos en un hilo de fondo (Dispatchers.IO = para internet y archivos)
                val barberos = withContext(Dispatchers.IO) {
                    repositorio.obtenerBarberos()
                }

                // 4) Llegó todo bien: guardo la foto con los datos y sin "cargando"
                _uiState.value = BarberosUiState(cargando = false, hayError = false, barberos = barberos)
            } catch (error: Exception) {
                // 5) Algo falló (sin internet, archivo no encontrado, JSON mal escrito...)
                //    Guardo la foto con el error, así la pantalla muestra "Reintentar"
                val ahora = _uiState.value
                _uiState.value = ahora.copy(cargando = false, hayError = true)
            }
        }
    }
}