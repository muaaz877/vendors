package com.cloudextel.cevendors

import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class SiteFragment : Fragment() {

    private lateinit var cardContainer: LinearLayout
    private val apiKey = "c3e19f77fb224e6"
    private val apiSecret = "a83d1df5ea3f984"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_site, container, false)
        cardContainer = view.findViewById(R.id.cardContainer)

        val pan = activity?.intent?.getStringExtra("pan") ?: ""
        Log.d("ACTUAL_PAN", pan)

        if (pan.isNotEmpty()) {
            fetchLandlordDetails(pan)
        } else {
            cardContainer.addView(createTextView("PAN not found."))
        }

        return view
    }

    private fun fetchLandlordDetails(pan: String) {
        val queue = Volley.newRequestQueue(requireContext())

        val filterJson = "{\"custom_pan\":\"$pan\"}"
        val url =
            "https://cloudextel-test.frappe.cloud/api/method/frappe.desk.query_report.run" +
                    "?report_name=LANDLORD&filters=$filterJson"

        val request = object : JsonObjectRequest(Request.Method.GET, url, null,
            { response ->
                try {
                    val message = response.optJSONObject("message")
                    val resultArray = message?.optJSONArray("result")

                    if (resultArray != null && resultArray.length() > 0) {
                        var matchFound = false

                        for (i in 0 until resultArray.length()) {
                            val landlord = resultArray.getJSONObject(i)
                            val serverPan = landlord.optString("custom_pan", "").trim()

                            Log.d("PAN_DEBUG", "Checking: '$serverPan' == '${pan.trim()}'")

                            if (serverPan.equals(pan.trim(), ignoreCase = true)) {
                                matchFound = true
                                val card = createCard(
                                    landlord.optString("landlord_name", "N/A"),
                                    landlord.optString("parent", "N/A"), // Site ID
                                    landlord.optString("custom_agreement_start_date", "N/A"),
                                    landlord.optString("custom_agreement_end_date", "N/A"),
                                    landlord.optString("rent_amount", "N/A"),
                                    landlord.optString("custom_status", "N/A")
                                )
                                cardContainer.addView(card)
                            }
                        }

                        if (!matchFound) {
                            cardContainer.addView(createTextView("No matching landlord PAN found."))
                        }
                    } else {
                        cardContainer.addView(createTextView("No data found in landlord report."))
                    }

                } catch (e: Exception) {
                    cardContainer.addView(createTextView("Error parsing data."))
                    Log.e("LANDLORD_PARSE", "Exception", e)
                }
            },
            { error ->
                cardContainer.addView(createTextView("API Error: ${error.message}"))
                Log.e("LANDLORD_API", "Error", error)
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

    private fun createCard(
        name: String,
        siteId: String,
        start: String,
        end: String,
        rent: String,
        status: String
    ): CardView {
        val context = requireContext()
        val card = CardView(context).apply {
            radius = 24f
            setContentPadding(32, 32, 32, 32)
            cardElevation = 8f
            useCompatPadding = true
            layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 24
            }
        }

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        val fields = listOf(
            "Landlord: $name",
            "Site ID: $siteId",
            "Agreement Start: $start",
            "Agreement End: $end",
            "Rent: ₹$rent",
            "Status: $status"
        )

        fields.forEach {
            val tv = TextView(context).apply {
                text = it
                textSize = 16f
                setTextColor(ContextCompat.getColor(context, android.R.color.black))
                setPadding(0, 8, 0, 8)
                if (it.startsWith("Landlord") || it.startsWith("Site ID")) {
                    setTypeface(null, Typeface.BOLD)
                }
            }
            layout.addView(tv)
        }

        card.addView(layout)
        return card
    }

    private fun createTextView(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 16f
            setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
            setPadding(16, 16, 16, 16)
        }
    }
}
