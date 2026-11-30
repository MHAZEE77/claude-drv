package com.silkysys.driver.app.authentication.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.profile.dto.UserResponse
import com.silkysys.driver.data.authentication.updatePicture.dto.UpdatePictureResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.profile.entity.UserEntity
import com.silkysys.driver.domain.authentication.profile.useCase.UserUseCase
import com.silkysys.driver.domain.authentication.updatePicture.entity.UpdatePictureEntity
import com.silkysys.driver.domain.authentication.updatePicture.useCase.UpdatePictureUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/30/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userUseCase: UserUseCase,
    private val updatePictureUSeCase: UpdatePictureUseCase
    ):ViewModel(){

    private val _userStatus= MutableStateFlow<UserStatus>(UserStatus.Init)
    val userStatus: StateFlow<UserStatus> get() = _userStatus

    private val _updatePicStatus= MutableStateFlow<UpdatePicStatus>(UpdatePicStatus.Init)
    val updatePicStatus: StateFlow<UpdatePicStatus> get() = _updatePicStatus

    private fun setLoading(loading: Boolean){
    _userStatus.value= UserStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _userStatus.value= UserStatus.ShowError(message)
    }
    fun getUser(){
        viewModelScope.launch {
            userUseCase.getUser()
                .onStart {
                    setLoading(true)
                }.catch { ex ->
                    setLoading(false)
                    showError(ex.message.toString())
                }.collect {result->
                    setLoading(false)
                    when(result){
                        is BaseResult.Success -> _userStatus.value= UserStatus.SuccessUser(result.data)
                        is BaseResult.Error -> _userStatus.value= UserStatus.ErrorUser(result.rawResponse)
                 }
            }
        }
    }
    fun updatePicture(image: MultipartBody.Part){
        viewModelScope.launch {
            updatePictureUSeCase.updatePicture(image)
                .onStart {
                    setLoading(true)
                }.catch { ex ->
                    setLoading(false)
                    showError(ex.message.toString())
                }.collect {result->
                    setLoading(false)
                    when(result){
                        is BaseResult.Success -> _updatePicStatus.value= UpdatePicStatus.SuccessUpdate(result.data)
                        is BaseResult.Error -> _updatePicStatus.value= UpdatePicStatus.ErrorUpdate(result.rawResponse)
                    }
                }
        }
    }
    fun clearStatus(){
        _userStatus.value=UserStatus.Init
    }
}
sealed class UserStatus{
    object Init: UserStatus()
    data class SuccessUser(val userEntity: UserEntity): UserStatus()
    data class ErrorUser(val userResponse: WrappedResponse<UserResponse>):UserStatus()
    data class SetLoading(val loading: Boolean):UserStatus()
    data class ShowError(val message: String):UserStatus()
}


sealed class UpdatePicStatus{
    object Init: UpdatePicStatus()
    data class SuccessUpdate(val updatePictureEntity: UpdatePictureEntity): UpdatePicStatus()
    data class ErrorUpdate(val updatePictureResponse: WrappedResponse<UpdatePictureResponse>):UpdatePicStatus()
    data class SetLoading(val loading: Boolean):UpdatePicStatus()
    data class ShowError(val message: String):UpdatePicStatus()
}
