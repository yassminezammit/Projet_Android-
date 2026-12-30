package com.yasmine.polyhome

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class HouseAdapter(private val context: Context, private val houses: List<House>) : BaseAdapter() {

    override fun getCount(): Int = houses.size

    override fun getItem(position: Int): Any = houses[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_house, parent, false)
        val house = houses[position]
        val text = if (house.owner) "Ma maison n° " else "Maison partagée n° "
        view.findViewById<TextView>(R.id.lblHouse).text = text + house.houseId
        return view
    }
}