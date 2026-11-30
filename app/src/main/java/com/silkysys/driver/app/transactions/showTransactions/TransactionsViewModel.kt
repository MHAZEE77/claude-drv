package com.silkysys.driver.app.transactions.showTransactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.transactions.showTransactions.dto.TransactionsResponse
import com.silkysys.driver.domain.transactions.showTransactions.entity.TransactionsEntity
import com.silkysys.driver.domain.transactions.showTransactions.useCase.TransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 9/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class TransactionsViewModel @Inject constructor(private val transactionsUseCase: TransactionsUseCase)
    :ViewModel() {
        private val _transactionStatus= MutableStateFlow<TransactionStatus>(TransactionStatus.Init)
        val transactionStatus: StateFlow<TransactionStatus> get() = _transactionStatus

    private fun setLoading(loading: Boolean){
        _transactionStatus.value= TransactionStatus.SetTransactionsLoading(loading)
    }
    private fun showTransactionError(message: String){
        _transactionStatus.value= TransactionStatus.ShowTransactionError(message)
    }
    fun getTransactions(){
        viewModelScope.launch {
            transactionsUseCase.getTransactions().onStart {
                setLoading(true)
            }.catch {ex->
                setLoading(false)
                showTransactionError(ex.message.toString())
            }.collect{ result->
                setLoading(false)
                when(result){
                    is BaseResult.Success -> _transactionStatus.value = TransactionStatus.SuccessTransactions(result.data)
                    is BaseResult.Error -> _transactionStatus.value= TransactionStatus.ErrorTransactions(result.rawResponse)
                }
            }
        }
    }
}
sealed class TransactionStatus{
    object Init: TransactionStatus()
    data class SuccessTransactions(val successTransactions: TransactionsEntity): TransactionStatus()
    data class ErrorTransactions(val transactionsResponse: WrappedListResponse<TransactionsResponse>): TransactionStatus()
    data class ShowTransactionError(val message: String): TransactionStatus()
    data class SetTransactionsLoading(val loading: Boolean): TransactionStatus()
}