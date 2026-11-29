package com.example.oursour.api

import com.example.oursour.model.AuthRepositoryRemoto
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // agrega "Authorization: Bearer <token>" a cada petición si hay sesión iniciada
    private val interceptorToken = Interceptor { chain ->
        val token = AuthRepositoryRemoto.token()
        val peticion = if (token != null) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(peticion)
    }

    private val cliente = OkHttpClient.Builder()
        .addInterceptor(interceptorToken)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun <T> crear(baseUrl: String, servicio: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(servicio)

    val authApi: AuthApi by lazy { crear(ApiConfig.URL_USUARIOS, AuthApi::class.java) }
    val productoApi: ProductoApi by lazy { crear(ApiConfig.URL_CATALOGO, ProductoApi::class.java) }
    val metricasApi: MetricasApi by lazy { crear(ApiConfig.URL_METRICAS, MetricasApi::class.java) }
    val recetasApi: RecetasApi by lazy { crear(ApiConfig.URL_RECETAS, RecetasApi::class.java) }
    val pedidosApi: PedidosApi by lazy { crear(ApiConfig.URL_PEDIDOS, PedidosApi::class.java) }
    val pagosApi: PagosApi by lazy { crear(ApiConfig.URL_PAGOS, PagosApi::class.java) }
}
