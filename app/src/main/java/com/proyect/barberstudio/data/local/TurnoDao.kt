package com.proyect.barberstudio.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Definimos las operaciones de acceso a datos
@Dao
interface TurnoDao {

    //Obtener solo los turnos de un usuario, ordenados por mas reciente
    @Query("SELECT * FROM turnos WHERE emailUsuario = :emailUsuario ORDER BY actualizado DESC")
    suspend fun obtenerTurnosDe(emailUsuario: String): List<TurnoEntity>

    //Guarda un turno, si ya existe (mismo email y mismo id) lo reemplaza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTurno(turno: TurnoEntity)
}