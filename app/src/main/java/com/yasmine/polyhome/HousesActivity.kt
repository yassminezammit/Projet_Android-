package com.yasmine.polyhome

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class HousesActivity : AppCompatActivity() {
    private val mainScope = MainScope()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_houses)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        loadHouses()


    }
    private fun loadHouses() {
        mainScope.launch {
            val token = TokenStorage(this@HousesActivity).read()
            Api().get<List<House>>("https://polyhome.lesmoulinsdudev.com/api/houses", ::housesSuccess, token)
        }
    }

    private fun housesSuccess(responseCode: Int, houses: List<House>?) {
        runOnUiThread {
            if (responseCode == 200 && houses != null) {
                findViewById<ListView>(R.id.lstHouses).adapter = HouseAdapter(this, houses)
                findViewById<ListView>(R.id.lstHouses).setOnItemClickListener { _, _, position, _ ->
                    val intent = Intent(this, DevicesActivity::class.java)
                    intent.putExtra("houseId", houses[position].houseId)
                    startActivity(intent)
                }
            } else if (responseCode == 0) {
                Toast.makeText(this, "Pas de connexion Internet", Toast.LENGTH_SHORT).show()
            } else if (responseCode == 403) {
                // Le token n'est plus valable : on revient à la connexion
                Toast.makeText(this, "Reconnectez-vous", Toast.LENGTH_SHORT).show()
                logout(findViewById(R.id.btnLogout))
            } else {
                Toast.makeText(this, "Erreur du serveur : " + responseCode, Toast.LENGTH_SHORT).show()
            }
        }
    }
    fun logout(view: View) {
        mainScope.launch {
            TokenStorage(this@HousesActivity).write("")
            startActivity(Intent(this@HousesActivity, LoginActivity::class.java))
            finish()
        }
    }

}