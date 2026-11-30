package com.silkysys.driver.app.reportIssue.reportTypes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.reportIssue.reportTypes.dto.ReportTypesResponse
import com.silkysys.driver.domain.reportIssue.reportTypes.entity.ReportTypesEntity
import com.silkysys.driver.domain.reportIssue.reportTypes.useCase.ReportTypesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class ReportTypesViewModel @Inject constructor(private val reportTypesUseCase: ReportTypesUseCase): ViewModel() {

    private val _reportStatus = MutableStateFlow<ReportTypesStatus>(ReportTypesStatus.Init)
    val reportStatus: StateFlow<ReportTypesStatus> get() = _reportStatus

    private fun setLoading(loading: Boolean){
        _reportStatus.value = ReportTypesStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _reportStatus.value = ReportTypesStatus.ShowError(message)
    }
    fun getReportTypes(){
       viewModelScope.launch {
           reportTypesUseCase.getReportTypes().onStart {
               setLoading(true)
           }.catch {ex->
               setLoading(false)
                showError(ex.message.toString())
           }.collect{ result->
               setLoading(false)
               when(result){
                   is BaseResult.Success-> _reportStatus.value = ReportTypesStatus.SuccessReportTypes(result.data)
                   is BaseResult.Error-> _reportStatus.value = ReportTypesStatus.ErrorReportTypes(result.rawResponse)
               }
           }
       }
    }
}
sealed class ReportTypesStatus{
    object Init: ReportTypesStatus()
    data class SuccessReportTypes(val reportTypesEntity: ReportTypesEntity): ReportTypesStatus()
    data class ErrorReportTypes(val reportTypesResponse: WrappedListResponse<ReportTypesResponse>): ReportTypesStatus()
    data class ShowError(val message: String): ReportTypesStatus()
    data class SetLoading(val loading: Boolean): ReportTypesStatus()
}