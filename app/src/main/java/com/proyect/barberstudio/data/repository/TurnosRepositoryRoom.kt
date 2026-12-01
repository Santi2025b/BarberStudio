package com.proyect.barberstudio.data.repository

import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.DatosDePrueba
import com.proyect.barberstudio.data.local.TurnoDao
import com.proyect.barberstudio.data.local.TurnoEntity
import com.proyect.barberstudio.data.model.EstadoTurno
import com.proyect.barberstudio.data.model.Servicio
import com.proyect.barberstudio.data.model.Turno

class TurnosRepositoryRoom(
    private val turnoDao: TurnoDao
) : TurnosRepository {

    override suspend fun obtenerTurnos(): List<Turno> {
        //Si la bd esta vacia carga datos de prueba
        val cantidad = turnoDao.contarTurnos()
        if(cantidad == 0){
            cargarTurnosDePrueba()
        }

        //Obtener los registros de la tabla
        val entidades = turnoDao.obtenerTodos()

        //Convertir cada registro a un objeto Turno
        val turnos = mutableListOf<Turno>()
        for(entidad in entidades){
            val turno = convertirATurno(entidad)
            turnos.add(turno)
        }

        return turnos
    }

    // Guarda en la base los turnos de DatosDePrueba (solo se usa cuando la base está vacía).
    private suspend fun cargarTurnosDePrueba() {
        val ahora = System.currentTimeMillis()
        val todos = DatosDePrueba.turnosProximos + DatosDePrueba.turnosPasados

        var posicion = 0
        for (turno in todos) {
            // Al primero de la lista le toca el momento más reciente, al segundo uno un poquito anterior...
            // Así, al ordenar por "actualizado", quedan en el mismo orden que en DatosDePrueba.
            val momento = ahora - posicion
            val entidad = convertirAEntity(turno, momento)
            turnoDao.guardarTurno(entidad)
            posicion = posicion + 1
        }

    }

    override suspend fun guardarTurno(turno: Turno) {
        //Momento actual el milisegundos
        val ahora = System.currentTimeMillis()

        //Convertir turno a entidad de la bd
        val entidad = convertirAEntity(turno, ahora)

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
    private fun convertirAEntity(turno: Turno, momento: Long): TurnoEntity {
        val servicio = turno.servicio
        val textoEstado = turno.estado.name   // EstadoTurno.CANCELADO → "CANCELADO"

        return TurnoEntity(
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