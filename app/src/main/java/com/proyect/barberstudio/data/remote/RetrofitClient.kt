package com.proyect.barberstudio.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// "object" = existe una sola vez en toda la app.
object RetrofitClient {

    // La rama de GitHub de donde se lee el JSON.
    private const val RAMA = "carlos"

    // La dirección base de nuestra API. Debe terminar en "/".
    private const val BASE_URL = "https://raw.githubusercontent.com/Santi2025b/BarberStudio/$RAMA/api/"

    // Se crea la primera vez que alguien lo usa, y después siempre es el mismo (by lazy).
    val apiService: BarberApiService by lazy {
        crearApiService()
    }

    private fun crearApiService(): BarberApiService {
        // 1) El traductor de JSON a objetos de Kotlin
        val conversor = GsonConverterFactory.create()

        // 2) Armo Retrofit con la dirección base y el traductor (patrón Builder)
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(conversor)
            .build()

        // 3) Le pido a Retrofit que escriba el código de mi interfaz
        val servicio = retrofit.create(BarberApiService::class.java)
        return servicio
    }
}