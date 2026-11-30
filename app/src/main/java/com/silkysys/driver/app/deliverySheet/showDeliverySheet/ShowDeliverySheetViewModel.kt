package com.silkysys.driver.app.deliverySheet.showDeliverySheet

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetRequest
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetResponse
import com.silkysys.driver.data.deliverySheet.showDeliverySheet.dto.GetDeliverySheetResponse
import com.silkysys.driver.domain.deliverySheet.assignSheet.entity.AssignSheetEntity
import com.silkysys.driver.domain.deliverySheet.assignSheet.useCase.AssignSheetUseCase
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.entity.ShowDeliverySheetEntity
import com.silkysys.driver.domain.deliverySheet.showDeliverySheet.useCase.ShowDeliverySheetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/18/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class ShowDeliverySheetViewModel @Inject constructor(
    private val deliverySheetUseCase: ShowDeliverySheetUseCase,
    private val assignSheetUseCase: AssignSheetUseCase
    ) :ViewModel() {

    // status for show sheet
    private var _showDelivery= MutableStateFlow<ShowDeliveryStatus>(ShowDeliveryStatus.Init)
    val showDelivery: StateFlow<ShowDeliveryStatus> get() = _showDelivery
    // status for assign sheet
    private val _assingSheetStatus = MutableStateFlow<AssignSheetStatus>(AssignSheetStatus.Init)
    val assingSheetStatus : StateFlow<AssignSheetStatus> get() = _assingSheetStatus
    // live data to observe sheet updates
    val deliverySheet = MutableLiveData<ShowDeliverySheetEntity>()
    private fun setDeliverySheet(showDeliverySheetEntity: ShowDeliverySheetEntity) {
        deliverySheet.value = showDeliverySheetEntity
    }
    // loading and show crash message for showing
    private fun setLoading(loading: Boolean){
        _showDelivery.value= ShowDeliveryStatus.SetLoading(loading)
    }
    private fun showMessage(message: String){
        _showDelivery.value= ShowDeliveryStatus.ShowError(message)
    }
    // loading and show crash message for assigning
    private fun setAssignLoading(loading: Boolean){
        _assingSheetStatus.value= AssignSheetStatus.SetLoading(loading)
    }
    private fun showAssignMessage(message: String){
        _assingSheetStatus.value= AssignSheetStatus.ShowAssignError(message)
    }

    // show delivery sheet method
    fun showDeliverySheet() {
        viewModelScope.launch {
            deliverySheetUseCase.getDeliverySheet().onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showMessage(ex.message.toString())
            }.collect {result->
                setLoading(false)
                when(result){
                    is BaseResult.Success-> {
                        setDeliverySheet(result.data)
                        _showDelivery.value= ShowDeliveryStatus.SuccessShow(result.data.canAccept!!)
                    }
                    is BaseResult.Error-> {
                        _showDelivery.value= ShowDeliveryStatus.ErrorShow(result.rawResponse)
                    }
                }
            }
        }
    }
    // assign delivery sheet method
    fun assignDeliverySheet(assignSheetRequest: AssignSheetRequest){
        viewModelScope.launch {
            assignSheetUseCase.assignSheet(assignSheetRequest).onStart {
                setAssignLoading(true)
            }.catch {ex->
                setAssignLoading(false)
                showAssignMessage(ex.message.toString())
            }.collect{result->
                setAssignLoading(false)
                when(result){
                    is BaseResult.Success ->{
                        _assingSheetStatus.value= AssignSheetStatus.SuccessAssign(result.data)
                        _assingSheetStatus.value= AssignSheetStatus.Init
                    }
                    is BaseResult.Error ->{
                        _assingSheetStatus.value= AssignSheetStatus.ErrorAssign(result.rawResponse)
                        _assingSheetStatus.value= AssignSheetStatus.Init
                    }
                }
            }
        }
    }
}
sealed class ShowDeliveryStatus{
    object Init:ShowDeliveryStatus()
    data class SuccessShow(val canAccept: Int): ShowDeliveryStatus()
    data class ErrorShow(val showDeliverySheetResponse: WrappedResponse<GetDeliverySheetResponse>): ShowDeliveryStatus()
    data class SetLoading(val loading: Boolean): ShowDeliveryStatus()
    data class ShowError(val message: String): ShowDeliveryStatus()
}
sealed class AssignSheetStatus{
    object Init: AssignSheetStatus()
    data class SuccessAssign(val assignSheetEntity: AssignSheetEntity): AssignSheetStatus()
    data class ErrorAssign(val result: WrappedResponse<AssignSheetResponse>): AssignSheetStatus()
    data class ShowAssignError(val message: String): AssignSheetStatus()
    data class SetLoading(val loading: Boolean): AssignSheetStatus()
}