package com.proyect.barberstudio.ui.screen.turnos

import com.proyect.barberstudio.data.model.Turno

// La "foto" de los turnos: los proximos y los que ya pasaron.
// Los turnos los trae el repositorio
data class TurnosUiState(
    val proximos: List<Turno> = emptyList(),
    val pasados: List<Turno> = emptyList()
)