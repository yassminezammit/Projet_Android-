package com.yasmine.polyhome

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat



class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun register(view: View) {
        val login = findViewById<EditText>(R.id.txtLogin).text.toString()
        val password = findViewById<EditText>(R.id.txtPassword).text.toString()

        val data = RegisterData(login, password)
        Api().post<RegisterData>("https://polyhome.lesmoulinsdudev.com/api/users/register", data, ::registerSuccess)
    }

    private fun registerSuccess(responseCode: Int) {
        if (responseCode == 200) {
            showMessage("Compte créé")
            finish()
        } else if (responseCode == 409) {
            showMessage("Cet identifiant est déjà utilisé")
        } else if (responseCode == 0) {
            showMessage("Pas de connexion Internet")
        } else {
            showMessage("Erreur du serveur : $responseCode")
        }
    }

    // Affiche un petit message en bas de l'écran
    private fun showMessage(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

}