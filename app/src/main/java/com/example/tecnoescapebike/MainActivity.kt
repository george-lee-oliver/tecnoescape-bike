package com.example.tecnoescapebike

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    // Ventana que pide el permiso de notificaciones
    private val pedirPermisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        configurarPantalla(R.id.nav_inicio)

        // Descarga los productos en segundo plano y los guarda en la caché
        precargarCache()

        // Notificaciones
        prepararNotificaciones()

        // Saludo con el nombre o el correo del usuario
        val usuario = FirebaseAuth.getInstance().currentUser
        val nombre = usuario?.displayName ?: usuario?.email ?: ""
        binding.saludo = "Hola $nombre"

        // Botones de categorías: abren el catálogo filtrado
        // Botones de categorías: abren el catálogo filtrado
        binding.btnCascos.setOnClickListener { abrirCategoria("Cascos") }
        binding.btnChaquetas.setOnClickListener { abrirCategoria("Chaquetas") }
        binding.btnGuantes.setOnClickListener { abrirCategoria("Guantes") }
        binding.btnPantalones.setOnClickListener { abrirCategoria("Pantalones") }
        binding.btnLubricantes.setOnClickListener { abrirCategoria("Lubricantes") }
        binding.btnRepuestos.setOnClickListener { abrirCategoria("Repuestos") }
        binding.btnOutlet.setOnClickListener { abrirCategoria("Outlet") }
        binding.btnBlackFriday.setOnClickListener { abrirCategoria("Black Friday") }

        // Resto de accesos
        binding.btnFavoritos.setOnClickListener {
            startActivity(Intent(this, FavoritosActivity::class.java))
        }
        binding.btnPedidos.setOnClickListener {
            startActivity(Intent(this, PedidosActivity::class.java))
        }
        binding.btnDevoluciones.setOnClickListener {
            startActivity(Intent(this, DevolucionesActivity::class.java))
        }
        binding.btnContacto.setOnClickListener {
            startActivity(Intent(this, ContactoActivity::class.java))
        }
        binding.btnPerfil.setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }
    }

    private fun abrirCategoria(categoria: String) {
        val intent = Intent(this, CatalogoActivity::class.java)
        intent.putExtra("categoria", categoria)
        startActivity(intent)
    }

    private fun prepararNotificaciones() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            Log.d("FCM", "Token: $token")
        }

        FirebaseMessaging.getInstance().subscribeToTopic("ofertas")
            .addOnCompleteListener { tarea ->
                Log.d("FCM", "Suscripción a ofertas: ${tarea.isSuccessful}")
            }
    }

    private fun precargarCache() {
        val cache = CacheProductos(this)
        Thread {
            try {
                val productos = mutableListOf<Producto>()
                val conectar = ConexionMySQL().conexion()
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
                cache.guardar(productos)
            } catch (e: Exception) {

            }
        }.start()
    }
}