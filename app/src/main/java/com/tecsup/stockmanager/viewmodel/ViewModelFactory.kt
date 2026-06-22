package com.tecsup.stockmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tecsup.stockmanager.data.auth.AuthRepository
import com.tecsup.stockmanager.data.repository.ProductRepository

class ViewModelFactory(
    private val repository: ProductRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val usuarioId = authRepository.uidActual()
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(authRepository, repository) as T

            modelClass.isAssignableFrom(ProductListViewModel::class.java) ->
                ProductListViewModel(repository, usuarioId) as T

            modelClass.isAssignableFrom(ProductDetailViewModel::class.java) ->
                ProductDetailViewModel(repository) as T

            modelClass.isAssignableFrom(ProductFormViewModel::class.java) ->
                ProductFormViewModel(repository, usuarioId) as T

            modelClass.isAssignableFrom(StatsViewModel::class.java) ->
                StatsViewModel(repository, usuarioId) as T

            modelClass.isAssignableFrom(SalidaRapidaViewModel::class.java) ->
                SalidaRapidaViewModel(repository, usuarioId) as T

            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
