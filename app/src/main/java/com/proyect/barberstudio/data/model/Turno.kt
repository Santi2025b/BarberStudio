package com.proyect.barberstudio.data.model

import java.time.LocalDate
import java.time.LocalTime

// Un turno reservado por el cliente.
// La fecha y la hora son tipos de fecha reales: así la app puede compararlas con hoy y ordenarlas.
data class Turno(
    val id: Int,
    val fecha: LocalDate,   // 2026-12-05
    val hora: LocalTime,    // 10:00
    val servicio: Servicio, // una data class puede tener adentro otra data class
    val barbero: String,

    val estado: EstadoTurno = EstadoTurno.CONFIRMADO
)
