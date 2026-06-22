package com.tecsup.stockmanager.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.tecsup.stockmanager.data.local.ProductDao
import com.tecsup.stockmanager.data.local.ProductEntity
import com.tecsup.stockmanager.data.remote.ExchangeRateService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class ProductRepository(
    private val dao: ProductDao,
    private val exchangeRateService: ExchangeRateService,
    private val firestore: FirebaseFirestore
) {

    private fun coleccionProductos(usuarioId: String) =
        firestore.collection("usuarios").document(usuarioId).collection("productos")

    // ─── CRUD LOCAL (Room) + SINCRONIZACIÓN (Firestore) ──────────────

    fun obtenerTodos(usuarioId: String = "local"): Flow<List<ProductEntity>> =
        dao.obtenerTodos(usuarioId)

    suspend fun obtenerPorId(id: Int): ProductEntity? =
        dao.obtenerPorId(id)

    suspend fun insertar(producto: ProductEntity) {
        val idGenerado = dao.insertar(producto)
        val guardado = producto.copy(id = idGenerado.toInt())
        intentarSubirAFirestore(guardado)
    }

    suspend fun actualizar(producto: ProductEntity) {
        dao.actualizar(producto)
        intentarSubirAFirestore(producto)
    }

    suspend fun eliminar(producto: ProductEntity) {
        dao.eliminar(producto)
        try {
            coleccionProductos(producto.usuarioId).document(producto.id.toString()).delete()
        } catch (_: Exception) {
            // Sin conexión: Firestore reintentará la eliminación cuando vuelva el internet
            // gracias a la persistencia offline habilitada por defecto.
        }
    }

    private fun intentarSubirAFirestore(producto: ProductEntity) {
        try {
            coleccionProductos(producto.usuarioId).document(producto.id.toString()).set(producto)
        } catch (_: Exception) {
            // Firestore mantiene una cola offline; el envío se reintenta automáticamente.
        }
    }

    // Descarga el inventario del usuario desde Firestore hacia la caché local (Room).
    // Se ejecuta al iniciar sesión, antes de mostrar la lista.
    suspend fun sincronizarDesdeFirestore(usuarioId: String): Result<Unit> {
        return try {
            val snapshot = coleccionProductos(usuarioId).get().await()
            snapshot.documents.forEach { doc ->
                val producto = doc.toObject(ProductEntity::class.java)
                    ?.copy(id = doc.id.toIntOrNull() ?: 0, usuarioId = usuarioId)
                if (producto != null) dao.insertar(producto)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Aplica varias salidas de stock en una sola operación (Salida rápida).
    // Devuelve los productos que quedaron en stock crítico tras la salida,
    // para que la pantalla dispare la notificación correspondiente.
    suspend fun registrarSalida(productosActualizados: List<ProductEntity>): List<ProductEntity> {
        productosActualizados.forEach { producto ->
            dao.actualizar(producto)
            intentarSubirAFirestore(producto)
        }
        return productosActualizados.filter { it.cantidad < it.stockMinimo }
    }

    // ─── ESTADÍSTICAS ────────────────────────────────────────────────

    fun obtenerStockCritico(usuarioId: String = "local"): Flow<List<ProductEntity>> =
        dao.obtenerStockCritico(usuarioId)

    fun obtenerValorTotal(usuarioId: String = "local"): Flow<Double?> =
        dao.obtenerValorTotal(usuarioId)

    // ─── REMOTO (Retrofit + ExchangeRate API) ────────────────────────

    suspend fun obtenerTipoCambioUSD(): Result<Double> {
        return try {
            val response = exchangeRateService.obtenerTipoCambio()
            // La API retorna cuántos USD equivale 1 PEN
            val usd = response.rates["USD"]
                ?: return Result.failure(Exception("Tipo de cambio USD no disponible"))
            Result.success(usd)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
