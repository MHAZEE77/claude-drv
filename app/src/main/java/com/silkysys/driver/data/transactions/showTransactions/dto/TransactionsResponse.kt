package com.silkysys.driver.data.transactions.showTransactions.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 9/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class TransactionsResponse(
        @SerializedName("id")
        val id: Int,
        @SerializedName("transaction_name")
        val transactionName: String,
        @SerializedName("payment_method")
        val paymentMethod: String,
        @SerializedName("cash")
        val cash: String,
        @SerializedName("status")
        val status: String,
        @SerializedName("created_at")
        val createdAt: String
    )