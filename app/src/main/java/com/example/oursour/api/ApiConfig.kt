package com.example.oursour.api

object ApiConfig {

    // Emulador de Android Studio: 10.0.2.2 es el "localhost" del computador.
    // Celular real: cambiar por la IP del computador en la misma red WiFi (ej. "192.168.1.50").
    const val HOST = "10.0.2.2"

    const val URL_USUARIOS = "http://$HOST:8081/"
    const val URL_CATALOGO = "http://$HOST:8082/"
    const val URL_METRICAS = "http://$HOST:8083/"
    const val URL_RECETAS = "http://$HOST:8084/"
    const val URL_PEDIDOS = "http://$HOST:8085/"
    const val URL_PAGOS = "http://$HOST:8086/"
}
