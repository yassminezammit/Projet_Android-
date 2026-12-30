package com.yasmine.polyhome

import android.net.Uri
import android.os.Bundle
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DevicesActivity : AppCompatActivity() {
    private val mainScope = MainScope()
    private var houseId = 0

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
                val list = findViewById<ListView>(R.id.lstDevices)
                list.adapter = DeviceAdapter(this, response.devices)
                list.setOnItemClickListener { _, _, position, _ ->
                    showCommands(response.devices[position])
                }
            } else {
                Toast.makeText(this, "Erreur du serveur : " + responseCode, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCommands(device: Device) {
        val commands = device.availableCommands.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(device.id)
            .setItems(commands) { _, position -> sendCommand(device, commands[position]) }
            .show()
    }

    private fun sendCommand(device: Device, command: String) {
        mainScope.launch {
            val token = TokenStorage(this@DevicesActivity).read()
            val url = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/" + Uri.encode(device.id) + "/command"
            Api().post<Command>(url, Command(command), ::commandSuccess, token)
        }
    }

    private fun commandSuccess(responseCode: Int) {
        runOnUiThread {
            if (responseCode == 200) {
                Toast.makeText(this, "Commande envoyée", Toast.LENGTH_SHORT).show()
                mainScope.launch {
                    delay(2000)
                    loadDevices()
                }
            } else {
                Toast.makeText(this, "Erreur du serveur : " + responseCode, Toast.LENGTH_SHORT).show()
            }
        }
    }
}