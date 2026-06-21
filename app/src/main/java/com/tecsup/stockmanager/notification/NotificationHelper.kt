package com.tecsup.stockmanager.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tecsup.stockmanager.MainActivity
import com.tecsup.stockmanager.R

object NotificationHelper {

    const val CANAL_STOCK_ID = "stock_alerts"
    private const val CANAL_STOCK_NOMBRE = "Alertas de stock"
    private const val EXTRA_NAVEGAR_A = "navegar_a"
    const val DESTINO_STATS = "stats"

    fun crearCanalNotificaciones(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_STOCK_ID,
                CANAL_STOCK_NOMBRE,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos cuando un producto llega a su stock mínimo"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(canal)
        }
    }

    fun notificarStockCritico(context: Context, nombreProducto: String, cantidadActual: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVEGAR_A, DESTINO_STATS)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, nombreProducto.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CANAL_STOCK_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Stock crítico: $nombreProducto")
            .setContentText("Quedan $cantidadActual unidades. Repón pronto tu inventario.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            NotificationManagerCompat.from(context).notify(nombreProducto.hashCode(), notificacion)
        }
    }

    fun extraerDestino(intent: Intent?): String? = intent?.getStringExtra(EXTRA_NAVEGAR_A)
}
