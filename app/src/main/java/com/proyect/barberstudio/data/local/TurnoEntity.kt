package com.proyect.barberstudio.data.local

import androidx.room.Entity

// La clave es doble (email + id): el turno 1 de Carlos y el turno 1 de Santi son filas distintas.
@Entity(tableName = "turnos", primaryKeys = ["emailUsuario", "id"])
data class TurnoEntity(
    val emailUsuario: String,      // el dueño del turno (el email de su cuenta)
    val id: Int,                   // el número del turno dentro de los turnos de ese usuario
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
