package com.proyect.barberstudio.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Las operaciones que se pueden hacer sobre la tabla de usuarios.
@Dao
interface UsuarioDao {

    // Guarda una cuenta nueva.
    // ABORT: si ya existe una cuenta con ese email, Room no la pisa y lanza un error.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun guardarUsuario(usuario: UsuarioEntity)

    // Busca la cuenta de ese email. Si no existe, devuelve null.
    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): UsuarioEntity?
}
