package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.local.TurnoDao
import com.proyect.barberstudio.data.local.TurnoEntity
import com.proyect.barberstudio.data.model.EstadoTurno
import com.proyect.barberstudio.data.model.Servicio
import com.proyect.barberstudio.data.model.Turno
import java.time.LocalDate
import java.time.LocalTime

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

        //Convertir los textos guardados ("2026-12-05" y "10:00") en fecha y hora reales
        val fecha = LocalDate.parse(entidad.fecha)
        val hora = LocalTime.parse(entidad.hora)

        //Armar turno
        return Turno(
            id = entidad.id,
            fecha = fecha,
            hora = hora,
            servicio = servicio,
            barbero = entidad.barbero,
            estado = estado
        )
    }



    // Turno (lo que usa la app) → TurnoEntity (un registro de la tabla)
    private fun convertirAEntity(turno: Turno, emailUsuario: String, momento: Long): TurnoEntity {
        val servicio = turno.servicio
        val textoEstado = turno.estado.name   // EstadoTurno.CANCELADO → "CANCELADO"
        val textoFecha = turno.fecha.toString() // 2026-12-05 → "2026-12-05"
        val textoHora = turno.hora.toString()   // 10:00 → "10:00"

        return TurnoEntity(
            emailUsuario = emailUsuario,
            id = turno.id,
            fecha = textoFecha,
            hora = textoHora,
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