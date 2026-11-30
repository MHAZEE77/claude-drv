package com.silkysys.driver.app.authentication.changePassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordRequest
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.changePassword.entity.ChangePasswordEntity
import com.silkysys.driver.domain.authentication.changePassword.useCase.ChangePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/31/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class ChangePasswordViewModel @Inject constructor(private val changePasswordUseCase: ChangePasswordUseCase):ViewModel() {

    private val _changeStatus= MutableStateFlow<ChangeStatus>(ChangeStatus.Init)
    val changeStatus: StateFlow<ChangeStatus> get() = _changeStatus

    private fun setLoading(loading: Boolean){
        _changeStatus.value= ChangeStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _changeStatus.value= ChangeStatus.ShowError(message)
    }
    fun changePassword( changePasswordRequest: ChangePasswordRequest){
        viewModelScope.launch {
            changePasswordUseCase.changePassword(changePasswordRequest).onStart {
                setLoading(true)
            }.catch {ex->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result->
                setLoading(false)
                when(result){
                    is BaseResult.Success -> _changeStatus.value = ChangeStatus.SuccessChange(result.data)
                    is BaseResult.Error -> _changeStatus.value = ChangeStatus.ErrorChange(result.rawResponse)
                }
            }
        }
    }
}
sealed class ChangeStatus{
    object Init: ChangeStatus()
    data class SuccessChange(val changePasswordEntity: ChangePasswordEntity): ChangeStatus()
    data class ErrorChange(val changePasswordResponse: WrappedResponse<ChangePasswordResponse>): ChangeStatus()
    data class SetLoading(val loading: Boolean): ChangeStatus()
    data class ShowError(val message: String): ChangeStatus()
}