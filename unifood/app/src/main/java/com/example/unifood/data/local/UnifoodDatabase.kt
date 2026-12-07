package com.example.unifood.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UsuarioEntity::class,
        EstablecimientoEntity::class,
        ProductoEntity::class,
        FavoritoEntity::class,
        CalificacionEntity::class,
        PedidoEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class UnifoodDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun establecimientoDao(): EstablecimientoDao
    abstract fun productoDao(): ProductoDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun calificacionDao(): CalificacionDao
    abstract fun pedidoDao(): PedidoDao

    companion object {
        @Volatile
        private var instancia: UnifoodDatabase? = null

        /** Singleton seguro entre hilos (double-checked locking). */
        fun obtener(context: Context): UnifoodDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    UnifoodDatabase::class.java,
                    "unifood.db"
                ).build().also { instancia = it }
            }
    }
}
