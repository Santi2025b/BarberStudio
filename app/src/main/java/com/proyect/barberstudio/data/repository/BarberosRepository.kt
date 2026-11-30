package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.data.model.Barbero

// El contrato, o sea el qué se puede pedir.
interface BarberosRepository {
    suspend fun obtenerBarberos(): List<Barbero>
}