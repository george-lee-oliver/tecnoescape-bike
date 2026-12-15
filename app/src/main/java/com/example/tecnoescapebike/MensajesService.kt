package com.example.tecnoescapebike

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MensajesService : FirebaseMessagingService() {

    // Llega un mensaje de Firebase con la app abierta
    override fun onMessageReceived(mensaje: RemoteMessage) {
        val titulo = mensaje.notification?.title ?: "TecnoescapeBike"
        val texto = mensaje.notification?.body ?: ""
        NotificacionPago().mostrar(this, titulo, texto)
    }

    // Firebase le da un identificador nuevo a este móvil
    override fun onNewToken(token: String) {
        Log.d("FCM", "Token nuevo: $token")
    }
}