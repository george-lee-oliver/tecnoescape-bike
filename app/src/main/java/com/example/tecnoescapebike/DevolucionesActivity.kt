package com.example.tecnoescapebike

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityDevolucionesBinding
import com.google.firebase.auth.FirebaseAuth

class DevolucionesActivity : BaseActivity() {

    private lateinit var binding: ActivityDevolucionesBinding
    private val baseDeDatos = ConexionMySQL()
    private var usuario = "invitado"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_devoluciones)
        configurarPantalla(R.id.nav_inicio)

        val usuarioFirebase = FirebaseAuth.getInstance().currentUser
        usuario = usuarioFirebase?.email ?: usuarioFirebase?.displayName ?: "invitado"

        // Si venimos desde Pedidos, el número de pedido ya viene puesto
        val pedidoId = intent.getIntExtra("pedidoId", 0)
        if (pedidoId != 0) {
            binding.etPedido.setText(pedidoId.toString())
        }

        binding.btnSolicitar.setOnClickListener {
            solicitarDevolucion()
        }

        binding.aviso = ""
        cargarDevoluciones()
    }

    // Crear una devolución nueva
    private fun solicitarDevolucion() {
        val pedidoId = binding.etPedido.text.toString().trim().toIntOrNull()
        val motivo = binding.spMotivo.selectedItem.toString()

        if (pedidoId == null) {
            binding.etPedido.error = "Escribe el número de pedido"
            return
        }

        Thread {
            var mensaje: String
            try {
                val conectar = baseDeDatos.conexion()

                // 1. Comprobar que el pedido es de este usuario y está entregado
                val consultaPedido = conectar.prepareStatement(
                    "SELECT estado FROM pedidos WHERE id = ? AND usuario = ?"
                )
                consultaPedido.setInt(1, pedidoId)
                consultaPedido.setString(2, usuario)
                val resultadoPedido = consultaPedido.executeQuery()
                var estadoPedido: String? = null
                if (resultadoPedido.next()) {
                    estadoPedido = resultadoPedido.getString("estado")
                }
                resultadoPedido.close()
                consultaPedido.close()

                // 2. Comprobar que no se ha pedido ya la devolución
                val consultaRepetida = conectar.prepareStatement(
                    "SELECT id FROM devoluciones WHERE pedido_id = ?"
                )
                consultaRepetida.setInt(1, pedidoId)
                val resultadoRepetida = consultaRepetida.executeQuery()
                val yaExiste = resultadoRepetida.next()
                resultadoRepetida.close()
                consultaRepetida.close()

                if (estadoPedido == null) {
                    mensaje = "No tienes ningún pedido con ese número"
                } else if (estadoPedido != "Entregado") {
                    mensaje = "Solo se pueden devolver pedidos entregados"
                } else if (yaExiste) {
                    mensaje = "Ya has pedido la devolución de ese pedido"
                } else {
                    // 3. Guardar la devolución
                    val sql = "INSERT INTO devoluciones (pedido_id, usuario, motivo) VALUES (?, ?, ?)"
                    val consulta = conectar.prepareStatement(sql)
                    consulta.setInt(1, pedidoId)
                    consulta.setString(2, usuario)
                    consulta.setString(3, motivo)
                    consulta.executeUpdate()
                    consulta.close()
                    mensaje = "Devolución solicitada"
                }
                conectar.close()
            } catch (e: Exception) {
                mensaje = "Error MySQL: ${e.message}"
            }

            runOnUiThread {
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                if (mensaje == "Devolución solicitada") {
                    NotificacionPago().mostrar(
                        this,
                        "Devolución del pedido nº $pedidoId",
                        "Hemos recibido tu solicitud de devolución"
                    )
                    binding.etPedido.text.clear()
                    cargarDevoluciones()
                }
            }
        }.start()
    }

    // Leer las devoluciones del usuario
    private fun cargarDevoluciones() {
        binding.progreso.visibility = View.VISIBLE

        Thread {
            val devoluciones = mutableListOf<Devolucion>()
            var error: String? = null

            try {
                val conectar = baseDeDatos.conexion()
                val sql = "SELECT id, pedido_id, motivo, estado, " +
                        "DATE_FORMAT(fecha, '%d/%m/%Y %H:%i') AS fecha " +
                        "FROM devoluciones WHERE usuario = ? ORDER BY id DESC"
                val consulta = conectar.prepareStatement(sql)
                consulta.setString(1, usuario)
                val resultado = consulta.executeQuery()
                while (resultado.next()) {
                    devoluciones.add(
                        Devolucion(
                            resultado.getInt("id"),
                            resultado.getInt("pedido_id"),
                            resultado.getString("motivo"),
                            resultado.getString("estado"),
                            resultado.getString("fecha")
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
                    mostrarDevoluciones(devoluciones)
                }
            }
        }.start()
    }

    private fun mostrarDevoluciones(devoluciones: List<Devolucion>) {
        binding.listaDevoluciones.removeAllViews()

        if (devoluciones.isEmpty()) {
            binding.aviso = "Todavía no has pedido ninguna devolución"
            aplicarModo()
            return
        }

        binding.aviso = "Toca una devolución para avanzar su estado"

        for (devolucion in devoluciones) {
            val fila = layoutInflater.inflate(R.layout.item_producto, binding.listaDevoluciones, false)
            fila.findViewById<TextView>(R.id.tvNombre).text =
                "Devolución nº ${devolucion.id}  ·  Pedido nº ${devolucion.pedidoId}"
            fila.findViewById<TextView>(R.id.tvPrecio).text =
                "Estado: ${devolucion.estado}  ·  ${devolucion.fecha}"
            fila.findViewById<TextView>(R.id.tvDescripcion).text = "Motivo: ${devolucion.motivo}"

            fila.setOnClickListener { avanzarEstado(devolucion) }
            binding.listaDevoluciones.addView(fila)
        }

        aplicarModo()
    }

    // Actualizar el estado (simula lo que haría la tienda)
    private fun avanzarEstado(devolucion: Devolucion) {
        val nuevoEstado = when (devolucion.estado) {
            "Solicitada" -> "Aceptada"
            "Aceptada" -> "Reembolsada"
            else -> {
                Toast.makeText(this, "Esta devolución ya está reembolsada", Toast.LENGTH_SHORT).show()
                return
            }
        }

        Thread {
            var error: String? = null
            try {
                val conectar = baseDeDatos.conexion()
                val consulta = conectar.prepareStatement("UPDATE devoluciones SET estado = ? WHERE id = ?")
                consulta.setString(1, nuevoEstado)
                consulta.setInt(2, devolucion.id)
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
                        "Devolución nº ${devolucion.id}",
                        "Tu devolución ahora está: $nuevoEstado"
                    )
                    cargarDevoluciones()
                }
            }
        }.start()
    }
}