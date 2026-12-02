package com.example.belmonte.data.remote

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Un solo Retrofit para toda la app (patrón singleton con "object")
object RetrofitClient {

    // 10.0.2.2 = "localhost del PC" visto desde el EMULADOR de Android.
    // 8080 = API Gateway: él reparte cada ruta a su microservicio (8081..8084).
    private const val BASE_URL = "http://10.0.2.2:8080/"

    // Interceptor: a TODAS las peticiones les agrega el token JWT del login (CU-01).
    // El API Gateway (Spring Security) rechaza con 401 las que no lo traen.
    private val agregarToken = Interceptor { chain ->
        val token = SesionToken.token
        val peticion = if (token.isNullOrEmpty()) chain.request()
        else chain.request().newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        chain.proceed(peticion)
    }

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(agregarToken)
            .build()
    }

    // "by lazy": se crea la primera vez que se usa, no al abrir la app
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)                                       // OkHttp con el interceptor del token
            .addConverterFactory(GsonConverterFactory.create())   // JSON <-> data class
            .build()
    }

    // Retrofit genera el código de la interfaz (igual que Room con los DAO)
    fun <T> create(service: Class<T>): T = retrofit.create(service)

    // Una Api por microservicio
    val usuarioApi: UsuarioApi by lazy { create(UsuarioApi::class.java) }
    val vehiculoApi: VehiculoApi by lazy { create(VehiculoApi::class.java) }
    val viajeApi: ViajeApi by lazy { create(ViajeApi::class.java) }
    val cobroApi: CobroApi by lazy { create(CobroApi::class.java) }
}
