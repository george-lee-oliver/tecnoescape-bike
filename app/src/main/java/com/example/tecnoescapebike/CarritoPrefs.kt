package com.example.tecnoescapebike

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Una línea del carrito: un producto y cuántas unidades hay
data class ItemCarrito(
    val id: Int,
    val nombre: String,
    val precio: Double,
    var cantidad: Int,
    val imagenUrl: String
)

class CarritoPrefs(contexto: Context) {

    private val preferencias = contexto.getSharedPreferences("carrito", Context.MODE_PRIVATE)

    // Añade una unidad del producto (si ya estaba, suma 1)
    fun agregar(producto: Producto) {
        val items = listar().toMutableList()

        // Si ya estaba en el carrito, sumamos 1
        var encontrado = false
        for (item in items) {
            if (item.id == producto.id) {
                item.cantidad += 1
                encontrado = true
            }
        }

        // Si no estaba, lo añadimos con cantidad 1
        if (!encontrado) {
            items.add(ItemCarrito(producto.id, producto.nombre, producto.precio, 1, producto.imagenUrl))
        }
        guardar(items)
    }

    // Devuelve todo lo que hay en el carrito
    fun listar(): List<ItemCarrito> {
        val texto = preferencias.getString("items", null)
        if (texto == null){
            return emptyList()
        }
        val items = mutableListOf<ItemCarrito>()
        val lista = JSONArray(texto)
        for (i in 0 until lista.length()) {
            val o = lista.getJSONObject(i)
            items.add(
                ItemCarrito(
                    o.getInt("id"),
                    o.getString("nombre"),
                    o.getDouble("precio"),
                    o.getInt("cantidad"),
                    o.optString("imagenUrl", "")
                )
            )
        }
        return items
    }

    // Suma de precio x cantidad de todas las líneas
    fun total(): Double {
        var suma = 0.0
        for (item in listar()) {
            suma += item.precio * item.cantidad
        }
        return suma
    }

    // Deja el carrito vacío
    fun vaciar() {
        preferencias.edit().remove("items").apply()
    }

    private fun guardar(items: List<ItemCarrito>) {
        val lista = JSONArray()
        for (item in items) {
            val o = JSONObject()
            o.put("id", item.id)
            o.put("nombre", item.nombre)
            o.put("precio", item.precio)
            o.put("cantidad", item.cantidad)
            o.put("imagenUrl", item.imagenUrl)
            lista.put(o)
        }
        val edit = preferencias.edit()
        edit.putString("items", lista.toString())
        edit.apply()
    }
}