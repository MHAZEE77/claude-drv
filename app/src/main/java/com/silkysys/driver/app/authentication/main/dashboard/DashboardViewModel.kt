package com.silkysys.driver.app.authentication.main.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.dashboard.dto.DashboardResponse
import com.silkysys.driver.data.authentication.driverAvailability.dto.DriverAvailabilityResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.dashboard.entity.DashboardEntity
import com.silkysys.driver.domain.authentication.dashboard.useCase.DashboardUseCase
import com.silkysys.driver.domain.authentication.driverAvailability.entity.DriverAvailabilityEntity
import com.silkysys.driver.domain.authentication.driverAvailability.useCase.DriverAvailabilityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 10/22/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dashboardUseCase: DashboardUseCase,
    private val driverAvailabilityUseCase: DriverAvailabilityUseCase
):ViewModel() {

    private val _dashStatus= MutableStateFlow<DashStatus>(DashStatus.Init)
    val dashStatus: StateFlow<DashStatus> get() = _dashStatus

  private val _availabilityStatus= MutableStateFlow<AvailabilityStatus>(AvailabilityStatus.Init)
    val availabilityStatus: StateFlow<AvailabilityStatus> get() = _availabilityStatus

    private fun setLoading(loading: Boolean){
        _dashStatus.value= DashStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _dashStatus.value=  DashStatus.ShowCrash(message)
    }
    private fun setAvailabilityLoading(loading: Boolean){
        _availabilityStatus.value= AvailabilityStatus.SetAvailableDriverLoading(loading)
    }
    private fun showAvailabilityError(message: String){
        _availabilityStatus.value=  AvailabilityStatus.ShowAvailableDriver(message)
    }
    fun showDashboard(){
        viewModelScope.launch {
            dashboardUseCase.showDashboard().onStart {
                setLoading(true)
            }.catch {ex->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result->
                setLoading(false)
                when(result){
                    is BaseResult.Success -> _dashStatus.value= DashStatus.SuccessShow(result.data)
                    is BaseResult.Error -> _dashStatus.value= DashStatus.ErrorShow(result.rawResponse)
                }
            }
        }
    }
    fun setDriverAvailability(lat: Double, lang: Double){
        viewModelScope.launch {
            driverAvailabilityUseCase.setDriverAvailability(lat,lang).onStart {
                setAvailabilityLoading(true)
            }.catch {ex->
                setAvailabilityLoading(false)
                showAvailabilityError(ex.message.toString())
            }.collect{result->
                setAvailabilityLoading(false)
                when(result){
                    is BaseResult.Success -> _availabilityStatus.value= AvailabilityStatus.SuccessAvailableDriver(result.data)
                    is BaseResult.Error -> _availabilityStatus.value= AvailabilityStatus.ErrorAvailableDriver(result.rawResponse)
                }
            }
        }
    }

}
sealed class DashStatus{
    object Init: DashStatus()
    data class SuccessShow(val dashboardEntity: DashboardEntity): DashStatus()
    data class ErrorShow(val dashboardResponse: WrappedResponse<DashboardResponse>): DashStatus()
    data class ShowCrash(val message: String): DashStatus()
    data class SetLoading(val loading: Boolean): DashStatus()
}

sealed class AvailabilityStatus{
    object Init: AvailabilityStatus()
    data class SuccessAvailableDriver(val driverAvailabilityEntity: DriverAvailabilityEntity): AvailabilityStatus()
    data class ErrorAvailableDriver(val driverAvailabilityResponse: WrappedResponse<DriverAvailabilityResponse>): AvailabilityStatus()
    data class ShowAvailableDriver(val message: String): AvailabilityStatus()
    data class SetAvailableDriverLoading(val loading: Boolean): AvailabilityStatus()
}
