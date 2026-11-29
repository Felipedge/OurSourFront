package com.example.oursour.model

import com.example.oursour.api.RetrofitClient
import com.example.oursour.api.llamarApi

// Autenticación contra ms-usuarios: el backend valida la clave con BCrypt y devuelve un JWT
object AuthRepositoryRemoto : AuthRepository {

    private val api get() = RetrofitClient.authApi

    private var sesion: AuthResponse? = null

    override suspend fun login(req: LoginRequest): Result<AuthResponse> =
        llamarApi { api.login(req.copy(email = req.email.trim().lowercase())) }
            .onSuccess { iniciarSesion(it) }

    override suspend fun registrar(req: RegisterRequest): Result<AuthResponse> =
        llamarApi { api.registrar(req.copy(nombre = req.nombre.trim(), email = req.email.trim().lowercase())) }
            .onSuccess { iniciarSesion(it) }

    override suspend fun listarUsuarios(): Result<List<DatosUsuario>> =
        llamarApi { api.listarUsuarios() }

    override fun usuarioActual(): DatosUsuario? = sesion?.usuario

    override fun token(): String? = sesion?.token

    override fun cerrarSesion() {
        sesion = null
        CarroLocal.vaciar()
    }

    private fun iniciarSesion(respuesta: AuthResponse) {
        CarroLocal.vaciar()
        sesion = respuesta
        // el carro del servidor pertenece a este usuario: se trae al iniciar sesión
        CarroLocal.refrescar()
    }
}
