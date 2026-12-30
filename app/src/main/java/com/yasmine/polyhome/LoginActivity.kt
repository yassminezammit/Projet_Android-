package com.yasmine.polyhome

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private val mainScope = MainScope()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        mainScope.launch {
            val token = TokenStorage(this@LoginActivity).read()
            if (!token.isNullOrEmpty()) {
                startActivity(Intent(this@LoginActivity, HousesActivity::class.java))
                finish()
            }
        }
    }

    // Ouvre l'écran de création de compte
    fun openRegister(view: View) {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
    fun login(view: View) {
        val login = findViewById<EditText>(R.id.txtLogin).text.toString()
        val password = findViewById<EditText>(R.id.txtPassword).text.toString()

        val data = LoginData(login, password)
        Api().post<LoginData, LoginResponse>("https://polyhome.lesmoulinsdudev.com/api/users/auth", data, ::loginSuccess)
    }

    private fun loginSuccess(responseCode: Int, response: LoginResponse?) {
        runOnUiThread {
            if (responseCode == 200 && response != null) {
                mainScope.launch {
                    TokenStorage(this@LoginActivity).write(response.token)
                    Toast.makeText(this@LoginActivity, "Connexion réussie", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@LoginActivity, HousesActivity::class.java))
                    finish()
                }
            } else if (responseCode == 0) {
                Toast.makeText(this, "Pas de connexion Internet", Toast.LENGTH_SHORT).show()
            } else if (responseCode == 400 || responseCode == 401 || responseCode == 404) {
                Toast.makeText(this, "Identifiant ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Erreur du serveur : " + responseCode, Toast.LENGTH_SHORT).show()
            }
        }
    }
}