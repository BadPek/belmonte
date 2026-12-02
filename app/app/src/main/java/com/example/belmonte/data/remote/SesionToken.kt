package com.example.belmonte.data.remote

import android.content.Context
import android.content.SharedPreferences

// Guarda el token JWT que entrega el login (CU-01).
// Se guarda en SharedPreferences para que siga vigente si Android cierra y reabre la app.
// RetrofitClient lo agrega a cada petición como "Authorization: Bearer <token>".
object SesionToken {

    private var prefs: SharedPreferences? = null

    // Se llama una vez al abrir la app (MainActivity)
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences("belmonte_sesion", Context.MODE_PRIVATE)
    }

    var token: String?
        get() = prefs?.getString("token", null)
        set(valor) {
            prefs?.edit()?.putString("token", valor)?.apply()
        }

    fun borrar() {
        prefs?.edit()?.remove("token")?.apply()
    }
}
