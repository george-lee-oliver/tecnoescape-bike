package com.example.tecnoescapebike

import android.content.Intent
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import com.example.tecnoescapebike.databinding.ActivityPerfilBinding
import com.facebook.login.LoginManager
import com.google.firebase.auth.FirebaseAuth

class PerfilActivity : BaseActivity() {

    private lateinit var binding: ActivityPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_perfil)
        configurarPantalla(R.id.nav_perfil)

        // Muestra quién ha iniciado sesión
        val usuario = FirebaseAuth.getInstance().currentUser
        binding.usuario = usuario?.displayName ?: usuario?.email ?: ""

        // Abre la pantalla del CRUD
        binding.btnGestionProductos.setOnClickListener {
            startActivity(Intent(this, GestionProductosActivity::class.java))
        }

        // Cierra la sesión (Firebase y Facebook) y vuelve al login
        binding.btnCerrarSesion.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            LoginManager.getInstance().logOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
        }
    }
}