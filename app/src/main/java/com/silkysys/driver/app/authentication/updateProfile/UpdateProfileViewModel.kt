package com.silkysys.driver.app.authentication.updateProfile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileRequest
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.updateProfile.entity.UpdateProfileEntity
import com.silkysys.driver.domain.authentication.updateProfile.useCase.UpdateProfileUseCase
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
 * Created by: Mahmoud Ibrahim on 6/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class UpdateProfileViewModel @Inject constructor(private val updateProfileUseCase: UpdateProfileUseCase): ViewModel(){
    private val _updateStatus= MutableStateFlow<UpdateStatus>(UpdateStatus.Init)
    val updateStatus: StateFlow<UpdateStatus> get() = _updateStatus

    private fun setLoading(loading: Boolean){
        _updateStatus.value = UpdateStatus.SetLoading(loading)
    }

    private fun showError(message: String){
        _updateStatus.value = UpdateStatus.ShowError(message)
    }

    fun updateProfile(updateProfileRequest: UpdateProfileRequest){
      viewModelScope.launch {
        updateProfileUseCase.updateProfile(updateProfileRequest).onStart {
            setLoading(true)
        }.catch {ex->
            setLoading(false)
            showError(ex.message.toString())
        }.collect{result->
            setLoading(false)
            when(result){
                is BaseResult.Success -> _updateStatus.value= UpdateStatus.SuccessUpdate(result.data)
                is BaseResult.Error -> _updateStatus.value= UpdateStatus.ErrorUpdate(result.rawResponse)
            }
        }
      }
    }
}
sealed class UpdateStatus{
    object Init: UpdateStatus()
    data class SuccessUpdate(val updateProfileEntity: UpdateProfileEntity): UpdateStatus()
    data class ErrorUpdate(val updateProfileResponse: WrappedResponse<UpdateProfileResponse>): UpdateStatus()
    data class ShowError(val message: String): UpdateStatus()
    data class SetLoading( val loading: Boolean): UpdateStatus()
}