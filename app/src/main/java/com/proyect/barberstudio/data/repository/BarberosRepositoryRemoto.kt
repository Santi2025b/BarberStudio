package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.data.model.Barbero
import com.proyect.barberstudio.data.remote.BarberApiService
import com.proyect.barberstudio.data.remote.BarberoDto

// Cumple el contrato pidiendo los barberos a nuestra API con Retrofit.
// Recibe el apiService por el constructor
class BarberosRepositoryRemoto (private val api: BarberApiService) : BarberosRepository {

    override suspend fun obtenerBarberos(): List<Barbero> {
        // 1) Hago la petición. Si falla (sin internet), el error "sube" hasta el ViewModel.
        val dtos = api.obtenerBarberos()

        // 2) Convierto cada BarberoDto en un Barbero
        val barberos = mutableListOf<Barbero>()
        for (dto in dtos) {
            val barbero = convertirABarbero(dto)
            barberos.add(barbero)
        }
        return barberos
    }

    // BarberoDto (lo que viene de internet) → Barbero (lo que usa la app)
    private fun convertirABarbero(dto: BarberoDto): Barbero {
        return Barbero(
            id = dto.id,
            nombre = dto.nombre,
            especialidad = dto.especialidad,
            puntaje = dto.puntaje,
            resenas = dto.resenas
        )
    }
}