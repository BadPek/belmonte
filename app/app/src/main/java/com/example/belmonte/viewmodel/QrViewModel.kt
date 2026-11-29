package com.example.belmonte.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class QrViewModel : ViewModel() {

    private val _contenidoQR = MutableStateFlow("") // PRIVADA -> VIEWMODEL
    val contenidoQR = _contenidoQR.asStateFlow()     // PUBLICA -> PANTALLA

    fun guardarQR(contenido: String) {
        _contenidoQR.value = contenido
    }
}