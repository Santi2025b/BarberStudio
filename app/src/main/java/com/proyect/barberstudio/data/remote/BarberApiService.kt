package com.proyect.barberstudio.data.remote

import retrofit2.http.GET

// Los pedidos que le podemos hacer a nuestra API.
// Solo declaramos qué pedidos existen. El codigo lo arma Retrofit.
interface BarberApiService {

    // GET a "dirección base + barberos.json".
    @GET("barberos.json")
    suspend fun obtenerBarberos(): List<BarberoDto> // Devuelve la lista ya convertida por Gson.
}