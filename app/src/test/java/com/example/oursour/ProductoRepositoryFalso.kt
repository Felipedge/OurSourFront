package com.example.oursour

import com.example.oursour.model.Producto
import com.example.oursour.model.ProductoRepository
import com.example.oursour.model.ProductoRequest

// Repositorio de prueba: guarda los productos en una lista, sin red ni base de datos
class ProductoRepositoryFalso(
    productos: List<Producto> = emptyList(),
    private val sinConexion: Boolean = false
) : ProductoRepository {

    val lista = productos.toMutableList()
    var ultimoCreado: ProductoRequest? = null

    private fun <T> responder(valor: () -> T): Result<T> =
        if (sinConexion) Result.failure(Exception("No se pudo conectar con el servidor"))
        else Result.success(valor())

    override suspend fun listar() = responder { lista.filter { it.activo } }
    override suspend fun listarTodos() = responder { lista.toList() }
    override suspend fun obtener(idProducto: Long) = responder { lista.first { it.idProducto == idProducto } }

    override suspend fun crear(req: ProductoRequest) = responder {
        ultimoCreado = req
        Producto(lista.size + 1L, req.nombreComercial, req.descripcion, req.precioUnitario, req.stockSimulado, true)
            .also { lista.add(it) }
    }

    override suspend fun actualizar(idProducto: Long, req: ProductoRequest) = responder {
        val i = lista.indexOfFirst { it.idProducto == idProducto }
        lista[i].copy(nombreComercial = req.nombreComercial, precioUnitario = req.precioUnitario)
            .also { lista[i] = it }
    }

    override suspend fun eliminar(idProducto: Long) = responder {
        val i = lista.indexOfFirst { it.idProducto == idProducto }
        lista[i] = lista[i].copy(activo = false)
    }

    override suspend fun activar(idProducto: Long) = responder {
        val i = lista.indexOfFirst { it.idProducto == idProducto }
        lista[i] = lista[i].copy(activo = true)
    }
}
