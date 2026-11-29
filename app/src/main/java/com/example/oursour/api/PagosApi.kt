package com.example.oursour.api

import com.example.oursour.model.PagoRemoto
import com.example.oursour.model.PagoReq
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// ms_pago (puerto 8086)
interface PagosApi {

    @GET("api/pagos")
    suspend fun listar(): List<PagoRemoto>

    @GET("api/pagos/{id}")
    suspend fun obtener(@Path("id") idPago: Long): PagoRemoto

    // Procesa el pago de un pedido; ms_pago avisa a ms_pedido del resultado
    @POST("api/pagos")
    suspend fun pagar(@Body req: PagoReq): PagoRemoto

    @DELETE("api/pagos/{id}")
    suspend fun eliminar(@Path("id") idPago: Long)
}
