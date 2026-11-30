package com.silkysys.driver.app.tasks.scanPackages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderRequest
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderResponse
import com.silkysys.driver.data.tasks.getOrderDetails.dto.GetOrderDetailsResponse
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageRequest
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageResponse
import com.silkysys.driver.data.tasks.timeline.dto.TimelineResponse
import com.silkysys.driver.data.tasks.timeline.request.TimelineRequestBody
import com.silkysys.driver.domain.tasks.confirmOrder.entity.ConfirmOrderEntity
import com.silkysys.driver.domain.tasks.confirmOrder.useCase.ConfirmOrderUseCase
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import com.silkysys.driver.domain.tasks.getOrderDetails.useCase.GetOrderDetailsUseCase
import com.silkysys.driver.domain.tasks.scanPackage.entity.ScanPackageEntity
import com.silkysys.driver.domain.tasks.scanPackage.useCase.ScanPackageUseCase
import com.silkysys.driver.domain.tasks.timeline.entity.TimelineEntity
import com.silkysys.driver.domain.tasks.timeline.useCase.GetTimelineUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 5/13/2024
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class ScanPackagesViewModel @Inject constructor(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val scanPackageUseCase: ScanPackageUseCase,
    private val confirmOrderUseCase: ConfirmOrderUseCase,
    private val getTimelineUseCase: GetTimelineUseCase
) : ViewModel() {
    private val _timeLineStatus = MutableStateFlow<TimelineState>(TimelineState.Init)
    val timeLineStatus get() = _timeLineStatus


    private val _detailsStatus = MutableStateFlow<OrderDetails>(OrderDetails.Init)
    val detailsStatus get() = _detailsStatus
    private val _scanStatus = MutableStateFlow<ScanPackage>(ScanPackage.Init)
    val scanStatus get() = _scanStatus
    private val _confirmStatus = MutableStateFlow<ConfirmOrder>(ConfirmOrder.Init)
    val confirmStatus get() = _confirmStatus
    private fun clearScanStatus() {
        _scanStatus.value = ScanPackage.Init
    }

    private fun setTimelineLoading(isLoading: Boolean){
        _timeLineStatus.value = TimelineState.SetLoadingTimeline(isLoading)
    }

    private fun setLoading(loading: Boolean) {
        _detailsStatus.value = OrderDetails.SetLoading(loading)
    }

    private fun setScanLoading(loading: Boolean) {
        _scanStatus.value = ScanPackage.SetLoading(loading)
    }

    private fun setConfirmLoading(loading: Boolean) {
        _confirmStatus.value = ConfirmOrder.SetLoading(loading)
    }

    private fun showGetDetailsError(message: String) {
        _detailsStatus.value = OrderDetails.ShowIssueOrderDetails(message)
    }

    private fun showScanError(message: String) {
        _scanStatus.value = ScanPackage.ShowIssueScanPackage(message)
    }

    private fun showConfirmError(message: String) {
        _confirmStatus.value = ConfirmOrder.ShowIssueConfirmOrder(message)
    }

    fun getTimeline(taskId: Int){
        viewModelScope.launch {
            getTimelineUseCase.invoke(taskId).onStart {
                setTimelineLoading(true)
            }.catch {ex->
                setTimelineLoading(false)
                _timeLineStatus.value = TimelineState.ShowIssueGetTimeline(ex.message.toString())
            }.collect{result->
                setTimelineLoading(false)
                when(result){
                    is BaseResult.Error -> {
                        _timeLineStatus.value= TimelineState.ErrorGetTimeline(result.rawResponse)
                    }
                    is BaseResult.Success -> {
                        _timeLineStatus.value= TimelineState.SuccessGetTimeline(result.data)
                    }
                }
            }
        }
    }

    fun getOrderDetails(taskId: Int, lat: Double, lng: Double) {
        viewModelScope.launch {
            getOrderDetailsUseCase.getOrderDetails(taskId, lat, lng).onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showGetDetailsError(ex.message.toString())
            }.collect { result ->
                setLoading(false)
                when (result) {
                    is BaseResult.Success ->
                        _detailsStatus.value = OrderDetails.SuccessOrderDetails(result.data)

                    is BaseResult.Error ->
                        _detailsStatus.value = OrderDetails.ErrorOrderDetails(result.rawResponse)
                }

            }
        }
    }

    fun scanPackage(scanPackageRequest: ScanPackageRequest) {
        viewModelScope.launch {
            scanPackageUseCase.scanPackage(scanPackageRequest).onStart {
                setScanLoading(true)
            }.catch { ex ->
                setScanLoading(false)
                showScanError(ex.message.toString())
                clearScanStatus()
            }.collect { result ->
                setScanLoading(false)
                when (result) {
                    is BaseResult.Success -> {
                        _scanStatus.value = ScanPackage.SuccessScanPackage(result.data)
                        clearScanStatus()
                    }

                    is BaseResult.Error -> {
                        _scanStatus.value = ScanPackage.ErrorScanPackage(result.rawResponse)
                        clearScanStatus()
                    }
                }

            }
        }
    }

    fun confirmOrder(confirmOrder: ConfirmOrderRequest) {
        viewModelScope.launch {
            confirmOrderUseCase.confirmOrder(confirmOrder).onStart {
                setConfirmLoading(true)
            }.catch { ex ->
                setConfirmLoading(false)
                showConfirmError(ex.message.toString())
            }.collect { result ->
                setConfirmLoading(false)
                when (result) {
                    is BaseResult.Success ->
                        _confirmStatus.value = ConfirmOrder.SuccessConfirmOrder(result.data)

                    is BaseResult.Error ->
                        _confirmStatus.value = ConfirmOrder.ErrorConfirmOrder(result.rawResponse)
                }

            }
        }
    }
}

sealed class OrderDetails {
    object Init : OrderDetails()
    data class SuccessOrderDetails(val getOrderDetailsEntity: GetOrderDetailsEntity) :
        OrderDetails()

    data class ErrorOrderDetails(val error: WrappedResponse<GetOrderDetailsResponse>) :
        OrderDetails()

    data class ShowIssueOrderDetails(val message: String) : OrderDetails()
    data class SetLoading(val loading: Boolean) : OrderDetails()
}

sealed class ScanPackage {
    object Init : ScanPackage()
    data class SuccessScanPackage(val scanPackageEntity: ScanPackageEntity) : ScanPackage()
    data class ErrorScanPackage(val error: WrappedResponse<ScanPackageResponse>) : ScanPackage()
    data class ShowIssueScanPackage(val message: String) : ScanPackage()
    data class SetLoading(val loading: Boolean) : ScanPackage()
}

sealed class ConfirmOrder {
    object Init : ConfirmOrder()
    data class SuccessConfirmOrder(val scanPackageEntity: ConfirmOrderEntity) : ConfirmOrder()
    data class ErrorConfirmOrder(val error: WrappedResponse<ConfirmOrderResponse>) : ConfirmOrder()
    data class ShowIssueConfirmOrder(val message: String) : ConfirmOrder()
    data class SetLoading(val loading: Boolean) : ConfirmOrder()
}

sealed class TimelineState {
    object Init : TimelineState()
    data class SuccessGetTimeline(val response: TimelineEntity) : TimelineState()
    data class ErrorGetTimeline(val error: WrappedListResponse<TimelineResponse>) : TimelineState()
    data class ShowIssueGetTimeline(val message: String) : TimelineState()
    data class SetLoadingTimeline(val isLoading: Boolean) : TimelineState()

}