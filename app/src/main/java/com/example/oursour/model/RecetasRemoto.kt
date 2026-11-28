package com.example.oursour.model

import com.example.oursour.api.RetrofitClient
import com.example.oursour.api.llamarApi

// ==================== Respuestas de ms_recetas (JSON tal como lo envía el backend) ====================

data class DetalleRecetaRemoto(val idIngrediente: Long, val dosificacion: String)

data class RecetaRemota(
    val idReceta: Long,
    val titulo: String,
    val tipo: String,
    val pasosPreparacion: String,
    val idProducto: Long?,
    val detalles: List<DetalleRecetaRemoto>
)

data class IngredienteDetalleRemoto(
    val idIngrediente: Long,
    val nombre: String,
    val categoria: String,
    val dosificacion: String
)

data class ProductoSugeridoRemoto(
    val idProducto: Long,
    val nombreComercial: String,
    val precioUnitario: Double
)

data class RecetaDetalleRemota(
    val idReceta: Long,
    val titulo: String,
    val tipo: String,
    val pasosPreparacion: String,
    val idProducto: Long?,
    val ingredientes: List<IngredienteDetalleRemoto>,
    val productosSugeridos: List<ProductoSugeridoRemoto>
)

data class IngredienteRemoto(
    val idIngrediente: Long,
    val nombre: String,
    val categoria: String,
    val idProducto: Long?
)

data class IngredienteFrecuenteRemoto(
    val idIngrediente: Long,
    val nombre: String,
    val categoria: String,
    val cantidadRecetas: Long
)

data class RecomendacionRemota(
    val idReceta: Long,
    val titulo: String,
    val tipo: String,
    val idProducto: Long?,
    val porcentajeCoincidencia: Double,
    val ingredientesQueTienes: List<IngredienteRemoto>,
    val ingredientesFaltantes: List<IngredienteRemoto>
)

// ==================== Cuerpos de petición ====================

data class DetalleRecetaReq(val idIngrediente: Long, val dosificacion: String)

data class RecetaReq(
    val titulo: String,
    val tipo: String,           // COCTEL | MOCKTAIL
    val pasosPreparacion: String,
    val idProducto: Long?,
    val detalles: List<DetalleRecetaReq>
)

data class RecomendacionReq(val ingredientes: List<Long>)

data class IngredienteReq(val nombre: String, val categoria: String, val idProducto: Long?)

// ==================== Repositorio ====================

// Recetas e ingredientes contra ms_recetas. Las llamadas se hacen con el JWT de la sesión.
object RecetaRepositoryRemoto {

    private val api get() = RetrofitClient.recetasApi

    suspend fun listar(): Result<List<RecetaRemota>> = llamarApi { api.listar() }

    suspend fun detalle(idReceta: Long): Result<RecetaDetalleRemota> = llamarApi { api.detalle(idReceta) }

    suspend fun recomendar(ingredientes: List<Long>): Result<List<RecomendacionRemota>> =
        llamarApi { api.recomendar(RecomendacionReq(ingredientes)) }

    suspend fun crear(req: RecetaReq): Result<RecetaRemota> = llamarApi { api.crear(req) }

    suspend fun actualizar(idReceta: Long, req: RecetaReq): Result<RecetaRemota> =
        llamarApi { api.actualizar(idReceta, req) }

    suspend fun eliminar(idReceta: Long): Result<Unit> = llamarApi { api.eliminar(idReceta) }

    suspend fun ingredientes(categoria: String? = null): Result<List<IngredienteRemoto>> =
        llamarApi { api.ingredientes(categoria) }

    suspend fun ingredientesFrecuentes(limite: Int = 10): Result<List<IngredienteFrecuenteRemoto>> =
        llamarApi { api.ingredientesFrecuentes(limite) }
}
