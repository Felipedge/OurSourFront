package com.example.oursour.model

import com.example.oursour.api.RetrofitClient
import com.example.oursour.api.llamarApi

// Métricas contra ms_metricas. Las búsquedas, consultas y ventas las registra el propio backend
// (ms_recetas y ms_pedido avisan a ms_metricas), por eso los registrar* no hacen nada aquí.
object MetricasRepositoryRemoto : MetricasRepository {

    private val api get() = RetrofitClient.metricasApi

    override suspend fun resumen(): Result<ResumenMetricas> =
        llamarApi { api.resumen() }

    override suspend fun ingredientesMasBuscados(limite: Int): Result<List<Conteo>> =
        llamarApi { api.ingredientesMasBuscados(limite) }

    override suspend fun recetasMasConsultadas(limite: Int): Result<List<Conteo>> =
        llamarApi { api.recetasMasConsultadas(limite) }

    override suspend fun productosMasVendidos(limite: Int): Result<List<Conteo>> =
        llamarApi { api.productosMasVendidos(limite) }

    override suspend fun combinacionesFrecuentes(limite: Int): Result<List<Combinacion>> =
        llamarApi { api.combinacionesFrecuentes(limite) }

    override suspend fun tendencias(dias: Int): Result<Tendencia> =
        llamarApi { api.tendencias(dias) }

    override suspend fun registrarBusqueda(ingredientes: List<Referencia>) {}

    override suspend fun registrarConsulta(receta: Referencia) {}

    override suspend fun registrarVenta(productos: List<ProductoVendido>, total: Double) {}
}
