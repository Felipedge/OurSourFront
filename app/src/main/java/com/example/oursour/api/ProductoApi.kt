package com.example.oursour.api

import com.example.oursour.model.Producto
import com.example.oursour.model.ProductoRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// ms_catalogo (puerto 8082)
interface ProductoApi {

    @GET("api/productos")
    suspend fun listar(): List<Producto>

    @GET("api/productos/admin")
    suspend fun listarTodos(): List<Producto>

    @GET("api/productos/{id}")
    suspend fun obtener(@Path("id") idProducto: Long): Producto

    @POST("api/productos")
    suspend fun crear(@Body req: ProductoRequest): Producto

    @PUT("api/productos/{id}")
    suspend fun actualizar(@Path("id") idProducto: Long, @Body req: ProductoRequest): Producto

    @DELETE("api/productos/{id}")
    suspend fun eliminar(@Path("id") idProducto: Long)

    @PATCH("api/productos/{id}/activar")
    suspend fun activar(@Path("id") idProducto: Long): Producto
}
