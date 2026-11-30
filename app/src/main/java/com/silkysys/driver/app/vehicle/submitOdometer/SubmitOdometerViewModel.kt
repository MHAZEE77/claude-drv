package com.silkysys.driver.app.vehicle.submitOdometer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.vehicle.submitOdometer.submitOdometer.dto.SubmitOdometerResponse
import com.silkysys.driver.domain.vehicle.submitOdometer.entity.SubmitOdometerEntity
import com.silkysys.driver.domain.vehicle.submitOdometer.useCase.SubmitOdometerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/6/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class SubmitOdometerViewModel @Inject constructor(private val submitOdometerUseCase: SubmitOdometerUseCase): ViewModel() {

    private val _submitStatus = MutableStateFlow<SubmitStatus>(SubmitStatus.Init)
    val submitStatus: StateFlow<SubmitStatus> get() = _submitStatus

    private fun setLoading(loading: Boolean) {
        _submitStatus.value = SubmitStatus.SetLoading(loading)
    }

    private fun showError(message: String) {
        _submitStatus.value = SubmitStatus.ShowError(message)
    }

    fun submitOdometer(odometerValue: Double) {
        viewModelScope.launch {
            submitOdometerUseCase.submitOdometer(odometerValue).onStart {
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

    fun submitOdometerWithImage(odometerValue: Double, image: MultipartBody.Part) {
        viewModelScope.launch {
            submitOdometerUseCase.submitOdometerWithPic(odometerValue, image).onStart {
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
        data class SuccessSubmit(val submitOdometerEntity: SubmitOdometerEntity): SubmitStatus()
        data class ErrorSubmit(val response: WrappedResponse<SubmitOdometerResponse>): SubmitStatus()
        data class SetLoading(val loading: Boolean): SubmitStatus()
        data class ShowError(val message: String): SubmitStatus()
    }