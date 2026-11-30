package com.proyect.barberstudio.data.remote

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

// El "molde" de UN barbero tal como viene en barberos.json.
// Cada propiedad coincide con una clave del JSON.

@Keep //
data class BarberoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("especialidad") val especialidad: String,
    @SerializedName("puntaje") val puntaje: Double,
    @SerializedName("resenas") val resenas: Int
)