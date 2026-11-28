package com.example.oursour.api

import com.example.oursour.model.CantidadReq
import com.example.oursour.model.CarritoRemoto
import com.example.oursour.model.DireccionRemota
import com.example.oursour.model.DireccionReq
import com.example.oursour.model.EstadoReq
import com.example.oursour.model.PedidoRemoto
import com.example.oursour.model.PedidoReq
import com.example.oursour.model.ProductoCarritoReq
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// ms_pedido (puerto 8085): carrito, direcciones y pedidos
interface PedidosApi {

    // ---- carrito del usuario logueado ----
    @GET("api/carrito")
    suspend fun carrito(): CarritoRemoto

    @POST("api/carrito/productos")
    suspend fun agregarProducto(@Body req: ProductoCarritoReq): CarritoRemoto

    @PATCH("api/carrito/productos/{idProducto}")
    suspend fun cambiarCantidad(@Path("idProducto") idProducto: Long, @Body req: CantidadReq): CarritoRemoto

    @DELETE("api/carrito/productos/{idProducto}")
    suspend fun eliminarProducto(@Path("idProducto") idProducto: Long): CarritoRemoto

    @DELETE("api/carrito")
    suspend fun vaciarCarrito(): CarritoRemoto

    // ---- direcciones de despacho ----
    @GET("api/direcciones")
    suspend fun direcciones(): List<DireccionRemota>

    @GET("api/direcciones/{id}")
    suspend fun direccion(@Path("id") idDireccion: Long): DireccionRemota

    @POST("api/direcciones")
    suspend fun crearDireccion(@Body req: DireccionReq): DireccionRemota

    @PUT("api/direcciones/{id}")
    suspend fun actualizarDireccion(@Path("id") idDireccion: Long, @Body req: DireccionReq): DireccionRemota

    @DELETE("api/direcciones/{id}")
    suspend fun eliminarDireccion(@Path("id") idDireccion: Long)

    // ---- pedidos ----
    // Si no se envían productos, el pedido se arma con el carrito del usuario
    @GET("api/pedidos")
    suspend fun listarPedidos(): List<PedidoRemoto>

    @GET("api/pedidos/{id}")
    suspend fun pedido(@Path("id") idPedido: Long): PedidoRemoto

    @POST("api/pedidos")
    suspend fun crearPedido(@Body req: PedidoReq): PedidoRemoto

    // Solo ADMIN
    @PATCH("api/pedidos/{id}/estado")
    suspend fun cambiarEstado(@Path("id") idPedido: Long, @Body req: EstadoReq): PedidoRemoto
}
