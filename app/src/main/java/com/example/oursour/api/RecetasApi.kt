package com.example.oursour.api

import com.example.oursour.model.DetalleRecetaReq
import com.example.oursour.model.IngredienteFrecuenteRemoto
import com.example.oursour.model.IngredienteRemoto
import com.example.oursour.model.IngredienteReq
import com.example.oursour.model.RecetaDetalleRemota
import com.example.oursour.model.RecetaRemota
import com.example.oursour.model.RecetaReq
import com.example.oursour.model.RecomendacionRemota
import com.example.oursour.model.RecomendacionReq
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// ms_recetas (puerto 8084)
interface RecetasApi {

    @GET("api/recetas")
    suspend fun listar(): List<RecetaRemota>

    @GET("api/recetas/{id}")
    suspend fun detalle(@Path("id") idReceta: Long): RecetaDetalleRemota

    @POST("api/recetas/recomendar")
    suspend fun recomendar(@Body req: RecomendacionReq): List<RecomendacionRemota>

    @POST("api/recetas")
    suspend fun crear(@Body req: RecetaReq): RecetaRemota

    @PUT("api/recetas/{id}")
    suspend fun actualizar(@Path("id") idReceta: Long, @Body req: RecetaReq): RecetaRemota

    @POST("api/recetas/{id}/detalles")
    suspend fun agregarDetalle(@Path("id") idReceta: Long, @Body req: DetalleRecetaReq): RecetaRemota

    @DELETE("api/recetas/{id}")
    suspend fun eliminar(@Path("id") idReceta: Long)

    @GET("api/ingredientes")
    suspend fun ingredientes(@Query("categoria") categoria: String? = null): List<IngredienteRemoto>

    @GET("api/ingredientes/frecuentes")
    suspend fun ingredientesFrecuentes(@Query("limite") limite: Int = 10): List<IngredienteFrecuenteRemoto>

    @GET("api/ingredientes/{id}")
    suspend fun ingrediente(@Path("id") idIngrediente: Long): IngredienteRemoto

    @POST("api/ingredientes")
    suspend fun crearIngrediente(@Body req: IngredienteReq): IngredienteRemoto

    @PUT("api/ingredientes/{id}")
    suspend fun actualizarIngrediente(@Path("id") idIngrediente: Long, @Body req: IngredienteReq): IngredienteRemoto

    @DELETE("api/ingredientes/{id}")
    suspend fun eliminarIngrediente(@Path("id") idIngrediente: Long)
}
