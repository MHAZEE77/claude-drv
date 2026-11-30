package com.silkysys.driver.app.authentication.signIn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.authentication.signIn.dto.SignInRequest
import com.silkysys.driver.data.authentication.signIn.dto.SignInResponse
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.domain.authentication.signIn.entity.LogoutEntity
import com.silkysys.driver.domain.authentication.signIn.entity.LogoutResponse
import com.silkysys.driver.domain.authentication.signIn.entity.SignInEntity
import com.silkysys.driver.domain.authentication.signIn.useCase.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/24/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class SignInViewModel @Inject constructor(private val signInUseCase: SignInUseCase) : ViewModel() {


    private val _signInStatus = MutableStateFlow<SignInStatus>(SignInStatus.Init)
    val signInStatus: StateFlow<SignInStatus> get() = _signInStatus

    private val _logoutStatus = MutableStateFlow<LogoutStatus>(LogoutStatus.Init)
    val logoutStatus: StateFlow<LogoutStatus> get() = _logoutStatus

    private fun setLoading(loading: Boolean) {
        _signInStatus.value = SignInStatus.SetLoading(loading)
    }

    private fun showError(message: String) {
        _signInStatus.value = SignInStatus.ShowError(message)
    }

    fun signIn(signInRequest: SignInRequest) {
        viewModelScope.launch {
            signInUseCase.signIn(signInRequest).onStart {
                setLoading(true)
            }.catch { exc ->
                setLoading(false)
                showError(exc.message.toString())
            }.collect { baseResult ->
                setLoading(false)
                when (baseResult) {
                    is BaseResult.Success ->
                        _signInStatus.value = SignInStatus.SuccessSignIn(baseResult.data)

                    is BaseResult.Error ->
                        _signInStatus.value = SignInStatus.ErrorSignIn(baseResult.rawResponse)
                }
            }
        }
    }

    private fun setLogoutLoading(loading: Boolean) {
        _logoutStatus.value = LogoutStatus.SetLoading(loading)
    }

    private fun showLogoutError(message: String) {
        _logoutStatus.value = LogoutStatus.ShowError(message)
    }

    fun logout() {
        viewModelScope.launch {
            signInUseCase.logout()
                .onStart { setLogoutLoading(true) }
                .catch { exc ->
                    setLogoutLoading(false)
                    showLogoutError(exc.message.toString())
                }
                .collect { baseResult ->
                    setLogoutLoading(false)
                    when (baseResult) {
                        is BaseResult.Success ->
                            _logoutStatus.value = LogoutStatus.SuccessLogout(baseResult.data)

                        is BaseResult.Error ->
                            _logoutStatus.value = LogoutStatus.ErrorLogout(baseResult.rawResponse)
                    }
                }
        }
    }

    fun resetLogoutStatus() {
        _logoutStatus.value = LogoutStatus.Init
    }

}

sealed class SignInStatus {
    object Init : SignInStatus()
    data class SuccessSignIn(val signInEntity: SignInEntity) : SignInStatus()
    data class ErrorSignIn(val signInResponse: WrappedResponse<SignInResponse>) : SignInStatus()
    data class SetLoading(val loading: Boolean) : SignInStatus()
    data class ShowError(val message: String) : SignInStatus()
}


sealed class LogoutStatus {
    object Init : LogoutStatus()
    data class SuccessLogout(val logoutEntity: LogoutEntity) : LogoutStatus()
    data class ErrorLogout(val logoutResponse: WrappedResponse<LogoutResponse>) : LogoutStatus()
    data class SetLoading(val loading: Boolean) : LogoutStatus()
    data class ShowError(val message: String) : LogoutStatus()
}
