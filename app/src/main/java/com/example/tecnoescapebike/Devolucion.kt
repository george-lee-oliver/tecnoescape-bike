package com.example.tecnoescapebike

data class Devolucion(
    var id: Int,
    var pedidoId: Int,
    var motivo: String,
    var estado: String,
    var fecha: String
)