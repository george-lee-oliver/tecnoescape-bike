package com.example.tecnoescapebike

data class Pedido(
    var id: Int,
    var usuario: String,
    var total: Double,
    var estado: String,
    var fecha: String,
    var resumen: String
)