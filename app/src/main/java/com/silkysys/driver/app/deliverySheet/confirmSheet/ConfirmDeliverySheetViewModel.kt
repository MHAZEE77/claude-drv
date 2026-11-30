package com.silkysys.driver.app.deliverySheet.confirmSheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetResponse
import com.silkysys.driver.data.deliverySheet.showOneSheet.dto.ShowSheetResponse
import com.silkysys.driver.domain.deliverySheet.confirmSheet.entity.ConfirmSheetEntity
import com.silkysys.driver.domain.deliverySheet.confirmSheet.useCase.ConfirmSheetUseCase
import com.silkysys.driver.domain.deliverySheet.showOneSheet.entity.ShowSheetEntity
import com.silkysys.driver.domain.deliverySheet.showOneSheet.useCase.ShowSheetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/24/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class ConfirmDeliverySheetViewModel
@Inject constructor(private val showSheetUseCase: ShowSheetUseCase,
                    private val confirmSheetUseCase: ConfirmSheetUseCase
    ): ViewModel(){

    private val _showStatus= MutableStateFlow<ShowSheetStatus>(ShowSheetStatus.Init)
    val showSheetStatus: StateFlow<ShowSheetStatus> get() = _showStatus

    private fun setLoading(loading: Boolean){
        _showStatus.value= ShowSheetStatus.SetLoading(loading)
    }
    private fun showError(message: String){
        _showStatus.value= ShowSheetStatus.ShowErrorMessage(message)
    }

    private val _confirmStatus= MutableStateFlow<ConfirmSheetStatus>(ConfirmSheetStatus.Init)
    val confirmStatus: StateFlow<ConfirmSheetStatus> get() = _confirmStatus
    private fun setConfirmLoading(loading: Boolean){
        _confirmStatus.value = ConfirmSheetStatus.SetConfirmLoading(loading)
    }
    private fun showConfirmError(message: String){
        _confirmStatus.value = ConfirmSheetStatus.ShowErrorConfirm(message)
    }
    private fun clearConfirmStatus(){
        _confirmStatus.value= ConfirmSheetStatus.Init
    }

    fun showSheet(code: String) {
        viewModelScope.launch {
            showSheetUseCase.showSheet(code).onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result ->
                setLoading(false)
                when(result){
                    is BaseResult.Success ->{
                        _showStatus.value= ShowSheetStatus.SuccessShowSheet(result.data)
                        _showStatus.value= ShowSheetStatus.Init
                    }
                    is BaseResult.Error ->{
                        _showStatus.value= ShowSheetStatus.ErrorShowSheet(result.rawResponse)
                        _showStatus.value= ShowSheetStatus.Init
                     }
                }
            }
        }
    }
    fun confirmSheet(code: String, piecesCodes: MutableSet<String>){
        viewModelScope.launch {
            confirmSheetUseCase.confirmSheet(code,piecesCodes).onStart {
                setConfirmLoading(true)
            }.catch {ex->
                setConfirmLoading(false)
                showConfirmError(ex.message.toString())
                clearConfirmStatus()
            }.collect{result->
                setConfirmLoading(false)
                when(result){
                    is BaseResult.Success ->{
                        _confirmStatus.value= ConfirmSheetStatus.SuccessConfirm(result.data)
                        clearConfirmStatus()
                    }
                    is BaseResult.Error -> {
                        _confirmStatus.value= ConfirmSheetStatus.ErrorConfirm(result.rawResponse)
                        clearConfirmStatus()
                    }
                }
            }
        }
    }
}
sealed class ShowSheetStatus{
    object Init: ShowSheetStatus()
    data class SuccessShowSheet(val showSheetEntity: ShowSheetEntity): ShowSheetStatus()
    data class ErrorShowSheet(val response: WrappedResponse<ShowSheetResponse>): ShowSheetStatus()
    data class SetLoading(val loading: Boolean): ShowSheetStatus()
    data class ShowErrorMessage(val message: String): ShowSheetStatus()
}

sealed class ConfirmSheetStatus{
    object Init: ConfirmSheetStatus()
    data class SuccessConfirm(val confirmSheetEntity: ConfirmSheetEntity): ConfirmSheetStatus()
    data class ErrorConfirm(val response: WrappedResponse<ConfirmSheetResponse>): ConfirmSheetStatus()
    data class ShowErrorConfirm(val message: String): ConfirmSheetStatus()
    data class SetConfirmLoading(val loading: Boolean): ConfirmSheetStatus()
}