package com.example.oursour.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.oursour.dao.BaseDatos
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

data class ItemCarro(
    val producto: Producto,
    val cantidad: Int
)

// ==================== Tabla de Room (@Entity) ====================
// Copia local del carro: se muestra al abrir la app y sirve si no hay conexión

@Entity(tableName = "carro_item")
data class CarroItemEntity(
    @PrimaryKey val idProducto: Long,
    val nombre: String,
    val precioUnitario: Double,
    val stock: Int,
    val cantidad: Int
)

fun ItemCarro.aEntity() = CarroItemEntity(
    idProducto = producto.idProducto,
    nombre = producto.nombreComercial,
    precioUnitario = producto.precioUnitario,
    stock = producto.stockSimulado,
    cantidad = cantidad
)

fun CarroItemEntity.aItemCarro() = ItemCarro(
    producto = Producto(idProducto, nombre, null, precioUnitario, stock, true),
    cantidad = cantidad
)

// ==================== Carro compartido ====================
// La fuente de verdad es ms_pedido (carrito del usuario logueado).
// Las pantallas leen "items" al instante: el cambio se aplica en pantalla y luego se envía al backend.
// Las llamadas al backend se hacen en orden (una a la vez), así un agregar seguido de un cambio de cantidad llega bien.

object CarroLocal {
    var items by mutableStateOf(listOf<ItemCarro>())

    private val dao get() = BaseDatos.obtener().carroDao()
    private val api get() = PedidoRepositoryRemoto
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

    // se llama al abrir la app (MainActivity): muestra la copia guardada mientras llega el carro del servidor
    suspend fun cargar() {
        items = dao.listar().map { it.aItemCarro() }
    }

    // trae el carro del servidor (al iniciar sesión y al abrir el carro)
    fun refrescar() {
        alcance.launch { sincronizar() }
    }

    private suspend fun sincronizar() {
        val carrito = api.carrito().getOrNull() ?: return
        val catalogo = ProductoRepositoryRemoto.listar().getOrNull() ?: return
        items = carrito.productos.mapNotNull { linea ->
            catalogo.firstOrNull { it.idProducto == linea.idProducto }
                ?.let { ItemCarro(it, linea.cantidad) }
        }
        guardar()
    }

    fun agregar(producto: Producto) {
        val existente = items.firstOrNull { it.producto.idProducto == producto.idProducto }
        items = if (existente == null) {
            items + ItemCarro(producto, 1)
        } else {
            items.map {
                if (it.producto.idProducto == producto.idProducto) it.copy(cantidad = it.cantidad + 1) else it
            }
        }
        guardar()
        alcance.launch {
            api.agregarProducto(producto.idProducto, 1).onFailure { sincronizar() }
        }
    }

    fun cambiarCantidad(idProducto: Long, nuevaCantidad: Int) {
        if (nuevaCantidad <= 0) {
            eliminar(idProducto)
            return
        }
        items = items.map {
            if (it.producto.idProducto == idProducto) it.copy(cantidad = nuevaCantidad) else it
        }
        guardar()
        alcance.launch {
            api.cambiarCantidad(idProducto, nuevaCantidad).onFailure { sincronizar() }
        }
    }

    fun eliminar(idProducto: Long) {
        items = items.filter { it.producto.idProducto != idProducto }
        guardar()
        alcance.launch {
            api.eliminarProducto(idProducto).onFailure { sincronizar() }
        }
    }

    // Solo limpia la copia local (al cerrar sesión o iniciar otra).
    // ms_pedido vacía el carro del servidor solo al crear el pedido.
    fun vaciar() {
        items = listOf()
        guardar()
    }

    val cantidadTotal: Int
        get() = items.sumOf { it.cantidad }

    val subtotal: Double
        get() = items.sumOf { it.producto.precioUnitario * it.cantidad }

    //aqui tenemos el  Despacho: gratis desde $50.000, si no $3.990 (estrategia propia, el caso lo permite)
    val costoDespacho: Double
        get() = if (items.isEmpty() || subtotal >= 50000.0) 0.0 else 3990.0

    val total: Double
        get() = subtotal + costoDespacho

    // copia la lista actual a la tabla carro_item (en segundo plano)
    private fun guardar() {
        val copia = items.map { it.aEntity() }
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { dao.reemplazarTodo(copia) }
    }
}
