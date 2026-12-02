package com.proyect.barberstudio.ui.screen.reservar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.DatosDePrueba
import com.proyect.barberstudio.data.FormatoFechas
import com.proyect.barberstudio.ui.components.BarraContinuar
import com.proyect.barberstudio.ui.components.TituloPaso
import com.proyect.barberstudio.ui.theme.BarberStudioTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

// Paso 1: elegir día y hora. No guarda nada: recibe lo elegido y avisa los toques.
@Composable
fun PasoFechaHora(
    mesVisible: YearMonth,          // el mes que muestra el calendario
    fechaElegida: LocalDate?,       // null = todavía no eligió día
    horaElegida: String?,           // null = todavía no eligió hora
    horarios: List<String>,
    resumen: String,                // "Vie, 5 de diciembre · 10:00" (lo arma ReservarTurnoScreen)
    puedeIrAlMesAnterior: Boolean,
    puedeIrAlMesSiguiente: Boolean,
    onMesAnterior: () -> Unit,
    onMesSiguiente: () -> Unit,
    onFechaClick: (LocalDate) -> Unit,
    onHoraClick: (String) -> Unit,
    onContinuar: () -> Unit
) {
    // El día y la hora de este momento, según el reloj del celular.
    val ahora = LocalDateTime.now()

    // Todos los pasos tienen esta forma: arriba el contenido (se scrollea), abajo la BarraContinuar (fija)
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f) // ocupa todo el alto menos lo que necesita la barra de abajo
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            TituloPaso(titulo = stringResource(R.string.reservar_fecha_titulo))

            Spacer(modifier = Modifier.height(16.dp))

            // Título del mes con las flechas para cambiar de mes
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = FormatoFechas.tituloMes(mesVisible),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMesAnterior, enabled = puedeIrAlMesAnterior) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.reservar_mes_anterior)
                    )
                }
                IconButton(onClick = onMesSiguiente, enabled = puedeIrAlMesSiguiente) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.reservar_mes_siguiente)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Calendario(
                mesVisible = mesVisible,
                fechaElegida = fechaElegida,
                horarios = horarios,
                ahora = ahora,
                onFechaClick = onFechaClick
            )

            // Los horarios aparecen recién cuando hay un día elegido.
            // Adentro del if, Kotlin ya sabe que fechaElegida NO es null.
            if (fechaElegida != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = FormatoFechas.fechaLarga(fechaElegida), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                // chunked(3) parte la lista en grupos de 3: [[09:00, 09:30, 10:00], [11:00, 13:00, 14:30]]
                // Cada grupo es una fila.
                horarios.chunked(3).forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fila.forEach { hora ->
                            val elegida = hora == horaElegida
                            // Un horario de hoy que ya pasó se muestra apagado y no se puede tocar.
                            val yaPaso = horaYaPaso(fechaElegida, hora, ahora)
                            // FilterChip: el botoncito que se "prende" al elegirlo (fondo celeste)
                            FilterChip(
                                selected = elegida,
                                onClick = { onHoraClick(hora) },
                                enabled = !yaPaso,
                                label = {
                                    Text(text = hora, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                },
                                // El tilde solo si está elegida. Mismo truco que el ojito de AppTextField:
                                // un ícono o null.
                                leadingIcon = if (elegida) {
                                    { Icon(imageVector = Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else {
                                    null
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        BarraContinuar(
            resumen = resumen,
            textoBoton = stringResource(R.string.reservar_continuar),
            habilitado = fechaElegida != null && horaElegida != null, // && = "y": los dos tienen que estar
            onClick = onContinuar
        )
    }
}

// ----- Reglas para saber qué se puede elegir -----

// true si ese horario de ese día ya pasó (o es justo ahora).
private fun horaYaPaso(fecha: LocalDate, hora: String, ahora: LocalDateTime): Boolean {
    val horaReal = LocalTime.parse(hora)
    val momentoDelTurno = LocalDateTime.of(fecha, horaReal)
    val esDespuesDeAhora = momentoDelTurno.isAfter(ahora)
    return !esDespuesDeAhora
}

// true si a ese día le queda por lo menos un horario que todavía no pasó.
private fun leQuedanHorarios(fecha: LocalDate, horarios: List<String>, ahora: LocalDateTime): Boolean {
    for (hora in horarios) {
        if (!horaYaPaso(fecha, hora, ahora)) {
            return true
        }
    }
    return false
}

// Un día se puede elegir si: no es anterior a hoy, no es domingo (está cerrado) y le quedan horarios.
private fun diaDisponible(fecha: LocalDate, horarios: List<String>, ahora: LocalDateTime): Boolean {
    val hoy = ahora.toLocalDate()
    if (fecha.isBefore(hoy)) {
        return false
    }
    if (fecha.dayOfWeek == DayOfWeek.SUNDAY) {
        return false
    }
    return leQuedanHorarios(fecha, horarios, ahora)
}

// El calendario del mes: una fila con las letras de los días y debajo una fila por semana.
@Composable
private fun Calendario(
    mesVisible: YearMonth,
    fechaElegida: LocalDate?,
    horarios: List<String>,
    ahora: LocalDateTime,
    onFechaClick: (LocalDate) -> Unit
) {
    val hoy = ahora.toLocalDate()

    // ¿En qué día de la semana cae el 1 del mes? dayOfWeek.value: lunes = 1 ... domingo = 7.
    // Si cae jueves (4), antes del 1 van 3 huecos vacíos (lunes, martes y miércoles).
    val primerDiaDelMes = mesVisible.atDay(1)
    val huecosAntesDelPrimero = primerDiaDelMes.dayOfWeek.value - 1

    // Las celdas: primero los huecos (null) y después cada día del mes como fecha real.
    // List<LocalDate?> = lista de fechas que PUEDEN ser null (los huecos del principio).
    val celdas = mutableListOf<LocalDate?>()
    for (numeroHueco in 1..huecosAntesDelPrimero) {
        celdas.add(null)
    }
    val diasDelMes = mesVisible.lengthOfMonth() // 28, 29, 30 o 31 según el mes
    for (numeroDia in 1..diasDelMes) {
        val fecha = mesVisible.atDay(numeroDia)
        celdas.add(fecha)
    }

    // De a 7 celdas: cada grupo es una semana, o sea, una fila del calendario.
    val semanas = celdas.chunked(7)

    Column {
        // Fila de letras: L M X J V S D (vienen del string-array)
        Row(modifier = Modifier.fillMaxWidth()) {
            stringArrayResource(R.array.dias_semana_corto).forEach { letra ->
                Text(
                    text = letra,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        semanas.forEach { semana ->
            Row(modifier = Modifier.fillMaxWidth()) {
                semana.forEach { fecha ->
                    var elegido = false
                    var esHoy = false
                    var disponible = false
                    if (fecha != null) {
                        elegido = fecha == fechaElegida
                        esHoy = fecha == hoy
                        disponible = diaDisponible(fecha, horarios, ahora)
                    }
                    DiaCelda(
                        fecha = fecha,
                        elegido = elegido,
                        esHoy = esHoy,
                        disponible = disponible,
                        onClick = {
                            if (fecha != null) {
                                onFechaClick(fecha)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                // La última semana puede tener menos de 7 días: rellenamos lo que falta con espacio vacío
                repeat(7 - semana.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// Un día del calendario: un círculo con el número. Azul si está elegido, gris claro si no se puede elegir,
// y con un borde fino si es hoy.
@Composable
private fun DiaCelda(
    fecha: LocalDate?,
    elegido: Boolean,
    esHoy: Boolean,
    disponible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // El borde de hoy: solo si es hoy y no está elegido (si está elegido ya se ve el círculo azul).
    // En los demás días el borde existe pero es transparente, así no se ve.
    var colorBorde = Color.Transparent
    if (esHoy && !elegido) {
        colorBorde = MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = modifier
            .aspectRatio(1f) // cuadrada: alto igual al ancho
            .padding(3.dp)
            .clip(CircleShape) // recorta en círculo: el fondo y el efecto del toque quedan redondos
            .background(if (elegido) MaterialTheme.colorScheme.primary else Color.Transparent)
            .border(width = 1.dp, color = colorBorde, shape = CircleShape)
            .clickable(enabled = disponible, onClick = onClick), // si no está disponible, no se puede tocar
        contentAlignment = Alignment.Center
    ) {
        if (fecha != null) {
            Text(
                text = fecha.dayOfMonth.toString(),
                fontSize = 14.sp,
                fontWeight = if (elegido) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    elegido -> MaterialTheme.colorScheme.onPrimary   // blanco sobre azul
                    disponible -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.outline        // gris claro: no se puede elegir
                }
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
fun PasoFechaHoraPreview() {
    BarberStudioTheme {
        PasoFechaHora(
            mesVisible = YearMonth.of(2026, 12),
            fechaElegida = LocalDate.of(2026, 12, 11),
            horaElegida = "10:00",
            horarios = DatosDePrueba.horarios,
            resumen = "Vie, 11 de diciembre · 10:00",
            puedeIrAlMesAnterior = false,
            puedeIrAlMesSiguiente = true,
            onMesAnterior = {},
            onMesSiguiente = {},
            onFechaClick = {},
            onHoraClick = {},
            onContinuar = {}
        )
    }
}
