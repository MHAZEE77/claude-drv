package com.silkysys.driver.app.vehicle.submitFuel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.vehicle.submitFuel.dto.SubmitFuelResponse
import com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer.dto.SubmitOdometerResponse
import com.silkysys.driver.domain.vehicle.submitFuel.entity.SubmitFuelEntity
import com.silkysys.driver.domain.vehicle.submitFuel.useCase.SubmitFuelUseCase
import com.silkysys.driver.domain.vehicle.submitOdometer.entity.SubmitOdometerEntity
import com.silkysys.driver.domain.vehicle.submitOdometer.useCase.SubmitOdometerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 4/1/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class SubmitFuelViewModel @Inject constructor(private val submitFuelUseCase: SubmitFuelUseCase): ViewModel() {

    private val _submitStatus = MutableStateFlow<SubmitStatus>(SubmitStatus.Init)
    val submitStatus: StateFlow<SubmitStatus> get() = _submitStatus

    private fun setLoading(loading: Boolean) {
        _submitStatus.value = SubmitStatus.SetLoading(loading)
    }

    private fun showError(message: String) {
        _submitStatus.value = SubmitStatus.ShowError(message)
    }

    fun submitFuel(date: String,value: Double,mileage: Double,unit: Double,price: Double) {
        viewModelScope.launch {
            submitFuelUseCase.submitFuel(date,value,mileage,unit,price).onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showError(ex.message.toString())
            }.collect { result ->
                setLoading(false)
                when (result) {
                    is BaseResult.Success -> _submitStatus.value =
                        SubmitStatus.SuccessSubmit(result.data)
                    is BaseResult.Error -> _submitStatus.value =
                        SubmitStatus.ErrorSubmit(result.rawResponse)
                }
            }
        }
    }
    fun clearStatus(){
        _submitStatus.value= SubmitStatus.Init
    }

    fun submitFuelWithImage(date: String,value: Double,mileage: Double,unit: Double,price: Double, image: MultipartBody.Part) {
        viewModelScope.launch {
            submitFuelUseCase.submitFuelWithPic(date,value,mileage,unit,price, image).onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showError(ex.message.toString())
            }.collect { result ->
                setLoading(false)
                when (result) {
                    is BaseResult.Success -> _submitStatus.value =
                        SubmitStatus.SuccessSubmit(result.data)
                    is BaseResult.Error -> _submitStatus.value =
                        SubmitStatus.ErrorSubmit(result.rawResponse)
                }
            }
        }
    }
}
sealed class SubmitStatus{
    object Init: SubmitStatus()
    data class SuccessSubmit(val submitFuelEntity: SubmitFuelEntity): SubmitStatus()
    data class ErrorSubmit(val response: WrappedResponse<SubmitFuelResponse>): SubmitStatus()
    data class SetLoading(val loading: Boolean): SubmitStatus()
    data class ShowError(val message: String): SubmitStatus()
}