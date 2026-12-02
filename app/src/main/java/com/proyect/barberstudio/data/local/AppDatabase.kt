package com.proyect.barberstudio.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TurnoEntity::class, UsuarioEntity::class], //Lista de las tablas/entidades
    version = 4, //Version del schema, si este cambia hay que cambiar la version.
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    //Room implementara la funcion para devolver el dao de turnos
    abstract fun turnoDao(): TurnoDao

    //Room implementara la funcion para devolver el dao de usuarios
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        @Volatile //Las lecturas/escrituras son atomicas para todos lo hilos que accedan a la propiedad
        private var instancia: AppDatabase? = null

        fun obtenerBaseDeDatos(context: Context): AppDatabase {

            //Si ya existe la instancia la devolvemos
            //Es necesario guardarlo en una variable ya que "instancia" puede cambiar en cualquier momento
            val instanciaGuardada = instancia
            if(instanciaGuardada != null) return instanciaGuardada

            synchronized(this){
                //Volvemos a preguntar si no se creo aun. Otro hilo pudo haberlo hecho
                val instanciaOtraVez = instancia
                if(instanciaOtraVez != null) return instanciaOtraVez

                //Ahora si creamos la bd
                val nuevaBase = Room.databaseBuilder(
                    context = context.applicationContext, //Vive lo que viva la app
                    klass = AppDatabase::class.java,
                    name = "barberstudio.db"
                )
                    // Si cambia la version, Room borra la base vieja y la crea de nuevo con las tablas nuevas.
                    // Es lo mas simple: solo se pierden los datos de prueba guardados.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()

                //Guardamos la instancia y la devolvemos
                instancia = nuevaBase
                return nuevaBase
            }
        }
    }
}