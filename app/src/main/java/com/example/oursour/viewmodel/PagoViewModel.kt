package com.example.oursour.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.oursour.model.CarroLocal
import com.example.oursour.model.PedidoLocal
import com.example.oursour.model.PedidosLocal
import kotlinx.coroutines.launch

class PagoViewModel: ViewModel() {

    // pedido que se está reintentando (desde "Mis pedidos"); null si es una compra nueva
    private val reintento: PedidoLocal?
        get() = PedidosLocal.pedidoAPagar?.let { n -> PedidosLocal.pedidos.firstOrNull { it.numero == n } }

    // el número de una compra nueva lo asigna el servidor al crear el pedido
    val pedido: String
        get() = reintento?.let { "Pedido N ${it.numero}°" } ?: "Tu pedido"
    val monto: Double
        get() = reintento?.total ?: CarroLocal.total
    val opciones = listOf("Tarjeta de débito", "Tarjeta de crédito", "Tarjeta de prueba (rechazada)")
    val cuotasDisponibles = listOf(1, 3, 6, 12)

    var metodo by mutableStateOf("")
    var cuotas by mutableStateOf(1)
    var textoVisible by mutableStateOf(false)
    var numeroTarjeta by mutableStateOf("")
    var errorTarjeta by mutableStateOf(false)

    val esCredito: Boolean
        get() = metodo == "Tarjeta de crédito"

    val esPruebaRechazada: Boolean
        get() = metodo == "Tarjeta de prueba (rechazada)"

    fun cambiarMetodo(nuevoMetodo: String) {
        metodo = nuevoMetodo
        textoVisible = false
    }

    fun cambiarCuotas(nuevasCuotas: Int) {
        cuotas = nuevasCuotas
    }

    fun cambiarNumeroTarjeta(nuevo: String) {
        numeroTarjeta = nuevo
        errorTarjeta = false
        textoVisible = false
    }

    // solo dígitos: se aceptan espacios o guiones al escribir y se quitan antes de enviar
    private fun numeroLimpio(): String = numeroTarjeta.filter { it.isDigit() }

    fun pagar(): Boolean {
        var validador = true
        if (metodo == "") {
            validador = false
        }
        val tarjetaValida = numeroLimpio().length in 13..19
        errorTarjeta = !tarjetaValida
        if (!tarjetaValida) {
            validador = false
        }
        return validador
    }

    var procesando by mutableStateOf(false)

    // Envía el pago al backend. onFin se llama cuando termina (aprobado, rechazado o con error)
    // y la pantalla de resultado lee PedidosLocal.ultimoResultado.
    fun confirmarPago(onFin: () -> Unit) {
        if (procesando) return
        procesando = true
        val metodoBackend = if (esCredito) "CREDITO" else "DEBITO"
        val tarjeta = numeroLimpio()
        viewModelScope.launch {
            try {
                val pendiente = PedidosLocal.pedidoAPagar
                if (pendiente != null) {
                    PedidosLocal.reintentarPago(pendiente, metodoBackend, tarjeta)
                } else {
                    PedidosLocal.pagar(metodo, tarjeta, metodoBackend)
                }
            } finally {
                procesando = false
                onFin()
            }
        }
    }
}
