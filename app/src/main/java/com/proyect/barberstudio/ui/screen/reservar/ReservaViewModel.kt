package com.proyect.barberstudio.ui.screen.reservar

import androidx.lifecycle.ViewModel
import com.proyect.barberstudio.data.model.Barbero
import com.proyect.barberstudio.data.model.Servicio
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ReservaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ReservaUiState())
    val uiState: StateFlow<ReservaUiState> = _uiState.asStateFlow()

    // ----- Lo que el usuario elige -----
    // funcines que leen estado actual y solo actualizan lo pasado por parametro
    fun onFechaClick(fecha: LocalDate) {
        // 1) Leo la foto actual
        val actual = _uiState.value
        // 2) Guardo el día nuevo y borro la hora: la hora elegida puede no servir en el día nuevo
        //    (por ejemplo, si el día nuevo es hoy y esa hora ya pasó).
        _uiState.value = actual.copy(fecha = fecha, hora = null)
    }

    // ----- Moverse entre meses del calendario -----

    // Se puede ir para atrás solo si el mes visible es posterior al mes actual.
    fun puedeIrAlMesAnterior(): Boolean {
        val actual = _uiState.value
        val mesDeHoy = YearMonth.now()
        return actual.mesVisible.isAfter(mesDeHoy)
    }

    // Se puede ir para adelante hasta MESES_HACIA_ADELANTE meses después del actual.
    fun puedeIrAlMesSiguiente(): Boolean {
        val actual = _uiState.value
        val ultimoMesPermitido = YearMonth.now().plusMonths(MESES_HACIA_ADELANTE)
        return actual.mesVisible.isBefore(ultimoMesPermitido)
    }

    fun irAlMesAnterior() {
        if (!puedeIrAlMesAnterior()) {
            return
        }
        val actual = _uiState.value
        val mesNuevo = actual.mesVisible.minusMonths(1)
        // Al cambiar de mes se borra lo elegido, porque ese día ya no se ve en pantalla.
        _uiState.value = actual.copy(mesVisible = mesNuevo, fecha = null, hora = null)
    }

    fun irAlMesSiguiente() {
        if (!puedeIrAlMesSiguiente()) {
            return
        }
        val actual = _uiState.value
        val mesNuevo = actual.mesVisible.plusMonths(1)
        _uiState.value = actual.copy(mesVisible = mesNuevo, fecha = null, hora = null)
    }

    fun onHoraClick(hora: String) {
        val actual = _uiState.value
        _uiState.value = actual.copy(hora = hora)
    }

    fun onServicioClick(servicio: Servicio) {
        val actual = _uiState.value
        _uiState.value = actual.copy(servicio = servicio)
    }

    fun onBarberoClick(barbero: Barbero) {
        val actual = _uiState.value
        _uiState.value = actual.copy(barbero = barbero)
    }

    fun onNotasChange(notas: String) {
        val actual = _uiState.value
        _uiState.value = actual.copy(notas = notas)
    }

    // ----- Moverse entre pasos -----
    fun irAPaso(paso: Int) {
        // 1) Leo la foto actual
        val actual = _uiState.value
        // 2) Copio la foto cambiando solo "paso"  la guardo
        _uiState.value = actual.copy(paso = paso)
    }

    fun volverUnPaso() {
        //  Leo la foto actual
        val actual = _uiState.value
        //  Calculo el paso de atrás
        val pasoAnterior = actual.paso - 1
        //  Copio la foto cambiando el paso y la guardo
        _uiState.value = actual.copy(paso = pasoAnterior)
    }

    // Deja la reserva vacía otra vez (paso 1, nada elegido).
    // Se llama al salir de la pantalla de "Listo", para que la próxima reserva arranque de cero.
    fun reiniciar() {
        _uiState.value = ReservaUiState()
    }

    companion object {
        // Cuántos meses después del actual se pueden ver en el calendario (1 = el actual y el siguiente).
        const val MESES_HACIA_ADELANTE = 1L
    }
}