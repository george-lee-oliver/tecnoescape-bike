package com.example.tecnoescapebike

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityContactoBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class ContactoActivity : BaseActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityContactoBinding
    private val nombreTienda = "TecnoescapeBike"
    private val direccion = "Av. San Juan Bosco, 14, 30310 Cartagena, Murcia"
    private val telefono = "+34 600 000 000"
    private val correo = "info@tecnoescapebike.example"
    private val ubicacion = LatLng(37.636905593087654, -1.008751667829383)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_contacto)
        configurarPantalla(R.id.nav_inicio)

        binding.direccion = "Dirección: $direccion"
        binding.telefono = "Teléfono: $telefono"
        binding.correo = "Correo: $correo"

        // Abre la aplicación de teléfono con el número escrito
        binding.btnLlamar.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono"))
            startActivity(intent)
        }

        // Abre la aplicación de correo con el destinatario puesto
        binding.btnEscribir.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$correo"))
            startActivity(intent)
        }

        // Pide el mapa; cuando esté listo se llama a onMapReady
        val fragmentoMapa = supportFragmentManager
            .findFragmentById(R.id.mapa) as SupportMapFragment
        fragmentoMapa.getMapAsync(this)
    }

    // Se ejecuta cuando el mapa de Google está listo
    override fun onMapReady(mapa: GoogleMap) {
        mapa.addMarker(MarkerOptions().position(ubicacion).title(nombreTienda))
        mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacion, 15f))
    }
}