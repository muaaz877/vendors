package com.cloudextel.cevendors

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter



class DashboardPagerAdapter(
    fa: FragmentActivity,
    private val intent: Intent
) : FragmentStateAdapter(fa) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        val bundle = Bundle().apply {
            putString("supplier_name", intent.getStringExtra("supplier_name"))
            putString("name", intent.getStringExtra("name"))
            putString("pan", intent.getStringExtra("pan"))
            putString("mobile_no", intent.getStringExtra("mobile_no"))
            putString("gstin", intent.getStringExtra("gstin"))
            putString("gst_category", intent.getStringExtra("gst_category"))
            putString("custom_bank_account_number", intent.getStringExtra("custom_bank_account_number"))
            putString("custom_bank_ifsc_code", intent.getStringExtra("custom_bank_ifsc_code"))
            putString("custom_bank_account_details", intent.getStringExtra("custom_bank_account_details"))
            putString("email_id", intent.getStringExtra("email_id"))

        }

        val fragment: Fragment = when (position) {
            0 -> LandlordFragment()
            1 -> SiteFragment()
            2 -> PaymentFragment()
            3 -> SupportFragment()
            else -> Fragment()
        }

        fragment.arguments = bundle
        return fragment
    }
}
