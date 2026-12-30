package com.yasmine.polyhome

import android.os.Bundle
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

private val mainScope = MainScope()
private var houseId = 0

class DevicesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_devices)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        houseId = intent.getIntExtra("houseId", 0)
        loadDevices()
    }
    private fun loadDevices() {
        mainScope.launch {
            val token = TokenStorage(this@DevicesActivity).read()
            Api().get<Devices>("https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices", ::devicesSuccess, token)
        }
    }

    private fun devicesSuccess(responseCode: Int, response: Devices?) {
        runOnUiThread {
            if (responseCode == 200 && response != null) {
                findViewById<ListView>(R.id.lstDevices).adapter = DeviceAdapter(this, response.devices)
            } else {
                Toast.makeText(this, "Erreur du serveur : " + responseCode, Toast.LENGTH_SHORT).show()
            }
        }
    }
}