package com.cloudextel.cevendors

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class LandlordFragment : Fragment() {

    private val apiKey = "c3e19f77fb224e6"
    private val apiSecret = "a83d1df5ea3f984"
    private var txtEmail: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_landlord, container, false)

        val name = activity?.intent?.getStringExtra("name") ?: "N/A"
        val supplierId = activity?.intent?.getStringExtra("supplier_name") ?: "N/A"
        val gstin = activity?.intent?.getStringExtra("gstin") ?: "N/A"
        val pan = activity?.intent?.getStringExtra("pan") ?: "N/A"
        val gstCategory = activity?.intent?.getStringExtra("gst_category") ?: "N/A"
        val accountNumber = activity?.intent?.getStringExtra("custom_bank_account_number") ?: "N/A"
        val ifscCode = activity?.intent?.getStringExtra("custom_bank_ifsc_code") ?: "N/A"
        val bankDetails = activity?.intent?.getStringExtra("custom_bank_account_details") ?: "N/A"
        val mobileNumber = activity?.intent?.getStringExtra("mobile_no") ?: "N/A"

        view.findViewById<TextView>(R.id.txtName).text = name
        view.findViewById<TextView>(R.id.txtSupplierId).text = supplierId
        view.findViewById<TextView>(R.id.txtGSTIN).text = gstin
        view.findViewById<TextView>(R.id.txtPan).text = pan
        view.findViewById<TextView>(R.id.txtGSTCategory).text = gstCategory
        view.findViewById<TextView>(R.id.txtAccountNumber).text = accountNumber
        view.findViewById<TextView>(R.id.txtIFSCCode).text = ifscCode
        view.findViewById<TextView>(R.id.txtBankDetails).text = bankDetails
        view.findViewById<TextView>(R.id.txtMobile).text = mobileNumber
        txtEmail = view.findViewById(R.id.txtEmail)
        txtEmail?.text = "N/A"

        val editEmail = view.findViewById<EditText>(R.id.editEmail)
        val btnUpdate = view.findViewById<Button>(R.id.btnUpdateEmail)

        btnUpdate.setOnClickListener {
            val newEmail = editEmail.text.toString().trim()
            if (newEmail.isNotEmpty()) {
                updateEmailInERP(supplierId, newEmail)
            } else {
                Toast.makeText(requireContext(), "Enter a valid email", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun updateEmailInERP(supplierId: String, email: String) {
        val url = "https://cloudextel-test.frappe.cloud/api/resource/Supplier/$supplierId"

        val payload = JSONObject().apply {
            put("email_id", email)
        }

        val request = object : JsonObjectRequest(Request.Method.PUT, url, payload,
            {
                txtEmail?.text = email
                Toast.makeText(requireContext(), "Email updated successfully", Toast.LENGTH_SHORT).show()
            },
            { error ->
                Toast.makeText(requireContext(), "Failed: ${error.message}", Toast.LENGTH_LONG).show()
            }) {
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
