package com.cloudextel.cevendors
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class PaymentFragment : Fragment() {

    private val apiKey = "34e91c194bdfad7"
    private val apiSecret = "d3de56974b1d955"

    private var supplierName: String? = null
    private lateinit var recyclerView: RecyclerView
    private val paymentList = mutableListOf<PaymentModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_payment, container, false)
        recyclerView = view.findViewById(R.id.recyclerPayments)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        supplierName = arguments?.getString("supplier_name")
        Toast.makeText(requireContext(), "Supplier ID: $supplierName", Toast.LENGTH_LONG).show()

        if (!supplierName.isNullOrEmpty()) {
            fetchPayments(supplierName!!)
        } else {
            Toast.makeText(requireContext(), "Supplier ID not found", Toast.LENGTH_SHORT).show()
        }

        return view
    }

    private fun fetchPayments(supplier: String) {
        val url = "https://cloudextel-prod.frappe.cloud/api/resource/Payment Entry" +
                "?fields=[\"name\",\"posting_date\",\"party\",\"paid_amount\",\"payment_type\"]" +
                "&filters=[[\"party\",\"=\",\"$supplier\"]]&limit_page_length=10"

        val request = object : JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                val dataArray: JSONArray = response.getJSONArray("data")
                paymentList.clear() // ✅ Clear list before adding new items
                for (i in 0 until dataArray.length()) {
                    val obj = dataArray.getJSONObject(i)
                    val payment = PaymentModel(
                        paymentId = obj.getString("name"),
                        date = obj.getString("posting_date"),
                        party = obj.getString("party"),
                        amount = obj.getDouble("paid_amount"),
                        type = obj.getString("payment_type")
                    )
                    paymentList.add(payment)
                }
                recyclerView.adapter = PaymentAdapter(paymentList)
            },
            { error ->
                Toast.makeText(requireContext(), "Failed to load payments: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                return mutableMapOf(
                    "Authorization" to "token $apiKey:$apiSecret",
                    "Content-Type" to "application/json"
                )
            }
        }

        Volley.newRequestQueue(requireContext()).add(request)
    }
}
