package com.example.upeventas.model

data class PlatilloFavorito(
    val platilloId: Long,
    val nombrePlatillo: String,
    val categoria: String,
    val instrucciones: String,
    val imagen : String
)
