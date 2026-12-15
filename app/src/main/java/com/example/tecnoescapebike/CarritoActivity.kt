package com.example.tecnoescapebike

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityCarritoBinding
import com.google.firebase.auth.FirebaseAuth

class CarritoActivity : BaseActivity() {

    private lateinit var binding: ActivityCarritoBinding
    private lateinit var carrito: CarritoPrefs

    private var acelerometro: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_carrito)
        configurarPantalla(R.id.nav_carrito)

        carrito = CarritoPrefs(this)
        acelerometro = gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        binding.btnVaciar.setOnClickListener {
            carrito.vaciar()
            mostrarCarrito()
        }

        binding.btnFinalizar.setOnClickListener {
            finalizarCompra()
        }

        mostrarCarrito()
    }

    // Encender también el acelerómetro (el de luz lo enciende BaseActivity)
    override fun onResume() {
        super.onResume()
        acelerometro?.let {
            gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        // Sensor de luz (modo oscuro)
        super.onSensorChanged(event)

        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Si en alguna dirección se mueve con mucha fuerza, es que lo están agitando
            if (x > 15 || x < -15 || y > 15 || y < -15 || z > 15 || z < -15) {
                vaciarAlAgitar()
            }
        }
    }

    private fun vaciarAlAgitar() {
        if (carrito.listar().isNotEmpty()) {
            carrito.vaciar()
            mostrarCarrito()
            Toast.makeText(this, "Carrito vaciado al agitar el móvil", Toast.LENGTH_SHORT).show()
        }
    }

    private fun finalizarCompra() {
        val items = carrito.listar()
        if (items.isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
            return
        }

        val usuarioFirebase = FirebaseAuth.getInstance().currentUser
        val usuario = usuarioFirebase?.email ?: usuarioFirebase?.displayName ?: "invitado"
        val total = carrito.total()

        // Texto con lo comprado, por ejemplo: "2 x Casco, 1 x Guantes"
        var resumen = items.joinToString(", ") { "${it.cantidad} x ${it.nombre}" }
        if (resumen.length > 500) {
            resumen = resumen.substring(0, 497) + "..."
        }

        Thread {
            var error: String? = null
            try {
                val conectar = ConexionMySQL().conexion()
                val sql = "INSERT INTO pedidos (usuario, total, estado, resumen) VALUES (?, ?, ?, ?)"
                val consulta = conectar.prepareStatement(sql)
                consulta.setString(1, usuario)
                consulta.setDouble(2, total)
                consulta.setString(3, "Preparando")
                consulta.setString(4, resumen)
                consulta.executeUpdate()
                consulta.close()
                conectar.close()
            } catch (e: Exception) {
                error = e.message
            }

            runOnUiThread {
                if (error == null) {
                    carrito.vaciar()
                    mostrarCarrito()
                    NotificacionPago().mostrar(
                        this,
                        "Pago confirmado",
                        String.format("Hemos recibido tu pedido de %.2f €", total)
                    )
                    Toast.makeText(this, "Compra realizada", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Error MySQL: $error", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun mostrarCarrito() {
        binding.listaCarrito.removeAllViews()
        val items = carrito.listar()

        if (items.isEmpty()) {
            binding.total = "El carrito está vacío"
            aplicarModo()
            return
        }

        for (item in items) {
            val fila = layoutInflater.inflate(R.layout.item_carrito, binding.listaCarrito, false)
            fila.findViewById<TextView>(R.id.tvNombre).text = item.nombre
            fila.findViewById<TextView>(R.id.tvPrecio).text =
                String.format("%d x %.2f €  =  %.2f €", item.cantidad, item.precio, item.cantidad * item.precio)
            ponerFoto(item.imagenUrl, fila.findViewById(R.id.imgProducto))
            binding.listaCarrito.addView(fila)
        }

        binding.total = String.format("Total: %.2f €", carrito.total())

        // Aplicar el modo claro/oscuro a las filas recién creadas
        aplicarModo()
    }
}