package com.silkysys.driver.app.authentication.sendEmail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailRequest
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.sendEmail.entity.SendEmailEntity
import com.silkysys.driver.domain.authentication.sendEmail.useCase.SendEmailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class SendEmailViewModel @Inject constructor(private val sendEmailUseCase: SendEmailUseCase)
    :ViewModel() {

    private val _sendStatus= MutableStateFlow<SendEmailStatus>(SendEmailStatus.Init)
    val sendStatus: StateFlow<SendEmailStatus> get() = _sendStatus

    private fun setLoading(loading: Boolean){
        _sendStatus.value = SendEmailStatus.SetLoading(loading)
    }

    private fun showError(message: String){
        _sendStatus.value= SendEmailStatus.ShowError(message)
    }
    fun clearStatus(){
        _sendStatus.value = SendEmailStatus.Init
    }
    fun sendEmail(sendEmailRequest: SendEmailRequest){
        viewModelScope.launch {
         sendEmailUseCase.sendEmail(sendEmailRequest).onStart {
             setLoading(true)
         } .catch { ex->
             setLoading(false)
             showError(ex.message.toString())
         }.collect{ result->
             setLoading(false)
             when(result){
                 is BaseResult.Success -> _sendStatus.value = SendEmailStatus.SuccessSend(result.data)
                 is BaseResult.Error -> _sendStatus.value = SendEmailStatus.ErrorSendEmail(result.rawResponse)
                 }
            }
        }
    }
}
sealed class SendEmailStatus{
    object Init: SendEmailStatus()
    data class SuccessSend(val sendEmailEntity: SendEmailEntity): SendEmailStatus()
    data class ErrorSendEmail(val response: WrappedResponse<SendEmailResponse>): SendEmailStatus()
    data class ShowError(val message: String): SendEmailStatus()
    data class SetLoading(val loading: Boolean): SendEmailStatus()
}