package com.proyect.barberstudio.data.model

// Un usuario tal como lo usa la app.
// No lleva la contraseña: ninguna pantalla la necesita mostrar.
data class Usuario(
    val nombre: String,
    val email: String,
    val telefono: String
)
