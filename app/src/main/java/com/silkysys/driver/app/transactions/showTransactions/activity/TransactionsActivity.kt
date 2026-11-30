package com.silkysys.driver.app.transactions.showTransactions.activity

import android.app.ProgressDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.transactions.showTransactions.TransactionStatus
import com.silkysys.driver.app.transactions.showTransactions.TransactionsViewModel
import com.silkysys.driver.app.transactions.showTransactions.adapter.TransactionsAdapter
import com.silkysys.driver.app.utility.BaseActivityWithSideMenu
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.databinding.ActivityTransactionsBinding
import com.silkysys.driver.domain.transactions.showTransactions.entity.TransactionsEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class TransactionsActivity : BaseActivityWithSideMenu() {
    private lateinit var binding: ActivityTransactionsBinding
    private lateinit var progressDialog: ProgressDialog
    private val transactionsViewModel: TransactionsViewModel by viewModels()
    override fun setToolBarSetting() {
        baseTitle.text=getString(R.string.transactions)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityTransactionsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog= Constants.getProgressDialog(this)
        transactionsViewModel.getTransactions()
        observeTransactions()
    }

    private fun observeTransactions() {
        transactionsViewModel.transactionStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach {result-> handleTransactions(result)}
            .launchIn(lifecycleScope)
    }

    private fun handleTransactions(result: TransactionStatus) {
        when(result){
            is TransactionStatus.Init -> Unit
            is TransactionStatus.SuccessTransactions -> handleSuccessTransactions(result.successTransactions)
            is TransactionStatus.ErrorTransactions -> showErrorAlert(result.transactionsResponse.message)
            is TransactionStatus.SetTransactionsLoading -> setLoading(result.loading)
            is TransactionStatus.ShowTransactionError -> {
                Log.i("error in Transactions", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleSuccessTransactions(successTransactions: TransactionsEntity) {
        if (successTransactions.transactions.isNotEmpty()) {
            binding.transactionsEmptyContainer.visibility = View.GONE
            val adapter = TransactionsAdapter(successTransactions.transactions)
            binding.rvTransactions.layoutManager = LinearLayoutManager(this)
            binding.rvTransactions.adapter = adapter
        }else{
            binding.transactionsEmptyContainer.visibility = View.VISIBLE
        }
    }

    private fun  setLoading(loading: Boolean){
        if(loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }
    override fun onResume() {
        super.onResume()
        Constants.unCheckedMenuItems(navigationView)
        navigationView.menu.getItem(0).subMenu?.getItem(3)?.isChecked = true
    }
}