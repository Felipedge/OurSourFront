package com.example.oursour.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.room.Entity
import androidx.room.PrimaryKey

data class PedidoLocal(
    val numero: Int,
    val idUsuario: Long,
    val estado: String,
    val items: List<ItemCarro>,
    val subtotal: Double,
    val costoDespacho: Double,
    val total: Double,
    val direccion: String
)

// Tablas de Room que se conservan en BaseDatos (ya no se usan para pedidos: la fuente es ms_pedido)
@Entity(tableName = "pedido")
data class PedidoEntity(
    @PrimaryKey val numero: Int,
    val idUsuario: Long,
    val estado: String,
    val subtotal: Double,
    val costoDespacho: Double,
    val total: Double,
    val direccion: String
)

@Entity(tableName = "pedido_item")
data class PedidoItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val numeroPedido: Int,
    val idProducto: Long,
    val nombre: String,
    val precioUnitario: Double,
    val cantidad: Int
)

// ==================== Pedidos del usuario logueado ====================
// Los pedidos vienen de ms_pedido y el pago de ms_pago. Las pantallas leen "pedidos" como antes.

object PedidosLocal {
    private var todos by mutableStateOf(listOf<PedidoLocal>())

    val pedidos: List<PedidoLocal>
        get() = todos.filter { it.idUsuario == idUsuarioActual() }

    private fun idUsuarioActual(): Long = AuthRepositoryRemoto.usuarioActual()?.idUsuario ?: 0L

    // datos del formulario de despacho (DespachoViewModel los guarda, PagoViewModel los envía)
    var direccionActual = ""
    var direccionReqActual: DireccionReq? = null

    // "APROBADO", "RECHAZADO" o "ERROR" (no se pudo conectar o el backend falló)
    var ultimoResultado = ""
    var ultimoNumero = 0

    var numeroElegido = 0

    // pedido que se va a reintentar pagar (desde "Mis pedidos"); null si es una compra nueva
    var pedidoAPagar: Int? = null

    // trae los pedidos del servidor
    suspend fun sincronizar() {
        val remotos = PedidoRepositoryRemoto.listarPedidos().getOrNull() ?: return
        val direcciones = PedidoRepositoryRemoto.direcciones().getOrNull()
            ?.associateBy { it.idDireccion } ?: emptyMap()
        val catalogo = ProductoRepositoryRemoto.listar().getOrNull()
            ?.associateBy { it.idProducto } ?: emptyMap()

        todos = remotos.map { p ->
            PedidoLocal(
                numero = p.idPedido.toInt(),
                idUsuario = p.idUsuario,
                estado = p.estado,
                items = p.productos.map { linea ->
                    // el precio es el que se cobró (guardado en el pedido), no el actual del catálogo
                    val base = catalogo[linea.idProducto]
                        ?: Producto(linea.idProducto, "Producto #${linea.idProducto}", null, linea.precioUnitario, 0, false)
                    ItemCarro(base.copy(precioUnitario = linea.precioUnitario), linea.cantidad)
                },
                subtotal = p.subtotal,
                costoDespacho = p.costoDespacho,
                total = p.montoTotal,
                direccion = direcciones[p.idDireccion]?.let { "${it.calle} ${it.numero}, ${it.comuna}, ${it.ciudad}" }
                    ?: "Dirección #${p.idDireccion}"
            )
        }
    }

    // Flujo completo de compra: dirección -> pedido (desde el carro) -> pago.
    // Devuelve true si el pago fue aprobado. ultimoResultado queda con el detalle.
    suspend fun pagar(metodo: String, numeroTarjeta: String, metodoBackend: String): Boolean {
        val direccion = direccionReqActual
        if (direccion == null) {
            ultimoResultado = "ERROR"
            return false
        }

        val pedido = PedidoRepositoryRemoto.crearDireccion(direccion)
            .mapCatching { PedidoRepositoryRemoto.crearPedido(PedidoReq(it.idDireccion)).getOrThrow() }
            .getOrElse {
                ultimoResultado = "ERROR"
                return false
            }

        ultimoNumero = pedido.idPedido.toInt()
        val pago = PagoRepositoryRemoto.pagar(pedido.idPedido, metodoBackend, numeroTarjeta).getOrElse {
            ultimoResultado = "ERROR"
            return false
        }

        // el backend ya vació el carro al crear el pedido: se refleja en la copia local
        CarroLocal.vaciar()
        sincronizar()

        return if (pago.estado == "APROBADO") {
            ultimoResultado = "APROBADO"
            true
        } else {
            ultimoResultado = "RECHAZADO"
            false
        }
    }

    // Reintenta el pago de un pedido que quedó pendiente o rechazado. No crea un pedido nuevo.
    suspend fun reintentarPago(numero: Int, metodoBackend: String, numeroTarjeta: String): Boolean {
        ultimoNumero = numero
        val pago = PagoRepositoryRemoto.pagar(numero.toLong(), metodoBackend, numeroTarjeta).getOrElse {
            ultimoResultado = "ERROR"
            return false
        }
        pedidoAPagar = null
        sincronizar()
        return if (pago.estado == "APROBADO") {
            ultimoResultado = "APROBADO"
            true
        } else {
            ultimoResultado = "RECHAZADO"
            false
        }
    }
}
