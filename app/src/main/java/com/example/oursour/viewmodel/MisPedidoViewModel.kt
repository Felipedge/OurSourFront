package com.example.oursour.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.oursour.model.PedidoLocal
import com.example.oursour.model.PedidosLocal
import kotlinx.coroutines.launch

class MisPedidoViewModel: ViewModel(){
    val titulo = "Mis pedidos"

    init {
        // trae los pedidos del servidor al abrir la pantalla
        viewModelScope.launch { PedidosLocal.sincronizar() }
    }

    val pedidos: List<PedidoLocal>
        get() = PedidosLocal.pedidos
    fun elegirPedido(numero: Int) {
        PedidosLocal.numeroElegido = numero
    }
}