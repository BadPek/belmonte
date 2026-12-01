package com.example.belmonte.notificaciones

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

// Notificaciones locales (las genera la misma app, sin Firebase).
// El permiso POST_NOTIFICATIONS se pide al abrir la app (MainActivity).
object Notificaciones {

    private const val CANAL = "viajes"

    @SuppressLint("MissingPermission")
    fun mostrar(context: Context, id: Int, titulo: String, texto: String) {
        // Si el usuario no dio permiso, no se muestra nada (y la app sigue funcionando igual)
        val permitido = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!permitido) return

        val manager = context.getSystemService(NotificationManager::class.java)
        // Desde Android 8 cada notificación va en un canal (se ve en Ajustes > Notificaciones de la app)
        manager.createNotificationChannel(
            NotificationChannel(CANAL, "Viajes", NotificationManager.IMPORTANCE_DEFAULT)
        )

        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setAutoCancel(true)
            .build()

        manager.notify(id, notificacion)
    }
}
