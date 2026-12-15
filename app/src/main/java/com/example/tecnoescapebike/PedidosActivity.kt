package com.example.tecnoescapebike

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityPedidosBinding
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent

class PedidosActivity : BaseActivity() {

    private lateinit var binding: ActivityPedidosBinding
    private val baseDeDatos = ConexionMySQL()
    private var usuario = "invitado"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_pedidos)
        configurarPantalla(R.id.nav_pedidos)

        val usuarioFirebase = FirebaseAuth.getInstance().currentUser
        usuario = usuarioFirebase?.email ?: usuarioFirebase?.displayName ?: "invitado"

        binding.aviso = ""
        cargarPedidos()
    }

    // Leer los pedidos
    private fun cargarPedidos() {
        binding.progreso.visibility = View.VISIBLE

        Thread {
            val pedidos = mutableListOf<Pedido>()
            var error: String? = null

            try {
                val conectar = baseDeDatos.conexion()
                val sql = "SELECT id, usuario, total, estado, " +
                        "DATE_FORMAT(fecha, '%d/%m/%Y %H:%i') AS fecha, resumen " +
                        "FROM pedidos WHERE usuario = ? ORDER BY id DESC"
                val consulta = conectar.prepareStatement(sql)
                consulta.setString(1, usuario)
                val resultado = consulta.executeQuery()
                while (resultado.next()) {
                    pedidos.add(
                        Pedido(
                            resultado.getInt("id"),
                            resultado.getString("usuario"),
                            resultado.getDouble("total"),
                            resultado.getString("estado"),
                            resultado.getString("fecha"),
                            resultado.getString("resumen")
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
                    mostrarPedidos(pedidos)
                }
            }
        }.start()
    }

    private fun mostrarPedidos(pedidos: List<Pedido>) {
        binding.listaPedidos.removeAllViews()

        if (pedidos.isEmpty()) {
            binding.aviso = "Todavía no tienes pedidos"
            aplicarModo()
            return
        }

        binding.aviso = "Toca un pedido para avanzar su estado. Si ya está entregado, puedes devolverlo."

        for (pedido in pedidos) {
            val fila = layoutInflater.inflate(R.layout.item_producto, binding.listaPedidos, false)
            fila.findViewById<TextView>(R.id.tvNombre).text =
                "Pedido nº ${pedido.id}  ·  ${pedido.fecha}"
            fila.findViewById<TextView>(R.id.tvPrecio).text =
                String.format("%.2f €  ·  Estado: %s", pedido.total, pedido.estado)
            fila.findViewById<TextView>(R.id.tvDescripcion).text = pedido.resumen

            // Al tocar, el pedido avanza de estado (seguimiento)
            fila.setOnClickListener { avanzarEstado(pedido) }
            binding.listaPedidos.addView(fila)
        }

        aplicarModo()
    }

    // Actualizar el estado
    private fun avanzarEstado(pedido: Pedido) {
        val nuevoEstado = when (pedido.estado) {
            "Preparando" -> "Enviado"
            "Enviado" -> "Entregado"
            else -> {
                // Si ya está entregado, se puede devolver
                val intent = Intent(this, DevolucionesActivity::class.java)
                intent.putExtra("pedidoId", pedido.id)
                startActivity(intent)
                return
            }
        }

        Thread {
            var error: String? = null
            try {
                val conectar = baseDeDatos.conexion()
                val consulta = conectar.prepareStatement("UPDATE pedidos SET estado = ? WHERE id = ?")
                consulta.setString(1, nuevoEstado)
                consulta.setInt(2, pedido.id)
                consulta.executeUpdate()
                consulta.close()
                conectar.close()
            } catch (e: Exception) {
                error = e.message
            }

            runOnUiThread {
                if (error != null) {
                    Toast.makeText(this, "Error MySQL: $error", Toast.LENGTH_LONG).show()
                } else {
                    NotificacionPago().mostrar(
                        this,
                        "Pedido nº ${pedido.id}",
                        "Tu pedido ahora está: $nuevoEstado"
                    )
                    cargarPedidos()
                }
            }
        }.start()
    }
}