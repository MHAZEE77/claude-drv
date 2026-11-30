package com.silkysys.driver.app.transactions.showTransactions.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.silkysys.driver.R
import com.silkysys.driver.domain.transactions.showTransactions.entity.TransactionsEntity

/**
 *
 * Created by: Mahmoud Ibrahim on 10/3/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TransactionsAdapter(private val transactions: ArrayList<TransactionsEntity.Transactions>) : RecyclerView.Adapter<TransactionsAdapter.TransactionsViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionsViewHolder {
        val view= LayoutInflater.from(parent.context).inflate(R.layout.transaction_item,parent,false)
        return TransactionsViewHolder(view)
    }

    override fun getItemCount(): Int {
        return transactions.size
    }

    override fun onBindViewHolder(holder: TransactionsViewHolder, position: Int) {
    holder.transName.text= transactions[position].transactionName
    holder.transMethod.text= transactions[position].paymentMethod
    holder.transAmount.text= transactions[position].cash
    holder.transStatus.text= transactions[position].status
    holder.transDate.text= transactions[position].createdAt

    }
    class TransactionsViewHolder(itemView: View): ViewHolder(itemView){
        val transName: TextView= itemView.findViewById(R.id.tv_transName)
        val transAmount: TextView= itemView.findViewById(R.id.tv_transAmount)
        val transMethod: TextView= itemView.findViewById(R.id.tv_paymentMethod)
        val transDate: TextView= itemView.findViewById(R.id.tv_transDate)
        val transStatus: TextView= itemView.findViewById(R.id.tv_transStatus)
    }

}