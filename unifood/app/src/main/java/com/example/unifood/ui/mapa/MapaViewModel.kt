package com.example.unifood.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.EstablecimientoRepository
import com.example.unifood.domain.Establecimiento
import com.example.unifood.domain.Horario
import com.example.unifood.domain.NuevoEstablecimiento
import com.example.unifood.domain.Resultado
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MapaUiState(
    val cargando: Boolean = true,
    val establecimientos: List<Establecimiento> = emptyList(),
    val seleccionado: Establecimiento? = null,
    val ultimoRegistradoId: Long? = null
) {
    val abiertos: Int get() = establecimientos.count { it.abierta }
}

/** Formulario de registro tal como lo captura la UI (texto sin validar). */
data class FormularioEstablecimiento(
    val nombre: String = "",
    val direccion: String = "",
    val descripcion: String = "",
    val categorias: Set<String> = emptySet(),
    val precioMin: String = "",
    val precioMax: String = "",
    val apertura: String = "08:00",
    val cierre: String = "20:00",
    val producto: String = "",
    val precioProducto: String = ""
)

object ValidadorEstablecimiento {
    /** Devuelve el objeto listo para guardar o el primer error encontrado. */
    fun validar(f: FormularioEstablecimiento, lat: Double, lon: Double): Resultado<NuevoEstablecimiento> {
        val min = f.precioMin.toIntOrNull()
        val max = f.precioMax.toIntOrNull()
        val apertura = Horario.parsear(f.apertura)
        val cierre = Horario.parsear(f.cierre)
        val precioProducto = f.precioProducto.toIntOrNull()
        val error = when {
            f.nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
            f.direccion.isBlank() -> "Indica la dirección o referencia"
            f.categorias.isEmpty() -> "Elige al menos una categoría"
            min == null || max == null || min < 0 -> "Indica precios válidos"
            min > max -> "El precio mínimo no puede ser mayor al máximo"
            apertura == null || cierre == null -> "Horario con formato HH:mm"
            apertura == cierre -> "La apertura y el cierre no pueden ser iguales"
            f.producto.isNotBlank() && (precioProducto == null || precioProducto <= 0) -> "Indica el precio del producto"
            lat !in -90.0..90.0 || lon !in -180.0..180.0 -> "Ubicación no válida"
            else -> null
        }
        if (error != null) return Resultado.Error(error)
        return Resultado.Exito(
            NuevoEstablecimiento(
                nombre = f.nombre,
                descripcion = f.descripcion.ifBlank { "Establecimiento registrado por la comunidad" },
                direccion = f.direccion,
                latitud = lat,
                longitud = lon,
                categorias = f.categorias.toList(),
                precioMin = min!!,
                precioMax = max!!,
                horaApertura = apertura!!,
                horaCierre = cierre!!,
                productoDestacado = f.producto.ifBlank { null },
                precioProducto = if (f.producto.isBlank()) null else precioProducto
            )
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MapaViewModel(
    private val establecimientoRepository: EstablecimientoRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val seleccionadoId = MutableStateFlow<Long?>(null)
    private val ultimoRegistrado = MutableStateFlow<Long?>(null)
    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes: Flow<String> = _mensajes.receiveAsFlow()

    private val usuario = authRepository.usuarioActual.filterNotNull()

    /** La lista proviene de un Flow de Room: cualquier alta se refleja en el mapa al instante. */
    val uiState: StateFlow<MapaUiState> = combine(
        usuario.flatMapLatest { establecimientoRepository.observarEstablecimientos(it.id) },
        seleccionadoId,
        ultimoRegistrado
    ) { lista, sel, ultimo ->
        MapaUiState(false, lista, lista.firstOrNull { it.id == sel }, ultimo)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapaUiState())

    fun seleccionar(id: Long?) {
        seleccionadoId.value = id
    }

    /** Devuelve true si se registró, para que la UI cierre el formulario. */
    fun registrar(formulario: FormularioEstablecimiento, lat: Double, lon: Double, alTerminar: (Boolean) -> Unit) {
        when (val validado = ValidadorEstablecimiento.validar(formulario, lat, lon)) {
            is Resultado.Error -> {
                viewModelScope.launch { _mensajes.send(validado.mensaje) }
                alTerminar(false)
            }
            is Resultado.Exito -> viewModelScope.launch {
                val u = usuario.first()
                when (val r = establecimientoRepository.registrar(validado.dato, u)) {
                    is Resultado.Exito -> {
                        ultimoRegistrado.value = r.dato
                        seleccionadoId.value = r.dato
                        _mensajes.send("«${validado.dato.nombre.trim()}» ya aparece en el mapa")
                        alTerminar(true)
                    }
                    is Resultado.Error -> {
                        _mensajes.send(r.mensaje)
                        alTerminar(false)
                    }
                }
            }
        }
    }
}
