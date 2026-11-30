package com.silkysys.driver.app.authentication.createNewPassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordRequest
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.createNewPassword.entity.CreateNewPasswordEntity
import com.silkysys.driver.domain.authentication.createNewPassword.useCase.CreateNewPasswordUseCase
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
class CreateNewPasswordViewModel @Inject constructor(
    private val createNewPasswordUseCase: CreateNewPasswordUseCase) : ViewModel(){

        private val _createStatus= MutableStateFlow<CreateStatus>(CreateStatus.Init)
        val createStatus: StateFlow<CreateStatus> get() = _createStatus

    private fun setLoading(loading: Boolean){
        _createStatus.value= CreateStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _createStatus.value= CreateStatus.ShowError(message)
    }
    fun clearStatus(){
        _createStatus.value = CreateStatus.Init
    }
    fun createNewPassword(createNewPasswordRequest: CreateNewPasswordRequest) {
        viewModelScope.launch {
            createNewPasswordUseCase.createNewPassword(createNewPasswordRequest).onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showError(ex.message.toString())
                }.collect {result->
                setLoading(false)
                when(result){
                    is BaseResult.Success -> _createStatus.value= CreateStatus.SuccessCreate(result.data)
                    is BaseResult.Error -> _createStatus.value= CreateStatus.ErrorCreate(result.rawResponse)
                    }
                }
            }
        }
    }

sealed class CreateStatus{
    object Init: CreateStatus()
    data class SuccessCreate(val createNewPasswordEntity: CreateNewPasswordEntity): CreateStatus()
    data class ErrorCreate(val createNewPasswordResponse: WrappedResponse<CreateNewPasswordResponse>): CreateStatus()
    data class ShowError(val message: String): CreateStatus()
    data class SetLoading(val loading: Boolean): CreateStatus()
}