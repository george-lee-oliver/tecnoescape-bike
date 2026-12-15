package com.example.tecnoescapebike

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityCatalogoBinding

class CatalogoActivity : BaseActivity() {

    private lateinit var binding: ActivityCatalogoBinding
    private val baseDeDatos = ConexionMySQL()
    private lateinit var cache: CacheProductos
    private lateinit var carrito: CarritoPrefs
    private lateinit var favoritos: FavoritosPrefs
    private var categoria: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_catalogo)
        configurarPantalla(R.id.nav_catalogo)

        cache = CacheProductos(this)
        carrito = CarritoPrefs(this)
        favoritos = FavoritosPrefs(this)

        categoria = intent.getStringExtra("categoria")
        binding.titulo =
            if (categoria != null){
                "Catálogo: $categoria"
            } else{
                "Todo el catálogo"}

        val guardados = cache.cargar()
        if (guardados.isNotEmpty()) {
            mostrarProductos(filtrar(guardados))
        }

        actualizarDesdeMySQL(guardados.isNotEmpty())
    }

    // Si hay categoría, deja solo los productos de esa categoría
    private fun filtrar(productos: List<Producto>): List<Producto> {
        // Si no hay categoría elegida, devolvemos todos
        if (categoria == null) {
            return productos
        }

        // Si hay categoría, nos quedamos solo con los de esa categoría
        val resultado = mutableListOf<Producto>()
        for (producto in productos) {
            if (producto.categoria == categoria) {
                resultado.add(producto)
            }
        }
        return resultado
    }

    private fun actualizarDesdeMySQL(hayCache: Boolean) {
        binding.progreso.visibility = View.VISIBLE

        Thread {
            val productos = mutableListOf<Producto>()
            var error: String? = null

            try {
                val conectar = baseDeDatos.conexion()
                val sql = "SELECT p.id, p.nombre, p.descripcion, p.precio, p.stock, " +
                        "p.imagen_url, c.nombre AS categoria " +
                        "FROM productos p JOIN categorias c ON c.id = p.categoria_id " +
                        "ORDER BY p.id"
                val consulta = conectar.prepareStatement(sql)
                val resultado = consulta.executeQuery()
                while (resultado.next()) {
                    productos.add(
                        Producto(
                            resultado.getInt("id"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion") ?: "",
                            resultado.getDouble("precio"),
                            resultado.getInt("stock"),
                            resultado.getString("imagen_url") ?: "",
                            resultado.getString("categoria")
                        )
                    )
                }
                resultado.close()
                consulta.close()
                conectar.close()
            } catch (e: Exception) {
                error = e.message
            }

            runOnUiThread {
                binding.progreso.visibility = View.GONE
                if (error == null) {
                    cache.guardar(productos)
                    mostrarProductos(filtrar(productos))
                } else if (hayCache) {
                    Toast.makeText(this, "Sin conexión: se muestran datos guardados", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Error MySQL: $error", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun mostrarProductos(productos: List<Producto>) {
        binding.listaProductos.removeAllViews()

        if (productos.isEmpty()) {
            Toast.makeText(this, "No hay productos en esta categoría", Toast.LENGTH_SHORT).show()
            return
        }

        for (producto in productos) {
            val fila = layoutInflater.inflate(R.layout.item_producto, binding.listaProductos, false)
            fila.findViewById<TextView>(R.id.tvNombre).text = producto.nombre
            fila.findViewById<TextView>(R.id.tvPrecio).text =
                String.format("%.2f €  ·  Stock: %d", producto.precio, producto.stock)
            fila.findViewById<TextView>(R.id.tvDescripcion).text = producto.descripcion
            ponerFoto(producto.imagenUrl, fila.findViewById(R.id.imgProducto))

            val botonAnadir = fila.findViewById<Button>(R.id.btnAnadir)
            botonAnadir.visibility = View.VISIBLE
            botonAnadir.setOnClickListener {
                carrito.agregar(producto)
                Toast.makeText(this, "${producto.nombre} añadido al carrito", Toast.LENGTH_SHORT).show()
            }

            // Botón de favoritos: cambia el texto según si ya está guardado o no
            val botonFavorito = fila.findViewById<Button>(R.id.btnFavorito)
            botonFavorito.visibility = View.VISIBLE
            if (favoritos.esFavorito(producto.id)) {
                botonFavorito.text = "Quitar de favoritos"
            } else {
                botonFavorito.text = "Añadir a favoritos"
            }
            botonFavorito.setOnClickListener {
                if (favoritos.esFavorito(producto.id)) {
                    favoritos.quitar(producto.id)
                    botonFavorito.text = "Añadir a favoritos"
                    Toast.makeText(this, "${producto.nombre} quitado de favoritos", Toast.LENGTH_SHORT).show()
                } else {
                    favoritos.agregar(producto)
                    botonFavorito.text = "Quitar de favoritos"
                    Toast.makeText(this, "${producto.nombre} añadido a favoritos", Toast.LENGTH_SHORT).show()
                }
            }

            binding.listaProductos.addView(fila)
        }

        // Aplicar el modo claro/oscuro a las filas recién creadas
        aplicarModo()
    }
}