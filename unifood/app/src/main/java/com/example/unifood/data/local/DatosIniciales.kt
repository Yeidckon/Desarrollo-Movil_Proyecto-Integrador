package com.example.unifood.data.local

import com.example.unifood.domain.PasswordHasher

/**
 * Datos de demostración que se cargan la primera vez que se abre la app.
 * Coordenadas aproximadas alrededor de la Facultad de Ingeniería Mochis (UAS).
 */
class DatosIniciales(private val db: UnifoodDatabase) {

    suspend fun cargarSiVacio() {
        if (db.usuarioDao().contar() == 0) {
            val sal = PasswordHasher.generarSal()
            db.usuarioDao().insertar(
                UsuarioEntity(
                    nombre = "Estudiante Demo",
                    correo = CORREO_DEMO,
                    hashContrasena = PasswordHasher.hash(CONTRASENA_DEMO, sal),
                    sal = sal
                )
            )
        }
        if (db.establecimientoDao().contar() > 0) return

        val estDao = db.establecimientoDao()
        val prodDao = db.productoDao()

        val ingenieria = estDao.insertar(
            EstablecimientoEntity(
                nombre = "Cafetería de Ingeniería",
                descripcion = "Desayunos, tortas y comida casera junto a los laboratorios.",
                direccion = "Edificio de Ingeniería, Campus Los Mochis",
                latitud = 25.81405, longitud = -108.97985,
                categorias = "Desayuno|Comida Mexicana",
                precioMin = 35, precioMax = 120,
                horaApertura = 6 * 60 + 30, horaCierre = 23 * 60 + 59,
                colorArgb = 0xFF8D6E63, calificacionBase = 4.5, resenasBase = 18
            )
        )
        val ciencias = estDao.insertar(
            EstablecimientoEntity(
                nombre = "Cafetería de Ciencias",
                descripcion = "Café de especialidad, bebidas frías y pan dulce.",
                direccion = "Edificio de Ciencias, Campus Los Mochis",
                latitud = 25.81290, longitud = -108.97890,
                categorias = "Desayuno|Bebidas|Saludable",
                precioMin = 25, precioMax = 90,
                horaApertura = 7 * 60, horaCierre = 23 * 60 + 59,
                colorArgb = 0xFF6D8B74, calificacionBase = 4.5, resenasBase = 18
            )
        )
        val central = estDao.insertar(
            EstablecimientoEntity(
                nombre = "Cafetería Central",
                descripcion = "Comida corrida y antojitos para la hora del almuerzo.",
                direccion = "Plaza central, Campus Los Mochis",
                latitud = 25.81345, longitud = -108.98110,
                categorias = "Comida Mexicana|Bebidas",
                precioMin = 40, precioMax = 150,
                horaApertura = 11 * 60, horaCierre = 15 * 60,
                colorArgb = 0xFF5C6BC0, calificacionBase = 4.0, resenasBase = 31
            )
        )
        val derecho = estDao.insertar(
            EstablecimientoEntity(
                nombre = "Snack Derecho",
                descripcion = "Snacks, burritos y bebidas para llevar entre clases.",
                direccion = "Facultad de Derecho, Campus Los Mochis",
                latitud = 25.81500, longitud = -108.97840,
                categorias = "Desayuno|Comida Mexicana|Snacks",
                precioMin = 30, precioMax = 85,
                horaApertura = 7 * 60, horaCierre = 23 * 60 + 59,
                colorArgb = 0xFFA1887F, calificacionBase = 4.2, resenasBase = 12
            )
        )

        prodDao.insertarTodos(
            listOf(
                p(ingenieria, "Torta Cubana", "Pierna, jamón, salchicha, queso y aguacate", 85, "Tortas", 4.0, true, 0xFFE57373),
                p(ingenieria, "Chilaquiles verdes", "Con pollo, crema y queso fresco", 70, "Desayunos", 4.6, false, 0xFF66BB6A),
                p(ingenieria, "Huevos a la mexicana", "Con frijoles y tortillas", 60, "Desayunos", 4.3, false, 0xFFFFA726),
                p(ingenieria, "Comida corrida", "Guisado del día, arroz, frijoles y agua", 95, "Comidas", 4.4, false, 0xFF8D6E63),
                p(ingenieria, "Agua fresca 1 L", "Horchata, jamaica o limón", 30, "Bebidas", 4.5, false, 0xFF4FC3F7),

                p(ciencias, "Café Americano", "Grano de Sinaloa, 12 oz", 25, "Bebidas calientes", 4.5, true, 0xFFA1887F),
                p(ciencias, "Capuchino", "Leche entera o deslactosada", 45, "Bebidas calientes", 4.7, false, 0xFF795548),
                p(ciencias, "Frappé de moka", "Con crema batida", 60, "Bebidas frías", 4.4, false, 0xFF6D4C41),
                p(ciencias, "Ensalada César", "Lechuga, pollo a la plancha y aderezo", 70, "Saludable", 4.0, true, 0xFF81C784),
                p(ciencias, "Concha rellena", "Pan dulce del día", 25, "Panadería", 4.2, false, 0xFFFFCC80),

                p(central, "Tacos dorados (4)", "De papa o pollo con repollo y salsa", 65, "Antojitos", 4.3, false, 0xFFFFB74D),
                p(central, "Enchiladas suizas", "Con arroz y frijoles", 90, "Comidas", 4.1, false, 0xFF9CCC65),
                p(central, "Pozole rojo", "Martes y jueves", 85, "Comidas", 4.6, false, 0xFFE53935),
                p(central, "Refresco 600 ml", "Varios sabores", 25, "Bebidas", 4.0, false, 0xFF29B6F6),

                p(derecho, "Burrito de Machaca", "Tortilla de harina, machaca y huevo", 55, "Burritos", 5.0, true, 0xFFFFB74D),
                p(derecho, "Burrito de frijol con queso", "Ideal para el desayuno", 40, "Burritos", 4.4, false, 0xFFD4A373),
                p(derecho, "Papitas con chile", "Bolsa con limón y salsa", 30, "Snacks", 4.1, false, 0xFFFFD54F),
                p(derecho, "Té helado", "Durazno o limón", 30, "Bebidas", 4.2, false, 0xFF4DB6AC)
            )
        )
    }

    private fun p(
        establecimientoId: Long, nombre: String, descripcion: String, precio: Int,
        categoria: String, calificacion: Double, popular: Boolean, color: Long
    ) = ProductoEntity(
        establecimientoId = establecimientoId, nombre = nombre, descripcion = descripcion,
        precio = precio, categoria = categoria, calificacion = calificacion,
        popular = popular, colorArgb = color
    )

    companion object {
        const val CORREO_DEMO = "demo@uas.edu.mx"
        const val CONTRASENA_DEMO = "unifood123"
    }
}
