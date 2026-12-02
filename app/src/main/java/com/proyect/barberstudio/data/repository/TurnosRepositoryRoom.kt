package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.local.TurnoDao
import com.proyect.barberstudio.data.local.TurnoEntity
import com.proyect.barberstudio.data.model.EstadoTurno
import com.proyect.barberstudio.data.model.Servicio
import com.proyect.barberstudio.data.model.Turno

class TurnosRepositoryRoom(
    private val turnoDao: TurnoDao
) : TurnosRepository {

    override suspend fun obtenerTurnos(emailUsuario: String): List<Turno> {
        //Obtener solo los registros de ese usuario.
        //Una cuenta nueva no tiene turnos: la lista llega vacia.
        val entidades = turnoDao.obtenerTurnosDe(emailUsuario)

        //Convertir cada registro a un objeto Turno
        val turnos = mutableListOf<Turno>()
        for(entidad in entidades){
            val turno = convertirATurno(entidad)
            turnos.add(turno)
        }

        return turnos
    }

    override suspend fun guardarTurno(emailUsuario: String, turno: Turno) {
        //Momento actual el milisegundos
        val ahora = System.currentTimeMillis()

        //Convertir turno a entidad de la bd, con su dueño
        val entidad = convertirAEntity(turno, emailUsuario, ahora)

        turnoDao.guardarTurno(entidad)
    }

    //TurnoEntity (un registro de la tabla) → Turno (lo que usa la app)
    private fun convertirATurno(entidad: TurnoEntity): Turno {
        //Armar el servicio a partir de el del turno
        val servicio = Servicio(
            id = entidad.servicioId,
            nombre = entidad.servicioNombre,
            descripcion = entidad.servicioDescripcion,
            precio = entidad.servicioPrecio,
            duracionMin = entidad.servicioDuracionMin,
            imagen = R.drawable.img_barber_bg
        )

        //Convertir el texto del estado a un valor del enum
        val estado = EstadoTurno.valueOf(entidad.estado)

        //Armar turno
        return Turno(
            id = entidad.id,
            dia = entidad.dia,
            mes = entidad.mes,
            fecha = entidad.fecha,
            horario = entidad.horario,
            servicio = servicio,
            barbero = entidad.barbero,
            estado = estado
        )
    }



    // Turno (lo que usa la app) → TurnoEntity (un registro de la tabla)
    private fun convertirAEntity(turno: Turno, emailUsuario: String, momento: Long): TurnoEntity {
        val servicio = turno.servicio
        val textoEstado = turno.estado.name   // EstadoTurno.CANCELADO → "CANCELADO"

        return TurnoEntity(
            emailUsuario = emailUsuario,
            id = turno.id,
            dia = turno.dia,
            mes = turno.mes,
            fecha = turno.fecha,
            horario = turno.horario,
            servicioId = servicio.id,
            servicioNombre = servicio.nombre,
            servicioDescripcion = servicio.descripcion,
            servicioPrecio = servicio.precio,
            servicioDuracionMin = servicio.duracionMin,
            barbero = turno.barbero,
            estado = textoEstado,
            actualizado = momento
        )
    }


}