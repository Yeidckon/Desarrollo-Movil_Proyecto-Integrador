# Desarrollo-Movil_Proyecto-Integrador
Desarrollo Movil Nativo - Ficha tecnica

IDE - Android Studio

Versión: Quail 3 | 2026.1.3

Justificación: integra editor, compilador Gradle, depurador y conexión a dispositivo físico en un solo entorno.

SDK - Android Software Development Kit

Versiones instaladas:
- SDK Platform: Android 17.0 "CinnamonBun", API 37.0, revisión 2
- Android 15.0 "VanillaIceCream", API 35
- Android 14.0 "UpsideDownCake", API 34
- SDK Build-Tools: 36.0.0
- SDK Platform-Tools: 37.0.1

Justificación: estas piezas traducen el código a formato APK y permiten la comunicación entre el IDE y el sistema Android real.

Lenguaje - Kotlin

Versión: la incluida por defecto en Android Studio Quail 3

Justificación: lenguaje oficial de Android desde 2019, interoperable con Java.

---

# UniFood v1.1.0 — Guía de uso y documentación técnica

App nativa Android (Kotlin + Jetpack Compose) para consultar las cafeterías del campus UAS Los Mochis: menú, calificaciones, ubicación, favoritos, mapa en tiempo real y pedidos con seguimiento.

## Cuenta de demostración
- Correo: `demo@uas.edu.mx`
- Contraseña: `unifood123`

También se puede crear una cuenta nueva desde la pestaña **Crear cuenta**.

## Funciones
| Módulo | Qué hace |
|---|---|
| Inicio de sesión / registro | Validación en línea, contraseña con hash PBKDF2-HMAC-SHA256 y sal única, sesión persistente con DataStore |
| Inicio | Búsqueda, filtros por estado, favoritos, categoría y rango de precio; contador "en vivo" |
| Detalle | Menú por categorías, carrito, calificar (1–5 estrellas + comentario), favorito, mini-mapa, "Cómo llegar" |
| Mapa | OpenStreetMap (osmdroid), marcadores verdes/rojos según horario, "Mi ubicación", registrar establecimientos que aparecen al instante |
| Pedidos | Checkout (entrega, hora, fecha, pago) y seguimiento PENDIENTE → EN PREPARACIÓN → LISTO con WorkManager y notificaciones |
| Perfil | Estadísticas, preferencia de notificaciones, cerrar sesión |

## Arquitectura
MVVM con capas `ui` (Compose + ViewModel + StateFlow) → `data/repository` (interfaces) → `data/local` (Room) / `data/prefs` (DataStore) y `domain` (modelos y reglas puras). Inyección de dependencias manual con `di/AppContainer`.

## Compilar y probar
```bash
./gradlew assembleDebug                      # APK de depuración
./gradlew testDebugUnitTest                  # 89 pruebas unitarias
./gradlew createDebugUnitTestCoverageReport  # cobertura (JaCoCo)
./gradlew connectedDebugAndroidTest          # 13 pruebas instrumentadas (emulador/dispositivo)
```

## Versión firmada (release)
Los secretos **no** se versionan: se leen de variables de entorno (o de `keystore.properties`, excluido por `.gitignore`).
```bash
export UNIFOOD_KEYSTORE=/ruta/unifood-release.jks
export UNIFOOD_STORE_PASS=********
export UNIFOOD_KEY_ALIAS=unifood
export UNIFOOD_KEY_PASS=********
./gradlew assembleRelease bundleRelease
```
Salida: `app/build/outputs/apk/release/app-release.apk` y `app/build/outputs/bundle/release/app-release.aab` (R8 activo).
