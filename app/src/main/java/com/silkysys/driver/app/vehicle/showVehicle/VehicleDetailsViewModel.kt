package com.silkysys.driver.app.vehicle.showVehicle

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.app.authentication.main.tasks.GetTasksStatus
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.vehicle.showVehicle.dto.ShowVehicleResponse
import com.silkysys.driver.domain.tasks.taskDetails.useCase.TaskDetailsUseCase
import com.silkysys.driver.domain.vehicle.showVehicle.entity.ShowVehicleEntity
import com.silkysys.driver.domain.vehicle.showVehicle.useCase.ShowVehicleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
 import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 3/31/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class VehicleDetailsViewModel @Inject constructor(private val showVehicleUseCase: ShowVehicleUseCase) :ViewModel(){

    private val  _vehicleStatus= MutableStateFlow<VehicleStatus>(VehicleStatus.Init)
    val vehicleStatus: StateFlow<VehicleStatus> get() = _vehicleStatus

    val vehicleDetails= MutableLiveData<ShowVehicleEntity>()

    private fun setLoading(loading: Boolean){
        _vehicleStatus.value= VehicleStatus.SetLoading(false)
    }
    private fun showError(message: String){
        _vehicleStatus.value= VehicleStatus.ShowVehicleError(message)
    }

    private fun setVehicleDetails(vehicleEntity: ShowVehicleEntity){
        vehicleDetails.value= vehicleEntity
    }
    fun getVehicleDetails(){
        viewModelScope.launch {
            showVehicleUseCase.getVehicleDetails().onStart {
                setLoading(true)
            }.catch {ex->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result->
                setLoading(false)
                when(result){
                    is BaseResult.Success ->{
                        setVehicleDetails(result.data)
                        _vehicleStatus.value= VehicleStatus.SuccessVehicle(result.data)
                    }
                    is BaseResult.Error -> {
                         _vehicleStatus.value= VehicleStatus.ErrorVehicle(result.rawResponse)
                    }
                }
            }
        }
    }

}

sealed class VehicleStatus{
    object Init: VehicleStatus()
    data class SuccessVehicle(val showVehicleEntity: ShowVehicleEntity): VehicleStatus()
    data class ErrorVehicle(val vehicleResponse: WrappedResponse<ShowVehicleResponse>): VehicleStatus()
    data class ShowVehicleError(val message : String): VehicleStatus()
    data class SetLoading(val loading: Boolean): VehicleStatus()
}