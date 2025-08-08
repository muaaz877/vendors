package com.cloudextel.cevendors

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class SupportFragment : Fragment() {

    private val apiKey = "34e91c194bdfad7"
    private val apiSecret = "d3de56974b1d955"

    private lateinit var subjectInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var statusLayout: LinearLayout

    private var supplierEmail: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_support, container, false)

        subjectInput = view.findViewById(R.id.editSubject)
        descriptionInput = view.findViewById(R.id.editDescription)
        val submitButton = view.findViewById<Button>(R.id.btnSubmit)
        statusLayout = view.findViewById(R.id.ticketStatusLayout)

        supplierEmail = arguments?.getString("email_id") ?: ""

        submitButton.setOnClickListener {
            val subject = subjectInput.text.toString().trim()
            val desc = descriptionInput.text.toString().trim()
            if (subject.isNotEmpty() && desc.isNotEmpty()) {
                createIssue(subject, desc)
            } else {
                Toast.makeText(requireContext(), "Please enter all fields", Toast.LENGTH_SHORT).show()
            }
        }

        fetchSubmittedIssues()

        return view
    }

    private fun createIssue(subject: String, description: String) {
        val url = "https://cloudextel-test.frappe.cloud/api/method/frappe.client.insert"

        val issueData = JSONObject().apply {
            put("doctype", "Issue")
            put("subject", subject)
            put("description", description)
            put("raised_by", supplierEmail)
        }

        val payload = JSONObject().apply {
            put("doc", issueData)
        }

        val request = object : JsonObjectRequest(Method.POST, url, payload,
            {
                Toast.makeText(requireContext(), "Ticket submitted successfully", Toast.LENGTH_SHORT).show()
                subjectInput.text.clear()
                descriptionInput.text.clear()
                fetchSubmittedIssues()
            },
            { error ->
                Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_LONG).show()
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

    private fun fetchSubmittedIssues() {
        statusLayout.removeAllViews()
        val url = "https://cloudextel-prod.frappe.cloud/api/resource/Issue?fields=[\"name\",\"subject\",\"status\"]&filters=[[\"raised_by\",\"=\",\"$supplierEmail\"]]"

        val request = object : JsonObjectRequest(Method.GET, url, null,
            { response ->
                val data = response.optJSONArray("data")
                if (data != null) {
                    for (i in 0 until data.length()) {
                        val issue = data.getJSONObject(i)
                        val issueText = TextView(requireContext()).apply {
                            text = "${issue.getString("subject")} (Status: ${issue.getString("status")})"
                            textSize = 14f
                            setPadding(8, 8, 8, 8)
                        }
                        statusLayout.addView(issueText)
                    }
                }
            },
            { error ->
                Toast.makeText(requireContext(), "Failed to load tickets", Toast.LENGTH_SHORT).show()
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
