package com.cloudextel.cevendors

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class SupplierIdFragment : Fragment() {

    private val apiKey = "34e91c194bdfad7"
    private val apiSecret = "d3de56974b1d955"

    companion object {
        fun newInstance(pan: String): SupplierIdFragment {
            val fragment = SupplierIdFragment()
            val args = Bundle()
            args.putString("pan", pan)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_supplier_id, container, false)
        val pan = arguments?.getString("pan") ?: ""
        val supplierText = view.findViewById<TextView>(R.id.textSupplierId)

        val url = "https://cloudextel-prod.frappe.cloud/api/method/frappe.desk.query_report.run"
        val params = JSONObject().apply {
            put("report_name", "LANDLORD")
            put("filters", JSONObject())
        }

        val headers = mapOf("Authorization" to "token $apiKey:$apiSecret")
        val queue = Volley.newRequestQueue(requireContext())

        val request = object : JsonObjectRequest(Method.POST, url, params,
            { response ->
                val data = response.getJSONArray("result")
                for (i in 1 until data.length()) {
                    val row = data.getJSONArray(i)
                    if (row.getString(8) == pan) {
                        supplierText.text = row.getString(0) // Landlord ID
                        break
                    }
                }
            },
            { error ->
                Toast.makeText(requireContext(), "Error fetching supplier: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> = headers.toMutableMap()
        }

        queue.add(request)
        return view
    }
}
