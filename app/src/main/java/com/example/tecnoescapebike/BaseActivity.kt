package com.example.tecnoescapebike

import android.content.Intent
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.ImageView
import android.widget.Toast

open class BaseActivity : AppCompatActivity(), SensorEventListener {

    protected lateinit var gestorSensores: SensorManager
    private var sensorLuz: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        gestorSensores = getSystemService(SENSOR_SERVICE) as SensorManager
        sensorLuz = gestorSensores.getDefaultSensor(Sensor.TYPE_LIGHT)

        if (sensorLuz == null) {
            Toast.makeText(this, "El sensor de luz no funciona", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        sensorLuz?.let {
            gestorSensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        gestorSensores.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            val luz = event.values[0]
            val hayPocaLuz = luz < 20f

            val ajustes = getSharedPreferences("ajustes", MODE_PRIVATE)
            val modoOscuro = ajustes.getBoolean("modoOscuro", false)
            if (hayPocaLuz != modoOscuro) {
                val edit = ajustes.edit()
                edit.putBoolean("modoOscuro", hayPocaLuz)
                edit.apply()
                aplicarModo()
            }
        }
    }

    // Llamar después de setContentView. itemMarcado = qué botón de la barra se ve activo
    protected fun configurarPantalla(itemMarcado: Int) {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        aplicarModo()

        val barra = findViewById<BottomNavigationView>(R.id.bottomNav)
        barra.selectedItemId = itemMarcado

        barra.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_inicio) {
                irAInicio()
            } else {
                var intent = Intent(this, PerfilActivity::class.java)
                if (item.itemId == R.id.nav_catalogo) {
                    intent = Intent(this, CatalogoActivity::class.java)
                } else if (item.itemId == R.id.nav_carrito) {
                    intent = Intent(this, CarritoActivity::class.java)
                } else if (item.itemId == R.id.nav_pedidos) {
                    intent = Intent(this, PedidosActivity::class.java)
                }
                startActivity(intent)
                if (this !is MainActivity) finish()
            }
            true
        }

        // Si pulsa Inicio estando en una pantalla que no es Inicio (Contacto, Favoritos...)
        barra.setOnItemReselectedListener {
            if (itemMarcado == R.id.nav_inicio && this !is MainActivity) irAInicio()
        }
    }

    // Cambia el fondo y las letras de toda la pantalla según el modo
    protected fun aplicarModo() {
        val raiz = findViewById<View>(R.id.main)
        if (raiz == null) {
            return
        }
        val ajustes = getSharedPreferences("ajustes", MODE_PRIVATE)
        val modoOscuro = ajustes.getBoolean("modoOscuro", false)
        // Modo claro: gris suave. Modo oscuro (poca luz): negro
        val colorFondo = if (modoOscuro) Color.parseColor("#0A0A0A") else Color.parseColor("#F2F2F2")
        val colorTexto = if (modoOscuro) Color.WHITE else Color.parseColor("#111111")
        raiz.setBackgroundColor(colorFondo)
        pintarTextos(raiz, colorTexto)
    }

    // Recorre todas las vistas de la pantalla y cambia el color de los textos
    private fun pintarTextos(vista: View, color: Int) {
        // La barra inferior se queda con sus colores
        if (vista is BottomNavigationView) return

        // Los botones también son TextView, pero los dejamos como están
        if (vista is TextView && vista !is Button) {
            vista.setTextColor(color)
        }
        if (vista is ViewGroup) {
            for (i in 0 until vista.childCount) {
                pintarTextos(vista.getChildAt(i), color)
            }
        }
    }

    private fun irAInicio() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
    }

    // Pone la foto del producto buscándola por su nombre en drawable
    protected fun ponerFoto(nombreFoto: String, imagen: ImageView) {
        val id = resources.getIdentifier(nombreFoto, "drawable", packageName)
        if (id != 0) {
            imagen.setImageResource(id)
            imagen.visibility = View.VISIBLE
        } else {
            imagen.visibility = View.GONE
        }
    }
}