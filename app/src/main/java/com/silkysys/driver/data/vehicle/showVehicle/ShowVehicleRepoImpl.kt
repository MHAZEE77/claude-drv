package com.silkysys.driver.data.vehicle.showVehicle

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.vehicle.showVehicle.dto.ShowVehicleResponse
import com.silkysys.driver.domain.vehicle.showVehicle.ShowVehicleRepo
import com.silkysys.driver.domain.vehicle.showVehicle.entity.ShowVehicleEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 3/31/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ShowVehicleRepoImpl @Inject constructor(private val apiService: ApiService) :ShowVehicleRepo {
    override suspend fun getVehicleDetails(): Flow<BaseResult<ShowVehicleEntity, WrappedResponse<ShowVehicleResponse>>>{
        return flow {
            val response= apiService.getVehicleDetails()
            if (response.isSuccessful){
                val allMeters= ArrayList<ShowVehicleEntity.Meters>()
                val allFuels= ArrayList<ShowVehicleEntity.Fuels>()
                response.body()!!.data!!.allMeters.forEach {
                    allMeters.add(ShowVehicleEntity.Meters(it.id,it.value,it.primaryMeter,it.meterRecorded,it.createdBy,it.timeAgo))
                }
                response.body()!!.data!!.allFuel.forEach {
                    allFuels.add(ShowVehicleEntity.Fuels(
                    it.id,it.vehicleName,it.fuelUnit,it.primaryMeter,it.fuelValueBefore,
                        it.addedFuel,it.mileage,it.price,it.date,it.createdBy,it.timeAgo))
                }
                val vehicleDetails= response.body()!!.data!!.vehicleDetails.let {
                    ShowVehicleEntity.VehicleDetails(it.maker,it.model,it.year
                        ,it.licencePlate,it.startDate,it.endDate,it.handoverDate) }
                val latestMeter= response.body()!!.data?.latestMeter?.let {
                    ShowVehicleEntity.LatestMeter(it.id,it.value,it.primaryMeter
                    ,it.meterRecorded,it.createdBy,it.timeAgo)}
                val latestFuel= response.body()!!.data?.latestFuel?.let {
                    ShowVehicleEntity.LatestFuel(it.id,it.vehicleName,it.fuelUnit
                        ,it.primaryMeter,it.fuelValueBefore,
                        it.addedFuel,it.mileage,it.price,it.date,it.createdBy,it.timeAgo)}
                emit(BaseResult.Success(ShowVehicleEntity(vehicleDetails,latestMeter,allMeters,latestFuel,allFuels)))
            }else{
                 val type= object : TypeToken<WrappedResponse<ShowVehicleResponse>>(){}.type
                val error: WrappedResponse<ShowVehicleResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
                }
            }
        }
}