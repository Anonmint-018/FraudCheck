package com.example.fraudcheck

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class FraudHistoryAdapter(
    context: Context,
    private val items: List<FraudHistoryItem>
) : ArrayAdapter<FraudHistoryItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_fraud_history, parent, false)

        val txtValue = view.findViewById<TextView>(R.id.txtValue)
        val txtMessage = view.findViewById<TextView>(R.id.txtMessage)
        val txtResult = view.findViewById<TextView>(R.id.txtResult)
        val txtTime = view.findViewById<TextView>(R.id.txtTime)

        val item = items[position]

        txtValue.text = "From: ${item.value}"
        txtMessage.text = item.message

        txtResult.text = item.result
        txtResult.setTextColor(
            if (item.result == "FRAUD") Color.RED else Color.parseColor("#2E7D32")
        )

        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        txtTime.text = sdf.format(Date(item.timestamp))

        return view
    }
}
