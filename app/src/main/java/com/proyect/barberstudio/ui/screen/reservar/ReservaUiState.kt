package com.proyect.barberstudio.ui.screen.reservar

import com.proyect.barberstudio.data.model.Barbero
import com.proyect.barberstudio.data.model.Servicio
import java.time.LocalDate
import java.time.YearMonth

// La "foto" de la reserva: en qué paso está y lo que el usuario fue eligiendo.
data class ReservaUiState(
    val paso: Int = 1,               // 1 a 5: en que paso esta
    val mesVisible: YearMonth = YearMonth.now(), // el mes que muestra el calendario: arranca en el actual
    val fecha: LocalDate? = null,    // null = todavía no eligió día
    val hora: String? = null,
    val servicio: Servicio? = null,
    val barbero: Barbero? = null,
    val notas: String = ""
)