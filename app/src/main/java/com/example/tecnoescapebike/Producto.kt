package com.example.tecnoescapebike

data class Producto(
    var id: Int,
    var nombre: String,
    var descripcion: String,
    var precio: Double,
    var stock: Int,
    var imagenUrl: String,
    var categoria: String
)