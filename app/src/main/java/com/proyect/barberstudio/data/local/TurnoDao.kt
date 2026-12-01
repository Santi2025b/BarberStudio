package com.proyect.barberstudio.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Definimos las operaciones de acceso a datos
@Dao
interface TurnoDao {

    //Obtener todos los turnos ordenados por mas reciente
    @Query("SELECT * FROM turnos ORDER BY actualizado DESC")
    suspend fun obtenerTodos(): List<TurnoEntity>

    //Obtener la cantidad de turnos
    @Query("SELECT COUNT(*) FROM turnos")
    suspend fun contarTurnos(): Int

    //Guarda un turno, si ya existe lo reemplaza (borra e inserta el nuevo)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTurno(turno: TurnoEntity)
}