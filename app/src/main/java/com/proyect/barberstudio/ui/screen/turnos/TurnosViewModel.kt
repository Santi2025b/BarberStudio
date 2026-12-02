package com.proyect.barberstudio.ui.screen.turnos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyect.barberstudio.data.model.EstadoTurno
import java.time.LocalDateTime
import com.proyect.barberstudio.data.model.Turno
import com.proyect.barberstudio.data.repository.TurnosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

//Recibe el repository y el email del usuario que inició sesión (el dueño de los turnos)
class TurnosViewModel(
    private val repositorio: TurnosRepository,
    private val emailUsuario: String
) : ViewModel() {

    // Privado: solo este ViewModel cambia los turnos.
    private val _uiState = MutableStateFlow(TurnosUiState())
    // Público y de solo lectura las pantallas lo leen.
    val uiState: StateFlow<TurnosUiState> = _uiState.asStateFlow()

    //Cargamos los turnos al crear el ViewModel
    init {
        cargarTurnos()
    }

    //Trae los turnos guardados y los separa en "proximo" o "pasado" segun el estado.
    private fun cargarTurnos(){

        viewModelScope.launch {
            //Ejecutamos la solicitud a la bd en en el contexto IO, no en el principal
            val todos = withContext(Dispatchers.IO){ repositorio.obtenerTurnos(emailUsuario) }

            //El momento actual, para saber qué turnos ya pasaron
            val ahora = LocalDateTime.now()

            //Separamos los turnos segun el estado y la fecha
            val proximos = mutableListOf<Turno>()
            val pasados = mutableListOf<Turno>()
            for(turno in todos){
                val momentoDelTurno = LocalDateTime.of(turno.fecha, turno.hora)
                val todaviaNoPaso = momentoDelTurno.isAfter(ahora)

                if (turno.estado == EstadoTurno.CANCELADO) {
                    //Cancelado: va al historial
                    pasados.add(turno)
                } else if (todaviaNoPaso) {
                    //Confirmado y en el futuro: es un próximo turno
                    proximos.add(turno)
                } else {
                    //Confirmado pero la fecha ya pasó: se hizo, va al historial como completado
                    val turnoCompletado = turno.copy(estado = EstadoTurno.COMPLETADO)
                    pasados.add(turnoCompletado)
                }
            }

            //Guardar el estado, con las listas ordenadas por fecha. La pantalla se redibuja sola.
            _uiState.value = TurnosUiState(
                proximos = ordenarProximos(proximos),
                pasados = ordenarPasados(pasados)
            )
        }
    }

    // Lo llama panatlla de Reservar cuando se confirma un turno. pasa el turno que se reservo como param
    fun agregarTurno(turno: Turno) {
        // 1) Leemo foto actual (estado actual)
        val actual = _uiState.value

        // 2) Juntamos todos los turnos (próximos y pasados)
        val todos = actual.proximos + actual.pasados

        // 3) Busco el id más grande. Si la lista está vacía, uso 0.
        val idMasAlto = todos.maxOfOrNull { unTurno -> unTurno.id } ?: 0 // recorre la lista, mira el id de cada turno y te devuelve el más grande.

        // 4) El id nuevo es = mas alto mas 1 (así nunca se repite)
        val nuevoId = idMasAlto + 1

        // 5) Copio el turno que llegó, poniéndole el id nuevo
        val turnoConId = turno.copy(id = nuevoId)

        // 6) Armo la lista nueva de próximos: la vieja + el turno nuevo, ordenada por fecha
        val proximosConElNuevo = actual.proximos + turnoConId
        val nuevosProximosTurnos = ordenarProximos(proximosConElNuevo)

        // 7) Modifico el estado. Guardo una foto nueva con la lista actualizada
        _uiState.value = actual.copy(proximos = nuevosProximosTurnos)

        // 8) Lo guardo también en la base, en un hilo de fondo
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repositorio.guardarTurno(emailUsuario, turnoConId)
            }
        }
    }

    // Lo llama pantalla Mis turnos cuando se confirma el diálogo de cancelar.
    // El turno sale de "próximos" y entra  en "pasados", marcado como CANCELADO.
    fun cancelarTurno(turno: Turno) {
        // 1) Leo la foto actual
        val actual = _uiState.value

        // 2) sacamos de la lista de "proximos" al turno que queremos cancelar
        val nuevosProximosTurnos = actual.proximos - turno

        // 3) Copio el turno cambiándole el estado a CANCELADO
        val turnoCancelado = turno.copy(estado = EstadoTurno.CANCELADO)

        // 4) El turno cancelado se suma al historial, que se vuelve a ordenar por fecha
        val pasadosConElCancelado = actual.pasados + turnoCancelado
        val nuevosTurnosPasados = ordenarPasados(pasadosConElCancelado)

        // 5) Guardo una foto nueva con las dos listas cambiadas
        _uiState.value = actual.copy(
            proximos = nuevosProximosTurnos,
            pasados = nuevosTurnosPasados
        )

        // 6) guardo el turno cancelado en la base.
        //    Tiene el mismo email y el mismo id que antes, así que REEMPLAZA al renglón viejo (el REPLACE del DAO).
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repositorio.guardarTurno(emailUsuario, turnoCancelado)
            }
        }
    }

    // Próximos: del más cercano al más lejano.
    // sortedBy recibe por qué valor ordenar: acá la fecha y la hora juntas (LocalDateTime se puede comparar).
    private fun ordenarProximos(lista: List<Turno>): List<Turno> {
        return lista.sortedBy { turno -> LocalDateTime.of(turno.fecha, turno.hora) }
    }

    // Historial: del más nuevo al más viejo (sortedByDescending = de mayor a menor).
    private fun ordenarPasados(lista: List<Turno>): List<Turno> {
        return lista.sortedByDescending { turno -> LocalDateTime.of(turno.fecha, turno.hora) }
    }
}
