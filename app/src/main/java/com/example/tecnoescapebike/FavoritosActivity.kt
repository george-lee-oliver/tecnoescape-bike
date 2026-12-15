package com.example.tecnoescapebike

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityFavoritosBinding

class FavoritosActivity : BaseActivity() {

    private lateinit var binding: ActivityFavoritosBinding
    private lateinit var favoritos: FavoritosPrefs
    private lateinit var carrito: CarritoPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_favoritos)
        configurarPantalla(R.id.nav_inicio)

        favoritos = FavoritosPrefs(this)
        carrito = CarritoPrefs(this)

        mostrarFavoritos()
    }

    private fun mostrarFavoritos() {
        binding.listaFavoritos.removeAllViews()
        val productos = favoritos.listar()

        if (productos.isEmpty()) {
            binding.aviso = "Todavía no tienes favoritos. Añádelos desde el catálogo."
            aplicarModo()
            return
        }

        binding.aviso = "Tienes ${productos.size} productos en favoritos"

        for (producto in productos) {
            val fila = layoutInflater.inflate(R.layout.item_producto, binding.listaFavoritos, false)
            fila.findViewById<TextView>(R.id.tvNombre).text = producto.nombre
            fila.findViewById<TextView>(R.id.tvPrecio).text =
                String.format("%.2f €  ·  %s", producto.precio, producto.categoria)
            fila.findViewById<TextView>(R.id.tvDescripcion).text = producto.descripcion
            ponerFoto(producto.imagenUrl, fila.findViewById(R.id.imgProducto))

            val botonAnadir = fila.findViewById<Button>(R.id.btnAnadir)
            botonAnadir.visibility = View.VISIBLE
            botonAnadir.setOnClickListener {
                carrito.agregar(producto)
                Toast.makeText(this, "${producto.nombre} añadido al carrito", Toast.LENGTH_SHORT).show()
            }

            val botonFavorito = fila.findViewById<Button>(R.id.btnFavorito)
            botonFavorito.visibility = View.VISIBLE
            botonFavorito.text = "Quitar de favoritos"
            botonFavorito.setOnClickListener {
                favoritos.quitar(producto.id)
                Toast.makeText(this, "${producto.nombre} quitado de favoritos", Toast.LENGTH_SHORT).show()
                mostrarFavoritos()
            }

            binding.listaFavoritos.addView(fila)
        }

        aplicarModo()
    }
}