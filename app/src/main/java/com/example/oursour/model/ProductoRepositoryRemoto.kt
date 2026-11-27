package com.example.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.oursour.api.RetrofitClient
import com.example.oursour.api.llamarApi
import com.example.oursour.dao.BaseDatos

// ==================== Copia local del catálogo (Room) ====================

@Entity(tableName = "producto_cache")
data class ProductoEntity(
    @PrimaryKey val idProducto: Long,
    val nombreComercial: String,
    val descripcion: String?,
    val precioUnitario: Double,
    val stockSimulado: Int,
    val activo: Boolean
) {
    fun aProducto() = Producto(idProducto, nombreComercial, descripcion, precioUnitario, stockSimulado, activo)
}

fun Producto.aEntity() = ProductoEntity(idProducto, nombreComercial, descripcion, precioUnitario, stockSimulado, activo)

// ==================== Repositorio ====================

// Catálogo contra ms_catalogo (Retrofit). Crear, editar, desactivar y activar exigen rol ADMIN.
// Cada vez que el catálogo llega bien se guarda en Room; si no hay conexión se muestra esa copia.
object ProductoRepositoryRemoto : ProductoRepository {

    private val api get() = RetrofitClient.productoApi
    private val dao get() = BaseDatos.obtener().productoDao()

    override suspend fun listar(): Result<List<Producto>> {
        val remoto = llamarApi { api.listar() }
        remoto.onSuccess { lista -> dao.reemplazarTodo(lista.map { it.aEntity() }) }
        if (remoto.isSuccess) return remoto

        val copia = dao.listarActivos()
        return if (copia.isNotEmpty()) Result.success(copia.map { it.aProducto() }) else remoto
    }

    override suspend fun listarTodos(): Result<List<Producto>> =
        llamarApi { api.listarTodos() }

    override suspend fun obtener(idProducto: Long): Result<Producto> {
        val remoto = llamarApi { api.obtener(idProducto) }
        if (remoto.isSuccess) return remoto

        val copia = dao.obtener(idProducto)
        return if (copia != null && copia.activo) Result.success(copia.aProducto()) else remoto
    }

    override suspend fun crear(req: ProductoRequest): Result<Producto> =
        llamarApi { api.crear(req) }

    override suspend fun actualizar(idProducto: Long, req: ProductoRequest): Result<Producto> =
        llamarApi { api.actualizar(idProducto, req) }

    override suspend fun eliminar(idProducto: Long): Result<Unit> =
        llamarApi { api.eliminar(idProducto) }

    override suspend fun activar(idProducto: Long): Result<Unit> =
        llamarApi { api.activar(idProducto) }.map { }
}
