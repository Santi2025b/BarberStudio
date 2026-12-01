package com.proyect.barberstudio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "turnos")
data class TurnoEntity(
    @PrimaryKey
    val id: Int,                   // el id del turno: no se puede repetir en la tabla
    val dia: String,               // "16"
    val mes: String,               // "OCT"
    val fecha: String,             // "Viernes, 16 de octubre"
    val horario: String,           // "10:00–10:45"

    // ----- los datos del servicio, uno por columna -----
    val servicioId: Int,
    val servicioNombre: String,
    val servicioDescripcion: String,
    val servicioPrecio: Int,
    val servicioDuracionMin: Int,

    val barbero: String,
    val estado: String,            // el nombre del EstadoTurno, como texto

    // Cuándo se guardó o se cambió por última vez (en milisegundos).
    // Lo usamos para ordenar el historial: lo último que pasó, arriba.
    val actualizado: Long
)
