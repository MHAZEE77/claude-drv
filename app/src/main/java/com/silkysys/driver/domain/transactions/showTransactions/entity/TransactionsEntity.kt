package com.silkysys.driver.domain.transactions.showTransactions.entity

import com.google.gson.annotations.SerializedName

/**
 *
 * Created by: Mahmoud Ibrahim on 10/3/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
data class TransactionsEntity(
    val transactions: ArrayList<Transactions>
    ){
        data class Transactions(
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
}