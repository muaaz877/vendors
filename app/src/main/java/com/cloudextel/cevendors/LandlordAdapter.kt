package com.cloudextel.cevendors

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LandlordAdapter(private val items: List<LandlordData>) :
    RecyclerView.Adapter<LandlordAdapter.LandlordViewHolder>() {

    class LandlordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val landlordName: TextView = view.findViewById(R.id.textLandlordName)
        val siteId: TextView = view.findViewById(R.id.textSiteId)
        val startDate: TextView = view.findViewById(R.id.textStartDate)
        val endDate: TextView = view.findViewById(R.id.textEndDate)
        val rent: TextView = view.findViewById(R.id.textRent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LandlordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_landlord_card, parent, false)
        return LandlordViewHolder(view)
    }

    override fun onBindViewHolder(holder: LandlordViewHolder, position: Int) {
        val item = items[position]
        holder.landlordName.text = "Name: ${item.landlord_name}"
        holder.siteId.text = "Site ID: ${item.site_id}"
        holder.startDate.text = "Start: ${item.agreement_start_date}"
        holder.endDate.text = "End: ${item.agreement_end_date}"
        holder.rent.text = "Rent: ₹${item.rent_amount}"
    }

    override fun getItemCount(): Int = items.size
}
