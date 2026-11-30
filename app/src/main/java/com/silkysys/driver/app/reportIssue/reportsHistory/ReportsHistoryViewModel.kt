package com.silkysys.driver.app.reportIssue.reportsHistory

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.reportIssue.reportsHistory.dto.ReportsHistoryResponse
import com.silkysys.driver.domain.reportIssue.reportsHistory.entity.ReportsHistoryEntity
import com.silkysys.driver.domain.reportIssue.reportsHistory.useCase.ReportsHistoryUseCase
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
class ReportsHistoryViewModel @Inject constructor(private val reportsHistoryUseCase: ReportsHistoryUseCase)
    : ViewModel(){
      private val _reportIssuesList =MutableLiveData<ReportsHistoryEntity>()
    private val _reportsStatus= MutableStateFlow<ReportsStatus>(ReportsStatus.Init)
    val reportsStatus: StateFlow<ReportsStatus> get() = _reportsStatus

    private fun setLoading(loading: Boolean){
        _reportsStatus.value= ReportsStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _reportsStatus.value= ReportsStatus.ShowError(message)
    }
    fun getReportsHistory(){
        viewModelScope.launch {
            reportsHistoryUseCase.getReportsHistory().onStart{
                setLoading(true)
            }.catch {ex->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result->
                setLoading(false)
                when(result){
                    is BaseResult.Success-> _reportsStatus.value= ReportsStatus.SuccessReports(result.data)
                    is BaseResult.Error->   _reportsStatus.value= ReportsStatus.ErrorReports(result.rawResponse)
                }
            }
        }
    }
}
sealed class ReportsStatus{
    object Init: ReportsStatus()
    data class SuccessReports(val reportsHistoryEntity: ReportsHistoryEntity): ReportsStatus()
    data class ErrorReports(val reportsHistoryResponse: WrappedResponse<ReportsHistoryResponse>): ReportsStatus()
    data class ShowError(val message: String): ReportsStatus()
    data class SetLoading(val loading: Boolean): ReportsStatus()
}