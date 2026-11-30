package com.silkysys.driver.domain.transactions.showTransactions

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.transactions.showTransactions.dto.TransactionsResponse
import com.silkysys.driver.domain.transactions.showTransactions.entity.TransactionsEntity
import kotlinx.coroutines.flow.Flow

/**
 *
 * Created by: Mahmoud Ibrahim on 9/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
interface TransactionsRepo {
    suspend fun getTransactions(): Flow<BaseResult<TransactionsEntity,WrappedListResponse<TransactionsResponse>>>
}