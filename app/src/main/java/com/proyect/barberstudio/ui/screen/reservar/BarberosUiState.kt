package com.proyect.barberstudio.ui.screen.reservar

import com.proyect.barberstudio.data.model.Barbero

// La "foto" de los barberos. Arranca cargando y sin datos.
data class BarberosUiState(
    val cargando: Boolean = true,      // true mientras esperamos la respuesta de internet
    val hayError: Boolean = false,     // true si la petición falló (por ejemplo, sin internet)
    val barberos: List<Barbero> = emptyList()
)