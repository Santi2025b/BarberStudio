package com.proyect.barberstudio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// La tabla "usuarios": cada fila es una cuenta creada en este celular.
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    // El email es la clave primaria: no puede haber dos cuentas con el mismo email.
    @PrimaryKey
    val email: String,
    val nombre: String,
    val telefono: String,
    // Se guarda como texto. En una app real se guardaría un hash y la validaría un servidor.
    val contrasena: String
)
