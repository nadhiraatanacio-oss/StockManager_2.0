package com.tecsup.stockmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String = "",
    val categoria: String = "",  // Abarrotes, Bebidas, Limpieza, Otros
    val precio: Double = 0.0,    // En soles (S/)
    val cantidad: Int = 0,
    val stockMinimo: Int = 0,
    val usuarioId: String = "local"  // UID del usuario autenticado en Firebase
)