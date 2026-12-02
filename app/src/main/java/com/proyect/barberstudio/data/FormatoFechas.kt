package com.proyect.barberstudio.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

// Convierte fechas y horas reales (LocalDate, LocalTime, YearMonth) en el texto que se muestra en pantalla.
// Toda la app escribe las fechas desde acá, así se ven siempre igual.
object FormatoFechas {

    // La posición 0 es el lunes: dayOfWeek.value va de 1 (lunes) a 7 (domingo), por eso se le resta 1.
    private val nombresDias = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

    // La posición 0 es enero: monthValue va de 1 (enero) a 12 (diciembre), por eso se le resta 1.
    private val nombresMeses = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )

    private val formatoHora = DateTimeFormatter.ofPattern("HH:mm")

    private fun nombreDia(fecha: LocalDate): String {
        val posicion = fecha.dayOfWeek.value - 1
        return nombresDias[posicion]
    }

    private fun nombreMes(numeroMes: Int): String {
        val posicion = numeroMes - 1
        return nombresMeses[posicion]
    }

    // "Viernes, 5 de diciembre"
    fun fechaLarga(fecha: LocalDate): String {
        val dia = nombreDia(fecha)
        val mes = nombreMes(fecha.monthValue)
        return dia + ", " + fecha.dayOfMonth + " de " + mes
    }

    // "Vie, 5 de diciembre"
    fun fechaCorta(fecha: LocalDate): String {
        val diaCorto = nombreDia(fecha).take(3)
        val mes = nombreMes(fecha.monthValue)
        return diaCorto + ", " + fecha.dayOfMonth + " de " + mes
    }

    // "Diciembre 2026", para el título del calendario
    fun tituloMes(mes: YearMonth): String {
        val nombre = nombreMes(mes.monthValue)
        val conMayuscula = nombre.replaceFirstChar { letra -> letra.uppercase() }
        return conMayuscula + " " + mes.year
    }

    // "DIC", para la cajita de fecha de las tarjetas
    fun mesCorto(fecha: LocalDate): String {
        val nombre = nombreMes(fecha.monthValue)
        return nombre.take(3).uppercase()
    }

    // "05", para la cajita de fecha de las tarjetas
    fun diaDosCifras(fecha: LocalDate): String {
        return fecha.dayOfMonth.toString().padStart(2, '0')
    }

    // "10:00"
    fun hora(hora: LocalTime): String {
        return hora.format(formatoHora)
    }

    // "10:00–10:45": la hora de inicio y la de fin, sumando lo que dura el servicio
    fun horario(inicio: LocalTime, duracionMin: Int): String {
        val fin = inicio.plusMinutes(duracionMin.toLong())
        return hora(inicio) + "–" + hora(fin)
    }
}
