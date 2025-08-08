package com.cloudextel.cevendors

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import java.net.URLEncoder

class LoginActivity : AppCompatActivity() {
    private val apiKey = "34e91c194bdfad7"
    private val apiSecret = "d3de56974b1d955"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val editMobile = findViewById<EditText>(R.id.editMobile)
        val editPan = findViewById<EditText>(R.id.editPan)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val mobile = editMobile.text.toString().trim()
            val pan = editPan.text.toString().trim()

            if (mobile.isEmpty() || pan.isEmpty()) {
                Toast.makeText(this, "Enter both Mobile and PAN", Toast.LENGTH_SHORT).show()
            } else {
                validateLogin(mobile, pan)
            }
        }
    }

    private fun validateLogin(mobile: String, pan: String) {
        val queue = Volley.newRequestQueue(this)

        val encodedFilters = URLEncoder.encode(
            "[[\"mobile_no\",\"=\",\"$mobile\"]]", "UTF-8"
        )

        val encodedFields = URLEncoder.encode(
            "[\"name\",\"supplier_name\",\"custom_bank_account_number\",\"custom_bank_ifsc_code\",\"pan\",\"mobile_no\",\"gstin\",\"custom_bank_account_details\",\"gst_category\",\"email_id\"]",
            "UTF-8"
        )

        val url = "https://cloudextel-prod.frappe.cloud/api/resource/Supplier?filters=$encodedFilters&fields=$encodedFields"

        val request = object : JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                val dataArray = response.optJSONArray("data")
                if (dataArray != null && dataArray.length() > 0) {
                    val supplier = dataArray.getJSONObject(0)

                    val codeName = supplier.optString("name", "N/A")
                    val name = supplier.optString("supplier_name", "N/A")
                    val account = supplier.optString("custom_bank_account_number", "N/A")
                    val ifsc = supplier.optString("custom_bank_ifsc_code", "N/A")
                    val gstin = supplier.optString("gstin", "N/A")
                    val bankDetails = supplier.optString("custom_bank_account_details", "N/A")
                    val gstCategory = supplier.optString("gst_category", "N/A")
                    val email = supplier.optString("email_id", "N/A")

                    val intent = Intent(this, MainActivity::class.java).apply {
                        putExtra("supplier_name", codeName)
                        putExtra("name", name)
                        putExtra("custom_bank_account_number", account)
                        putExtra("custom_bank_ifsc_code", ifsc)
                        putExtra("pan", pan)
                        putExtra("gstin", gstin)
                        putExtra("custom_bank_account_details", bankDetails)
                        putExtra("gst_category", gstCategory)
                        putExtra("mobile_no", mobile)
                        putExtra("email_id", email)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Login failed: No match found", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                val errorMsg = error.networkResponse?.let {
                    "Status Code: ${it.statusCode}, Data: ${String(it.data)}"
                } ?: "Unknown error"
                Toast.makeText(this, "API Error: $errorMsg", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                return mutableMapOf(
                    "Authorization" to "token $apiKey:$apiSecret",
                    "Content-Type" to "application/json"
                )
            }
        }

        queue.add(request)
    }
}
