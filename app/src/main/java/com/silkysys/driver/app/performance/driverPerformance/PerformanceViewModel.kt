package com.silkysys.driver.app.performance.driverPerformance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.performance.showPerformance.dto.PerformanceResponse
import com.silkysys.driver.domain.performance.showPerformance.entity.PerformanceEntity
import com.silkysys.driver.domain.performance.showPerformance.useCase.PerformanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 10/4/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class PerformanceViewModel @Inject constructor(
    private val performanceUseCase: PerformanceUseCase) :ViewModel() {

        private val _performanceState= MutableStateFlow<PerformanceState>(PerformanceState.Init)
        val performanceState: StateFlow<PerformanceState> get() = _performanceState
        private fun setLoading(loading: Boolean){
            _performanceState.value= PerformanceState.SetLoading(loading)
        }
        private fun showError(message: String){
            _performanceState.value= PerformanceState.ShowPerformanceError(message)
        }
    fun getPerformance(){
        viewModelScope.launch {
            performanceUseCase.getPerformance().onStart {
                setLoading(true)
            }.catch {ex->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result->
                setLoading(false)
                when(result){
                    is  BaseResult.Success -> _performanceState.value =
                        PerformanceState.SuccessPerformance(result.data)
                    is BaseResult.Error -> _performanceState.value =
                        PerformanceState.ErrorPerformance(result.rawResponse)
                }
            }
        }
    }

}
sealed class PerformanceState{
    object Init: PerformanceState()
    data class SuccessPerformance(val performanceEntity: PerformanceEntity): PerformanceState()
    data class ErrorPerformance(val performanceResponse: WrappedResponse<PerformanceResponse>): PerformanceState()
    data class SetLoading(val loading: Boolean): PerformanceState()
    data class ShowPerformanceError(val message: String):PerformanceState()
}