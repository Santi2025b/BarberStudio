package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.data.local.UsuarioDao
import com.proyect.barberstudio.data.local.UsuarioEntity
import com.proyect.barberstudio.data.model.Usuario

// Cumple el contrato de UsuariosRepository guardando las cuentas en Room.
class UsuariosRepositoryRoom(
    private val usuarioDao: UsuarioDao
) : UsuariosRepository {

    override suspend fun registrar(
        nombre: String,
        email: String,
        telefono: String,
        contrasena: String
    ): Boolean {
        // El email se guarda siempre en minúsculas, así "Carlos@mail.com" y "carlos@mail.com" son la misma cuenta.
        val emailNormalizado = normalizarEmail(email)

        // Si ya hay una cuenta con ese email, no se puede crear otra.
        val existente = usuarioDao.buscarPorEmail(emailNormalizado)
        if (existente != null) {
            return false
        }

        // No existe: armo la fila y la guardo.
        val nuevoUsuario = UsuarioEntity(
            email = emailNormalizado,
            nombre = nombre,
            telefono = telefono,
            contrasena = contrasena
        )
        usuarioDao.guardarUsuario(nuevoUsuario)
        return true
    }

    override suspend fun iniciarSesion(email: String, contrasena: String): Usuario? {
        val emailNormalizado = normalizarEmail(email)

        // Si no existe una cuenta con ese email, no puede entrar.
        val entidad = usuarioDao.buscarPorEmail(emailNormalizado)
        if (entidad == null) {
            return null
        }

        // Si la contraseña no es la misma que la guardada, tampoco puede entrar.
        val contrasenaCorrecta = entidad.contrasena == contrasena
        if (!contrasenaCorrecta) {
            return null
        }

        // Todo coincide: devuelvo el usuario (sin la contraseña).
        val usuario = convertirAUsuario(entidad)
        return usuario
    }

    override suspend fun obtenerUsuario(email: String): Usuario? {
        val emailNormalizado = normalizarEmail(email)

        val entidad = usuarioDao.buscarPorEmail(emailNormalizado)
        if (entidad == null) {
            return null
        }

        val usuario = convertirAUsuario(entidad)
        return usuario
    }

    // Saca los espacios de los costados y pasa todo a minúsculas.
    private fun normalizarEmail(email: String): String {
        val sinEspacios = email.trim()
        val enMinusculas = sinEspacios.lowercase()
        return enMinusculas
    }

    // UsuarioEntity (una fila de la tabla) → Usuario (lo que usa la app)
    private fun convertirAUsuario(entidad: UsuarioEntity): Usuario {
        return Usuario(
            nombre = entidad.nombre,
            email = entidad.email,
            telefono = entidad.telefono
        )
    }
}
