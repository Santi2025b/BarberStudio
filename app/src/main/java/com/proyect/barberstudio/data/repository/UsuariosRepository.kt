package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.data.model.Usuario

// Lo que se le puede pedir al repositorio de usuarios.
// No dice de dónde salen los datos (hoy de Room, mañana podría ser un servidor).
interface UsuariosRepository {

    // Crea la cuenta. Devuelve false si ya existe una cuenta con ese email.
    suspend fun registrar(nombre: String, email: String, telefono: String, contrasena: String): Boolean

    // Devuelve el usuario si el email existe y la contraseña coincide. Si no, devuelve null.
    suspend fun iniciarSesion(email: String, contrasena: String): Usuario?

    // Devuelve los datos de la cuenta de ese email, o null si no existe.
    suspend fun obtenerUsuario(email: String): Usuario?
}
