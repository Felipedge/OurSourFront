package com.example.oursour.viewmodel

import androidx.lifecycle.ViewModel
import com.example.oursour.model.PedidosLocal

class ResultadoPagoViewModel: ViewModel(){

    // ERROR = no hubo conexión o el backend falló; en ese caso el pedido puede o no haberse creado
    val esError: Boolean
        get() = PedidosLocal.ultimoResultado != "APROBADO"

    val estado: String
        get() = PedidosLocal.ultimoResultado

    val mensaje: String
        get() = when (PedidosLocal.ultimoResultado) {
            "APROBADO" -> "Tu pago fue aprobado, tu pedido esta confirmado"
            "RECHAZADO" -> "Tu pago fue rechazado, tu pedido queda pendiente de pago"
            else -> "No pudimos procesar tu pago, revisa tu conexion e intentalo de nuevo"
        }

    // en RECHAZADO el pedido sí existe (queda pendiente de pago), así que se muestra su número
    val pedido: String
        get() = if (estado == "ERROR") "" else "Pedido N ${PedidosLocal.ultimoNumero}°"
}
