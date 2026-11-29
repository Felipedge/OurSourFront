package com.example.oursour.viewmodel

import androidx.lifecycle.ViewModel
import com.example.oursour.model.CarroLocal
import com.example.oursour.model.ItemCarro
import com.example.oursour.model.PedidosLocal

class ResumenCompraViewModel : ViewModel() {
    init {
        // una compra nueva nunca debe pagar un pedido que se estaba reintentando
        PedidosLocal.pedidoAPagar = null
    }

    // el número del pedido lo asigna el servidor al pagar
    val pedido = "Tu pedido"
    val items: List<ItemCarro>
        get() = CarroLocal.items
    val subtotal: Double
        get() = CarroLocal.subtotal
    val costoDespacho: Double
        get() = CarroLocal.costoDespacho
    val montoTotal: Double
        get() = CarroLocal.total
}