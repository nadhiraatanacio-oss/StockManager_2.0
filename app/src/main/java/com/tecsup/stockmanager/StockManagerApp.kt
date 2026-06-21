package com.tecsup.stockmanager

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import com.tecsup.stockmanager.data.auth.AuthRepository
import com.tecsup.stockmanager.data.local.StockManagerDatabase
import com.tecsup.stockmanager.data.remote.RetrofitInstance
import com.tecsup.stockmanager.data.repository.ProductRepository
import com.tecsup.stockmanager.notification.NotificationHelper

class StockManagerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.crearCanalNotificaciones(this)
    }

    // Base de datos Room — instancia única en toda la app (caché local)
    val database: StockManagerDatabase by lazy {
        StockManagerDatabase.getInstance(this)
    }

    // Retrofit — instancia única
    val exchangeRateService by lazy {
        RetrofitInstance.service
    }

    // Firestore — fuente de datos en la nube, separada por usuario (UID)
    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    // Firebase Authentication
    val authRepository: AuthRepository by lazy {
        AuthRepository()
    }

    // Repository — instancia única accesible desde ViewModels
    val repository: ProductRepository by lazy {
        ProductRepository(
            dao = database.productDao(),
            exchangeRateService = exchangeRateService,
            firestore = firestore
        )
    }
}