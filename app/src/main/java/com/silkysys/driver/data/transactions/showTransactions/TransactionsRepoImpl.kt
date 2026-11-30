package com.silkysys.driver.data.transactions.showTransactions

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.transactions.showTransactions.dto.TransactionsResponse
import com.silkysys.driver.domain.transactions.showTransactions.TransactionsRepo
import com.silkysys.driver.domain.transactions.showTransactions.entity.TransactionsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 9/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class TransactionsRepoImpl @Inject constructor(private val apiService: ApiService): TransactionsRepo {
    override suspend fun getTransactions(): Flow<BaseResult<TransactionsEntity,WrappedListResponse<TransactionsResponse>>>{
        return flow{
            val response= apiService.getTransactions()
            if (response.isSuccessful){
                var transactions= ArrayList<TransactionsEntity.Transactions>()
                response.body()?.data?.forEach {
                    transactions.add(
                        TransactionsEntity.Transactions(
                        it.id,it.transactionName,it.paymentMethod,
                        it.cash,it.status,it.createdAt))
                }
                emit(BaseResult.Success(TransactionsEntity(transactions)))
            }else{
                val type = object : TypeToken<WrappedListResponse<TransactionsResponse>>(){}.type
                val error: WrappedListResponse<TransactionsResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                emit(BaseResult.Error(error))
            }
        }
    }
}