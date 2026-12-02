package com.proyect.barberstudio.data
import com.proyect.barberstudio.data.model.Barbero
import com.proyect.barberstudio.R
import com.proyect.barberstudio.data.model.Producto
import com.proyect.barberstudio.data.model.Servicio
import com.proyect.barberstudio.data.model.Turno
import com.proyect.barberstudio.data.model.EstadoTurno
import java.time.LocalDate
import java.time.LocalTime

// Datos falsos para mostrar en las pantallas mientras no tengamos base de datos ni servidor.
// Es un "object": existe UNA sola instancia en toda la app y se usa sin crearla (DatosDePrueba.servicios).
// Estos textos NO van en strings.xml: strings.xml es para los textos de la interfaz (títulos, botones).

object DatosDePrueba {

    const val NOMBRE_USUARIO = "Carlos"

    // no tenemos fotos de cada servicio, a usamos la de la barbería para todos.

    val servicios = listOf(
        Servicio(1, "Corte de autor", "Corte a medida, lavado y peinado.", 15000, 30, R.drawable.img_barber_bg),
        Servicio(2, "Arreglo de barba", "Forma, detalles y un acabado prolijo.", 6000, 20, R.drawable.img_barber_bg),
        Servicio(3, "Corte + barba", "Renová tu estilo de principio a fin.", 20000, 45, R.drawable.img_barber_bg),
        Servicio(4, "Afeitado con toalla caliente", "Afeitado al ras y un momento de relax.", 10000, 30, R.drawable.img_barber_bg)
    )

    val productos = listOf(
        Producto(1, "Cera para peinado", "Fijación media, acabado mate.", 1250, R.drawable.img_barber_bg),
        Producto(2, "Champú hidratante", "Para uso diario.", 850, R.drawable.img_barber_bg),
        Producto(3, "Gel fijador", "Fijación fuerte, sin residuos.", 900, R.drawable.img_barber_bg)
    )


    // Turnos de ejemplo para los @Preview (la app de verdad usa los que están guardados en Room).
    val proximoTurno = Turno(
        id = 1,
        fecha = LocalDate.of(2026, 12, 11),
        hora = LocalTime.of(10, 0),
        servicio = servicios[2],
        barbero = "Oscar Lazar"
    )

    val turnosProximos = listOf(
        proximoTurno,
        Turno(2, LocalDate.of(2026, 12, 18), LocalTime.of(18, 0), servicios[0], "Leo Martínez")
    )

    val turnosPasados = listOf(
        Turno(3, LocalDate.of(2026, 11, 27), LocalTime.of(10, 0), servicios[2], "Marcos Red", EstadoTurno.COMPLETADO),
        Turno(4, LocalDate.of(2026, 11, 13), LocalTime.of(17, 0), servicios[0], "Matías Rojas", EstadoTurno.COMPLETADO),
        Turno(5, LocalDate.of(2026, 10, 30), LocalTime.of(11, 0), servicios[2], "Santiago Barreto", EstadoTurno.CANCELADO)
    )

    // ---------- Reservar turno ----------

    val barberos = listOf(
        Barbero(1, "Marcos Red", "Degradados y diseño de barba", 4.9, 128),
        Barbero(2, "Leo Martinez", "Textura y cortes modernos", 4.8, 96),
        Barbero(3, "James Mamani", "Cortes clásicos y afeitados", 4.8, 112),
        Barbero(4, "Gold D Roger", "Precisión y peinado", 4.6, 84)
    )

    // La opción "Cualquier barbero disponible". Es un Barbero más, con id 0.
    // Así el resto del código la trata igual que a los otros: se elige, se guarda y va en el turno.
    val cualquierBarbero = Barbero(0, "Cualquier barbero", "El mismo cuidado, con todo el equipo", 0.0, 0)

    val horarios = listOf("09:00", "09:30", "10:00", "11:00", "13:00", "14:30")
}
