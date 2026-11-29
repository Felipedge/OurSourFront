package com.example.oursour.model

import com.example.oursour.api.RetrofitClient
import com.example.oursour.api.llamarApi

// ==================== Respuesta de ms_pago ====================

data class PagoRemoto(
    val idPago: Long,
    val idPedido: Long,
    val monto: Double,
    val metodo: String,     // DEBITO | CREDITO
    val estado: String,     // APROBADO | RECHAZADO
    val fechaPago: String
)

// ==================== Cuerpo de petición ====================

data class PagoReq(
    val idPedido: Long,
    val metodo: String,         // DEBITO | CREDITO
    val numeroTarjeta: String   // 13 a 19 dígitos
)

// ==================== Repositorio ====================

object PagoRepositoryRemoto {

    private val api get() = RetrofitClient.pagosApi

    suspend fun listar(): Result<List<PagoRemoto>> = llamarApi { api.listar() }

    suspend fun obtener(idPago: Long): Result<PagoRemoto> = llamarApi { api.obtener(idPago) }

    // Procesa el pago del pedido. Si el resultado es RECHAZADO, el backend lo devuelve igual con estado RECHAZADO.
    suspend fun pagar(idPedido: Long, metodo: String, numeroTarjeta: String): Result<PagoRemoto> =
        llamarApi { api.pagar(PagoReq(idPedido, metodo, numeroTarjeta)) }
}
