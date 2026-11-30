package com.silkysys.driver.app.reportIssue.submitReport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportRequest
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportResponse
import com.silkysys.driver.domain.reportIssue.submitReport.entity.SubmitReportEntity
import com.silkysys.driver.domain.reportIssue.submitReport.useCase.SubmitReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 6/5/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class SubmitReportViewModel @Inject constructor(private val submitReportUseCase: SubmitReportUseCase): ViewModel() {

    private val _submitStatus = MutableStateFlow<SubmitStatus>(SubmitStatus.Init)
    val submitStatus: StateFlow<SubmitStatus> get() = _submitStatus

    private fun setLoading(loading: Boolean) {
        _submitStatus.value = SubmitStatus.SetLoading(loading)
    }

    private fun showError(message: String) {
        _submitStatus.value = SubmitStatus.ShowError(message)
    }

    fun submitReportWithPicture(issueId: Int, description: String, image: MultipartBody.Part) {
        viewModelScope.launch {
            submitReportUseCase.submitReportWithPicture(issueId, description, image).onStart {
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

    fun submitReportWithoutPicture(issueId: Int, description: String) {
        viewModelScope.launch {
            submitReportUseCase.submitReportWithoutPicture(issueId, description).onStart {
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
    fun clearSubmitStatus(){
        _submitStatus.value= SubmitStatus.Init
    }
}
sealed class SubmitStatus{
    object Init: SubmitStatus()
    data class SuccessSubmit(val submitReportEntity: SubmitReportEntity): SubmitStatus()
    data class ErrorSubmit(val submitReportResponse: WrappedResponse<SubmitReportResponse>): SubmitStatus()
    data class SetLoading(val loading: Boolean): SubmitStatus()
    data class ShowError(val message: String): SubmitStatus()
}