package com.cloudextel.cevendors

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PaymentAdapter(private val list: List<PaymentModel>) :
    RecyclerView.Adapter<PaymentAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val id = view.findViewById<TextView>(R.id.txtPaymentId)
        val date = view.findViewById<TextView>(R.id.txtPaymentDate)
        val party = view.findViewById<TextView>(R.id.txtPaymentParty)
        val amount = view.findViewById<TextView>(R.id.txtPaymentAmount)
        val type = view.findViewById<TextView>(R.id.txtPaymentType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.payment_item, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.id.text = "Payment ID: ${item.paymentId}"
        holder.date.text = "Date: ${item.date}"
        holder.party.text = "Party: ${item.party}"
        holder.amount.text = "₹${item.amount}"
        holder.type.text = item.type
    }

    override fun getItemCount() = list.size
}
