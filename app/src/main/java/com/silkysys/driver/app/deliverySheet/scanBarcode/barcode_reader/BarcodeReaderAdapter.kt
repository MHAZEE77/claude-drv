package com.silkysys.driver.app.deliverySheet.scanBarcode.barcode_reader

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.silkysys.driver.R
import java.util.*

interface BarcodeReaderAdapterListener {
    fun onBarcodeRemoved(barcode: String)
}

class BarcodeReaderAdapter(val listener: BarcodeReaderAdapterListener): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    val scannedList = ArrayList<String>()

    fun addItem(model: String){
        scannedList.add(model)
        notifyItemInserted(scannedList.lastIndex)
    }

    fun addAll(list: List<String>) {
        clearItems()
        scannedList.addAll(list)
        notifyDataSetChanged()
    }

    private fun clearItems(){
        scannedList.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.barcode_reader_row, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder){
            val item = scannedList[position]
            holder.titleTextView.text = "#$item"
            holder.removeButton.setOnClickListener {
                scannedList.remove(item)
                notifyItemRemoved(position)
                listener.onBarcodeRemoved(item)
            }
        }
    }

    override fun getItemCount(): Int {
        return scannedList.size
    }

    inner class ViewHolder(mView: View) : RecyclerView.ViewHolder(mView) {
        var titleTextView: TextView = mView.findViewById(R.id.title)
        var dateTextView: TextView = mView.findViewById(R.id.date)
        var removeButton: ImageView = mView.findViewById(R.id.removeButton)
    }
}