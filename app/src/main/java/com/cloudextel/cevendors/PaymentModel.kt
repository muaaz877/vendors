package com.cloudextel.cevendors

data class PaymentModel(
    val paymentId: String,
    val date: String,
    val party: String,
    val amount: Double,
    val type: String
)
