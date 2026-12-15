package com.example.tecnoescapebike

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class FavoritosPrefs(contexto: Context) {

    private val preferencias =
        contexto.getSharedPreferences("favoritos", Context.MODE_PRIVATE)

    // Devuelve todos los productos favoritos
    fun listar(): List<Producto> {
        val texto = preferencias.getString("lista", null) ?: return emptyList()
        val productos = mutableListOf<Producto>()
        val lista = JSONArray(texto)
        for (i in 0 until lista.length()) {
            val o = lista.getJSONObject(i)
            productos.add(
                Producto(
                    o.getInt("id"),
                    o.getString("nombre"),
                    o.getString("descripcion"),
                    o.getDouble("precio"),
                    o.getInt("stock"),
                    o.getString("imagenUrl"),
                    o.getString("categoria")
                )
            )
        }
        return productos
    }

    // Mira si un producto ya está en favoritos
    fun esFavorito(id: Int): Boolean {
        for (producto in listar()) {
            if (producto.id == id) {
                return true
            }
        }
        return false
    }

    fun agregar(producto: Producto) {
        if (esFavorito(producto.id)) {
            return
        }
        val productos = listar().toMutableList()
        productos.add(producto)
        guardar(productos)
    }

    fun quitar(id: Int) {
        val productos = mutableListOf<Producto>()
        for (producto in listar()) {
            if (producto.id != id) {
                productos.add(producto)
            }
        }
        guardar(productos)
    }

    private fun guardar(productos: List<Producto>) {
        val lista = JSONArray()
        for (p in productos) {
            val objeto = JSONObject()
            objeto.put("id", p.id)
            objeto.put("nombre", p.nombre)
            objeto.put("descripcion", p.descripcion)
            objeto.put("precio", p.precio)
            objeto.put("stock", p.stock)
            objeto.put("imagenUrl", p.imagenUrl)
            objeto.put("categoria", p.categoria)
            lista.put(objeto)
        }
        preferencias.edit().putString("lista", lista.toString()).apply()
    }
}