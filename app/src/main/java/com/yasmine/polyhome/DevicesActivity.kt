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
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner

class DevicesActivity : AppCompatActivity() {
    private val mainScope = MainScope()
    private var houseId = 0
    private var devices: List<Device> = emptyList()
    private var errorShown = false
    private val typeNames = listOf("Tous", "Lumières", "Volets", "Garage")
    private val types = listOf("", "light", "rolling shutter", "garage door")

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
        initSpinner()
    }

    // Recharge la liste à chaque retour sur l'écran
    override fun onResume() {
        super.onResume()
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
                devices = response.devices
                showDevices()
            } else if (responseCode == 0) {
                Toast.makeText(this, "Pas de connexion Internet", Toast.LENGTH_SHORT).show()
            } else if (responseCode == 500) {
                Toast.makeText(this, "Ouvrez la maison dans un navigateur", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Erreur du serveur : " + responseCode, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initSpinner() {
        val spinner = findViewById<Spinner>(R.id.spnType)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, typeNames)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                showDevices()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }

    private fun showDevices() {
        val type = types[findViewById<Spinner>(R.id.spnType).selectedItemPosition]
        val filtered = devices.filter { type == "" || it.type == type }
        val list = findViewById<ListView>(R.id.lstDevices)
        list.adapter = DeviceAdapter(this, filtered)
        list.setOnItemClickListener { _, _, position, _ ->
            showCommands(filtered[position])
        }
    }

    private fun showCommands(device: Device) {
        val commands = device.availableCommands
        val names = commands.map { getCommandName(it) }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(device.id)
            .setItems(names) { _, position -> sendCommand(device, commands[position]) }
            .show()
    }

    private fun getCommandName(command: String): String {
        return when (command) {
            "OPEN" -> "Ouvrir"
            "CLOSE" -> "Fermer"
            "STOP" -> "Arrêter"
            "TURN ON" -> "Allumer"
            "TURN OFF" -> "Éteindre"
            else -> command
        }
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
            } else if (responseCode == 0) {
                Toast.makeText(this, "Pas de connexion Internet", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Erreur du serveur : " + responseCode, Toast.LENGTH_SHORT).show()
            }
        }
    }
    fun showAllCommands(view: View) {
        val names = arrayOf("Tout ouvrir", "Tout fermer", "Tout allumer", "Tout éteindre")
        val commands = listOf("OPEN", "CLOSE", "TURN ON", "TURN OFF")
        AlertDialog.Builder(this)
            .setTitle("Tout piloter")
            .setItems(names) { _, position -> sendToAll(commands[position]) }
            .show()
    }

    private fun sendToAll(command: String) {
        errorShown = false
        mainScope.launch {
            val token = TokenStorage(this@DevicesActivity).read()
            for (device in devices) {
                if (device.availableCommands.contains(command)) {
                    val url = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/" + Uri.encode(device.id) + "/command"
                    Api().post<Command>(url, Command(command), ::allSuccess, token)
                }
            }
            delay(3000)
            loadDevices()
        }
    }

    private fun allSuccess(responseCode: Int) {
        runOnUiThread {
            // Un seul message, même si plusieurs commandes échouent
            if (responseCode != 200 && !errorShown) {
                errorShown = true
                Toast.makeText(this, "Certaines commandes ont échoué", Toast.LENGTH_SHORT).show()
            }
        }
    }
}