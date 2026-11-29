package com.example.oursour.api

import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

// Ejecuta una llamada a la API y la convierte en Result, con un mensaje de error legible
suspend fun <T> llamarApi(bloque: suspend () -> T): Result<T> =
    try {
        Result.success(bloque())
    } catch (e: HttpException) {
        Result.failure(Exception(mensajeDeError(e)))
    } catch (e: IOException) {
        Result.failure(Exception("No se pudo conectar con el servidor. Revisa que el backend esté encendido."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(Exception("Respuesta inesperada del servidor"))
    }

// El backend responde los errores como {"status":404,"mensaje":"Producto no encontrado",...}
private fun mensajeDeError(e: HttpException): String {
    val cuerpo = e.response()?.errorBody()?.string()
    val mensaje = try {
        Gson().fromJson(cuerpo, JsonObject::class.java)?.get("mensaje")?.asString
    } catch (ex: Exception) {
        null
    }
    return mensaje ?: when (e.code()) {
        401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
        403 -> "No tienes permisos para esta acción"
        404 -> "No encontrado"
        else -> "Error del servidor (${e.code()})"
    }
}
