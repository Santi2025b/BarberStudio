package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.data.model.Turno

interface TurnosRepository {

    // Trae solo los turnos del usuario con ese email
    suspend fun obtenerTurnos(emailUsuario: String): List<Turno>

    // Guarda el turno como turno de ese usuario
    suspend fun guardarTurno(emailUsuario: String, turno: Turno)
}