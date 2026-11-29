package com.example.oursour.api

import com.example.oursour.model.Combinacion
import com.example.oursour.model.Conteo
import com.example.oursour.model.ResumenMetricas
import com.example.oursour.model.Tendencia
import retrofit2.http.GET
import retrofit2.http.Query

// ms_metricas (puerto 8083). Solo ADMIN.
interface MetricasApi {

    @GET("api/metricas/resumen")
    suspend fun resumen(): ResumenMetricas

    @GET("api/metricas/ingredientes-mas-buscados")
    suspend fun ingredientesMasBuscados(@Query("limite") limite: Int): List<Conteo>

    @GET("api/metricas/recetas-mas-consultadas")
    suspend fun recetasMasConsultadas(@Query("limite") limite: Int): List<Conteo>

    @GET("api/metricas/productos-mas-vendidos")
    suspend fun productosMasVendidos(@Query("limite") limite: Int): List<Conteo>

    @GET("api/metricas/combinaciones-frecuentes")
    suspend fun combinacionesFrecuentes(@Query("limite") limite: Int): List<Combinacion>

    @GET("api/metricas/tendencias")
    suspend fun tendencias(@Query("dias") dias: Int): Tendencia
}
