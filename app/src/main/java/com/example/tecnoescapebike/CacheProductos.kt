package com.example.tecnoescapebike

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class CacheProductos(contexto: Context) {

    private val preferencias = contexto.getSharedPreferences("cache_productos", Context.MODE_PRIVATE)

    fun guardar(productos: List<Producto>) {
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
        val edit = preferencias.edit()
        edit.putString("lista", lista.toString())
        edit.apply()
    }

    fun cargar(): List<Producto> {
        val texto = preferencias.getString("lista", null)
        if (texto == null) {
            return emptyList()
        }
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
}