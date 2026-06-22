package com.tecsup.stockmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.stockmanager.data.local.ProductEntity
import com.tecsup.stockmanager.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SalidaRapidaUiState(
    val productos: List<ProductEntity> = emptyList(),
    val busqueda: String = "",
    val categoriaSeleccionada: String? = null,
    val cantidadesSalida: Map<Int, String> = emptyMap(),
    val isLoading: Boolean = true,
    val isGuardando: Boolean = false,
    val error: String? = null,
    val salidaConfirmada: Boolean = false,
    val productosCriticos: List<ProductEntity> = emptyList()
)

class SalidaRapidaViewModel(
    private val repository: ProductRepository,
    private val usuarioId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalidaRapidaUiState())
    val uiState: StateFlow<SalidaRapidaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.obtenerTodos(usuarioId).collect { lista ->
                _uiState.value = _uiState.value.copy(productos = lista, isLoading = false)
            }
        }
    }

    fun onBusquedaChange(value: String) {
        _uiState.value = _uiState.value.copy(busqueda = value)
    }

    fun onCategoriaChange(categoria: String?) {
        _uiState.value = _uiState.value.copy(categoriaSeleccionada = categoria)
    }

    fun onCantidadSalidaChange(productoId: Int, value: String) {
        val nuevasCantidades = _uiState.value.cantidadesSalida.toMutableMap()
        if (value.isBlank()) nuevasCantidades.remove(productoId) else nuevasCantidades[productoId] = value
        _uiState.value = _uiState.value.copy(cantidadesSalida = nuevasCantidades, error = null)
    }

    fun productosFiltrados(): List<ProductEntity> {
        val state = _uiState.value
        return state.productos.filter { producto ->
            val coincideNombre = producto.nombre.contains(state.busqueda, ignoreCase = true)
            val coincideCategoria = state.categoriaSeleccionada == null || producto.categoria == state.categoriaSeleccionada
            coincideNombre && coincideCategoria
        }
    }

    // Resta las cantidades ingresadas del stock actual. Valida que ningún
    // producto quede con stock negativo antes de aplicar cualquier cambio.
    fun confirmarSalida() {
        val state = _uiState.value
        val salidas = state.cantidadesSalida.mapNotNull { (id, texto) ->
            texto.toIntOrNull()?.takeIf { it > 0 }?.let { id to it }
        }
        if (salidas.isEmpty()) {
            _uiState.value = state.copy(error = "Ingresa al menos una cantidad")
            return
        }

        val productosPorId = state.productos.associateBy { it.id }
        val actualizados = mutableListOf<ProductEntity>()
        for ((id, cantidadSalida) in salidas) {
            val producto = productosPorId[id] ?: continue
            val nuevoStock = producto.cantidad - cantidadSalida
            if (nuevoStock < 0) {
                _uiState.value = state.copy(error = "Stock insuficiente para ${producto.nombre}")
                return
            }
            actualizados.add(producto.copy(cantidad = nuevoStock))
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGuardando = true, error = null)
            val criticos = repository.registrarSalida(actualizados)
            _uiState.value = _uiState.value.copy(
                isGuardando = false,
                salidaConfirmada = true,
                productosCriticos = criticos,
                cantidadesSalida = emptyMap()
            )
        }
    }

    fun salidaProcesada() {
        _uiState.value = _uiState.value.copy(salidaConfirmada = false, productosCriticos = emptyList())
    }
}
