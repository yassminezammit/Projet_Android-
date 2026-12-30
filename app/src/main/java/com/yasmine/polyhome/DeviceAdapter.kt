package com.yasmine.polyhome

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class DeviceAdapter(private val context: Context, private val devices: List<Device>) : BaseAdapter() {

    override fun getCount(): Int = devices.size

    override fun getItem(position: Int): Any = devices[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_device, parent, false)
        val device = devices[position]
        view.findViewById<TextView>(R.id.lblDeviceName).text = getName(device)
        view.findViewById<TextView>(R.id.lblDeviceState).text = getState(device)
        return view
    }

    private fun getName(device: Device): String {
        return when (device.type) {
            "light" -> "Lumière : " + device.id
            "rolling shutter" -> "Volet : " + device.id
            "garage door" -> "Garage : " + device.id
            else -> device.id
        }
    }

    private fun getState(device: Device): String {
        if (device.type == "light") {
            return if (device.power == 1.0) "Allumée" else "Éteinte"
        }
        return if (device.opening == 0.0) "Fermé" else "Ouvert"
    }
}