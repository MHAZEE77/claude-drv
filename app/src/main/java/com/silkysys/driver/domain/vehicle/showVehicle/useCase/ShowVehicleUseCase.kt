package com.silkysys.driver.domain.vehicle.showVehicle.useCase

import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.transactions.showTransactions.dto.TransactionsResponse
import com.silkysys.driver.data.vehicle.showVehicle.dto.ShowVehicleResponse
import com.silkysys.driver.domain.transactions.showTransactions.entity.TransactionsEntity
import com.silkysys.driver.domain.vehicle.showVehicle.ShowVehicleRepo
import com.silkysys.driver.domain.vehicle.showVehicle.entity.ShowVehicleEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 3/31/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ShowVehicleUseCase @Inject constructor(private val showVehicleRepo: ShowVehicleRepo){
    suspend fun getVehicleDetails(): Flow<BaseResult<ShowVehicleEntity, WrappedResponse<ShowVehicleResponse>>>{
     return showVehicleRepo.getVehicleDetails()
    }
}