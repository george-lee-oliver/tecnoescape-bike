package com.example.tecnoescapebike

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityGestionProductosBinding
import java.sql.Connection

class GestionProductosActivity : BaseActivity() {

    private lateinit var binding: ActivityGestionProductosBinding
    private val baseDeDatos = ConexionMySQL()

    // null = estamos creando uno nuevo; con número = estamos editando ese producto
    private var idSeleccionado: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_gestion_productos)
        configurarPantalla(R.id.nav_perfil)

        binding.seleccion = "Nuevo producto"

        binding.btnGuardar.setOnClickListener { guardar() }
        binding.btnEliminar.setOnClickListener { eliminar() }
        binding.btnNuevo.setOnClickListener { limpiarFormulario() }
        binding.btnRecargar.setOnClickListener { cargarDatos() }

        cargarDatos()
    }

    // Leer los productos
    private fun cargarDatos() {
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
                if (error != null) {
                    Toast.makeText(this, "Error MySQL: $error", Toast.LENGTH_LONG).show()
                } else {
                    mostrarProductos(productos)
                }
            }
        }.start()
    }

    private fun mostrarProductos(productos: List<Producto>) {
        binding.listaProductos.removeAllViews()
        for (producto in productos) {
            val fila = layoutInflater.inflate(R.layout.item_producto, binding.listaProductos, false)
            fila.findViewById<TextView>(R.id.tvNombre).text = producto.nombre
            fila.findViewById<TextView>(R.id.tvPrecio).text =
                String.format("%.2f €  ·  Stock: %d  ·  %s", producto.precio, producto.stock, producto.categoria)
            fila.findViewById<TextView>(R.id.tvDescripcion).text = producto.descripcion
            // Al tocar una fila, se carga en el formulario
            fila.setOnClickListener { seleccionar(producto) }
            binding.listaProductos.addView(fila)
        }
        aplicarModo()
    }

    private fun seleccionar(producto: Producto) {
        idSeleccionado = producto.id
        binding.etNombre.setText(producto.nombre)
        binding.etDescripcion.setText(producto.descripcion)
        binding.etPrecio.setText(producto.precio.toString())
        binding.etStock.setText(producto.stock.toString())
        binding.etImagen.setText(producto.imagenUrl)

        // Pone el Spinner en la categoría del producto
        val categorias = resources.getStringArray(R.array.categorias)
        val posicion = categorias.indexOf(producto.categoria)
        if (posicion >= 0) {
            binding.spCategoria.setSelection(posicion)
        }

        binding.seleccion = "Editando producto nº ${producto.id}"
    }

    private fun limpiarFormulario() {
        idSeleccionado = null
        binding.etNombre.text.clear()
        binding.etDescripcion.text.clear()
        binding.etPrecio.text.clear()
        binding.etStock.text.clear()
        binding.etImagen.text.clear()
        binding.spCategoria.setSelection(0)
        binding.seleccion = "Nuevo producto"
    }

    // Crear y actualizar
    private fun guardar() {
        val nombre = binding.etNombre.text.toString().trim()
        val descripcion = binding.etDescripcion.text.toString().trim()
        val imagen = binding.etImagen.text.toString().trim()
        val categoria = binding.spCategoria.selectedItem.toString()
        val precio = binding.etPrecio.text.toString().trim().replace(",", ".").toDoubleOrNull()
        val stock = binding.etStock.text.toString().trim().toIntOrNull()

        if (nombre.isEmpty()) {
            binding.etNombre.error = "Escribe el nombre"
            return
        }
        if (precio == null) {
            binding.etPrecio.error = "Precio no válido"
            return
        }
        if (stock == null) {
            binding.etStock.error = "Stock no válido"
            return
        }

        val id = idSeleccionado
        Thread {
            var mensaje: String
            var correcto = false

            try {
                val conectar = baseDeDatos.conexion()
                val categoriaId = buscarCategoriaId(conectar, categoria)
                if (categoriaId == null) {
                    mensaje = "La categoría \"$categoria\" no existe"
                } else if (id == null) {
                    val sql = "INSERT INTO productos " +
                            "(nombre, descripcion, precio, stock, imagen_url, categoria_id) " +
                            "VALUES (?, ?, ?, ?, ?, ?)"
                    val consulta = conectar.prepareStatement(sql)
                    consulta.setString(1, nombre)
                    consulta.setString(2, descripcion)
                    consulta.setDouble(3, precio)
                    consulta.setInt(4, stock)
                    consulta.setString(5, imagen)
                    consulta.setInt(6, categoriaId)
                    consulta.executeUpdate()
                    consulta.close()
                    mensaje = "Producto creado"
                    correcto = true
                } else {
                    val sql = "UPDATE productos SET nombre = ?, descripcion = ?, precio = ?, " +
                            "stock = ?, imagen_url = ?, categoria_id = ? WHERE id = ?"
                    val consulta = conectar.prepareStatement(sql)
                    consulta.setString(1, nombre)
                    consulta.setString(2, descripcion)
                    consulta.setDouble(3, precio)
                    consulta.setInt(4, stock)
                    consulta.setString(5, imagen)
                    consulta.setInt(6, categoriaId)
                    consulta.setInt(7, id)
                    consulta.executeUpdate()
                    consulta.close()
                    mensaje = "Producto actualizado"
                    correcto = true
                }
                conectar.close()
            } catch (e: Exception) {
                mensaje = "Error MySQL: ${e.message}"
            }
            runOnUiThread {
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                if (correcto) {
                    limpiarFormulario()
                    cargarDatos()
                }
            }
        }.start()
    }

    // Borrar
    private fun eliminar() {
        val id = idSeleccionado
        if (id == null) {
            Toast.makeText(this, "Toca primero un producto de la lista", Toast.LENGTH_SHORT).show()
            return
        }
        Thread {
            var mensaje: String
            var correcto = false

            try {
                val conectar = baseDeDatos.conexion()
                val consulta = conectar.prepareStatement("DELETE FROM productos WHERE id = ?")
                consulta.setInt(1, id)
                consulta.executeUpdate()
                consulta.close()
                conectar.close()
                mensaje = "Producto eliminado"
                correcto = true
            } catch (e: Exception) {
                mensaje = "Error MySQL: ${e.message}"
            }
            runOnUiThread {
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                if (correcto) {
                    limpiarFormulario()
                    cargarDatos()
                }
            }
        }.start()
    }

    private fun buscarCategoriaId(conectar: Connection, nombre: String): Int? {
        val consulta = conectar.prepareStatement("SELECT id FROM categorias WHERE nombre = ?")
        consulta.setString(1, nombre)
        val resultado = consulta.executeQuery()
        val id = if (resultado.next()) resultado.getInt("id") else null
        resultado.close()
        consulta.close()
        return id
    }
}