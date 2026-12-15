package com.example.tecnoescapebike

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.tecnoescapebike.databinding.ActivityLoginBinding
import com.facebook.AccessToken
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    private val callbackManager = CallbackManager.Factory.create()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // Lo que pasa cuando Facebook termina
        LoginManager.getInstance().registerCallback(
            callbackManager,
            object : FacebookCallback<LoginResult> {
                override fun onSuccess(result: LoginResult) {
                    entrarEnFirebaseConFacebook(result.accessToken)
                }

                override fun onCancel() {
                    Toast.makeText(this@LoginActivity, "Has cancelado el acceso", Toast.LENGTH_SHORT).show()
                }

                override fun onError(error: FacebookException) {
                    Toast.makeText(this@LoginActivity, "Error Facebook: ${error.message}", Toast.LENGTH_LONG).show()
                }
            }
        )

        binding.btnLogin.setOnClickListener {
            iniciarSesion()
        }

        binding.btnRegistro.setOnClickListener {
            crearCuenta()
        }

        binding.btnGoogle.setOnClickListener {
            iniciarConGoogle()
        }

        binding.btnFacebook.setOnClickListener {
            iniciarConFacebook()
        }
    }

    private fun iniciarSesion() {
        val email = binding.etEmail.text.toString()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Hay algun campo en blanco", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    irAPrincipal()
                } else {
                    Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun crearCuenta() {
        val email = binding.etEmail.text.toString()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Hay algun campo en blanco", Toast.LENGTH_SHORT).show()
            return
        }
        else if (password.length < 6) {
            Toast.makeText(this, "La contraseña tiene que tener minimo 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    irAPrincipal()
                } else {
                    Toast.makeText(this, "No se pudo crear la cuenta", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Login con Google
    private fun iniciarConGoogle() {
        val gestor = CredentialManager.create(this)
        val opcion = GetSignInWithGoogleOption.Builder(
            getString(R.string.default_web_client_id)
        ).build()
        val peticion = GetCredentialRequest.Builder()
            .addCredentialOption(opcion)
            .build()

        lifecycleScope.launch {
            try {
                val resultado = gestor.getCredential(this@LoginActivity, peticion)
                val cuentaGoogle = GoogleIdTokenCredential.createFrom(resultado.credential.data)
                entrarEnFirebaseConGoogle(cuentaGoogle.idToken)
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Error Google: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun entrarEnFirebaseConGoogle(idToken: String) {
        val credencial = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credencial)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    irAPrincipal()
                } else {
                    Toast.makeText(this, "No se pudo entrar con Google", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Login con Facebook
    private fun iniciarConFacebook() {
        LoginManager.getInstance().logInWithReadPermissions(
            this,
            callbackManager,
            listOf("public_profile")
        )
    }

    private fun entrarEnFirebaseConFacebook(token: AccessToken) {
        val credencial = FacebookAuthProvider.getCredential(token.token)
        auth.signInWithCredential(credencial)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    irAPrincipal()
                } else {
                    Toast.makeText(this, "No se pudo entrar con Facebook", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun irAPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}