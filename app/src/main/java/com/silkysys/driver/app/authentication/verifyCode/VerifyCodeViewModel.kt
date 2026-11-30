package com.silkysys.driver.app.authentication.verifyCode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeRequest
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.verifyCode.entity.VerifyCodeEntity
import com.silkysys.driver.domain.authentication.verifyCode.useCase.VerifyCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class VerifyCodeViewModel @Inject constructor(private val verifyCodeUseCase: VerifyCodeUseCase): ViewModel(){
    private val _verifyStatus= MutableStateFlow<VerifyStatus>(VerifyStatus.Init)
    val verifyStatus: StateFlow<VerifyStatus> get() = _verifyStatus

    private fun setLoading(loading: Boolean){
        _verifyStatus.value = VerifyStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _verifyStatus.value = VerifyStatus.ShowError(message)
    }
    fun clearStatus(){
        _verifyStatus.value= VerifyStatus.Init
    }
    fun verifyCode(verifyCodeRequest: VerifyCodeRequest){
        viewModelScope.launch {
            verifyCodeUseCase.verifyCode(verifyCodeRequest).onStart {
                setLoading(true)
            }.catch { ex->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result->
                setLoading(false)
                when(result){
                    is BaseResult.Success -> _verifyStatus.value = VerifyStatus.SuccessVerify(result.data)
                    is BaseResult.Error -> _verifyStatus.value = VerifyStatus.ErrorVerify(result.rawResponse)
                }
            }
        }
    }
}
sealed class VerifyStatus{
    object Init: VerifyStatus()
    data class SuccessVerify(val verifyCodeEntity: VerifyCodeEntity): VerifyStatus()
    data class ErrorVerify(val verifyCodeResponse: WrappedResponse<VerifyCodeResponse>): VerifyStatus()
    data class ShowError(val message: String): VerifyStatus()
    data class SetLoading(val loading : Boolean): VerifyStatus()
}