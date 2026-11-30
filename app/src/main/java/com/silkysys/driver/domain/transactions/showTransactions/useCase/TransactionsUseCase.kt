package com.silkysys.driver.domain.transactions.showTransactions.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.transactions.showTransactions.dto.TransactionsResponse
import com.silkysys.driver.domain.transactions.showTransactions.TransactionsRepo
import com.silkysys.driver.domain.transactions.showTransactions.entity.TransactionsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 10/3/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TransactionsUseCase @Inject constructor(private val transactionsRepo: TransactionsRepo) {
    suspend fun getTransactions(): Flow<BaseResult<TransactionsEntity,WrappedListResponse<TransactionsResponse>>> {
        return transactionsRepo.getTransactions()
    }
}