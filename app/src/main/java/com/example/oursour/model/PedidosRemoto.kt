package com.example.oursour.model

import com.example.oursour.api.RetrofitClient
import com.example.oursour.api.llamarApi

// ==================== Respuestas de ms_pedido ====================

data class LineaCarritoRemota(val idProducto: Long, val cantidad: Int)

data class CarritoRemoto(
    val idCarrito: Long?,
    val idUsuario: Long,
    val fechaCreacion: String?,
    val productos: List<LineaCarritoRemota>
)

data class DireccionRemota(
    val idDireccion: Long,
    val idUsuario: Long,
    val calle: String,
    val numero: String,
    val comuna: String,
    val ciudad: String,
    val referencia: String?
)

data class LineaPedidoRemota(val idProducto: Long, val cantidad: Int, val precioUnitario: Double)

data class PedidoRemoto(
    val idPedido: Long,
    val idUsuario: Long,
    val idDireccion: Long,
    val subtotal: Double,
    val costoDespacho: Double,
    val montoTotal: Double,
    val estado: String,         // PENDIENTE_PAGO, SOLICITADO, EN_PREPARACION, ...
    val fechaCreacion: String,
    val productos: List<LineaPedidoRemota>
)

// ==================== Cuerpos de petición ====================

data class ProductoCarritoReq(val idProducto: Long, val cantidad: Int)

data class CantidadReq(val cantidad: Int)

data class DireccionReq(
    val calle: String,
    val numero: String,
    val comuna: String,
    val ciudad: String,
    val referencia: String?
)

// Si productos es null, el pedido se arma con el carrito del usuario
data class PedidoReq(val idDireccion: Long, val productos: List<ProductoCarritoReq>? = null)

data class EstadoReq(val estado: String)

// ==================== Repositorio ====================

// Carrito, direcciones y pedidos contra ms_pedido
object PedidoRepositoryRemoto {

    private val api get() = RetrofitClient.pedidosApi

    // ---- carrito ----
    suspend fun carrito(): Result<CarritoRemoto> = llamarApi { api.carrito() }

    suspend fun agregarProducto(idProducto: Long, cantidad: Int): Result<CarritoRemoto> =
        llamarApi { api.agregarProducto(ProductoCarritoReq(idProducto, cantidad)) }

    suspend fun cambiarCantidad(idProducto: Long, cantidad: Int): Result<CarritoRemoto> =
        llamarApi { api.cambiarCantidad(idProducto, CantidadReq(cantidad)) }

    suspend fun eliminarProducto(idProducto: Long): Result<CarritoRemoto> =
        llamarApi { api.eliminarProducto(idProducto) }

    suspend fun vaciarCarrito(): Result<CarritoRemoto> = llamarApi { api.vaciarCarrito() }

    // ---- direcciones ----
    suspend fun direcciones(): Result<List<DireccionRemota>> = llamarApi { api.direcciones() }

    suspend fun crearDireccion(req: DireccionReq): Result<DireccionRemota> =
        llamarApi { api.crearDireccion(req) }

    suspend fun eliminarDireccion(idDireccion: Long): Result<Unit> =
        llamarApi { api.eliminarDireccion(idDireccion) }

    // ---- pedidos ----
    suspend fun listarPedidos(): Result<List<PedidoRemoto>> = llamarApi { api.listarPedidos() }

    suspend fun pedido(idPedido: Long): Result<PedidoRemoto> = llamarApi { api.pedido(idPedido) }

    suspend fun crearPedido(req: PedidoReq): Result<PedidoRemoto> = llamarApi { api.crearPedido(req) }

    suspend fun cambiarEstado(idPedido: Long, estado: String): Result<PedidoRemoto> =
        llamarApi { api.cambiarEstado(idPedido, EstadoReq(estado)) }
}
