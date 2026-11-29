package com.example.oursour.api

import com.example.oursour.model.AuthResponse
import com.example.oursour.model.DatosUsuario
import com.example.oursour.model.LoginRequest
import com.example.oursour.model.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// ms-usuarios (puerto 8081)
interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun registrar(@Body req: RegisterRequest): AuthResponse

    @GET("api/usuarios/me")
    suspend fun yo(): DatosUsuario

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<DatosUsuario>
}
