package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.data.model.Turno

interface TurnosRepository {

    suspend fun obtenerTurnos(): List<Turno>

    suspend fun guardarTurno(turno: Turno)
}