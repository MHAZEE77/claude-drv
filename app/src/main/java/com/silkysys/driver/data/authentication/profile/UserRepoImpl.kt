package com.silkysys.driver.data.authentication.profile

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.authentication.profile.dto.UserResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.profile.UserRepo
import com.silkysys.driver.domain.authentication.profile.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

class UserRepoImpl @Inject constructor(private val apiService: ApiService) : UserRepo{
    override suspend fun getUser(): Flow<BaseResult<UserEntity, WrappedResponse<UserResponse>>> {
        return flow {
            val response= apiService.getUser()
            if (response.isSuccessful){
                val data= response.body()!!.data!!
                val vehicle= data.vehicle?.let {
                   UserEntity.Vehicle(it.model,it.maker,
                       it.licensePlate,it.startDate,
                       it.endDate,it.handoverDate
                   )
                }
                val userEntity= UserEntity(
                    data.id,data.name,data.firstName,data.lastName,
                    data.image,data.email,data.phone,data.countryCode,data.address,data.username,data.image,
                    vehicle)
                emit(BaseResult.Success(userEntity))
            }else{
                val type= object :TypeToken<WrappedResponse<UserResponse>>(){}.type
                val error: WrappedResponse<UserResponse> =
                Gson().fromJson(response.errorBody()!!.charStream(),type)
                error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}