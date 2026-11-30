package com.silkysys.driver.app.tasks.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.app.tasks.taskDetails.TaskStatus
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.cancelReasons.dto.CancelReasonsResponse
import com.silkysys.driver.data.tasks.cancelSubReasons.dto.CancelSubReasonsResponse
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskRequest
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskResponse
import com.silkysys.driver.data.tasks.nearestTasks.dto.NearestTasksResponse
import com.silkysys.driver.data.tasks.sortOrder.dto.SortOrderResponse
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskRequest
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskResponse
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalRequest
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalResponse
import com.silkysys.driver.domain.tasks.cancelReasons.entity.CancelReasonsEntity
import com.silkysys.driver.domain.tasks.cancelReasons.useCase.CancelReasonsUseCase
import com.silkysys.driver.domain.tasks.cancelSubReasons.entity.CancelSubReasonsEntity
import com.silkysys.driver.domain.tasks.cancelSubReasons.useCase.CancelSubReasonsUseCase
import com.silkysys.driver.domain.tasks.cancelTask.entity.CancelTaskEntity
import com.silkysys.driver.domain.tasks.cancelTask.useCase.CancelTaskUseCase
import com.silkysys.driver.domain.tasks.nearestTasks.entity.NearestTasksEntity
import com.silkysys.driver.domain.tasks.nearestTasks.useCase.NearestTasksUseCase
import com.silkysys.driver.domain.tasks.sortOrder.entity.SortOrderEntity
import com.silkysys.driver.domain.tasks.sortOrder.useCases.GetSortedOrderUseCase
import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity
import com.silkysys.driver.domain.tasks.startTask.useCase.StartTaskUseCase
import com.silkysys.driver.domain.tasks.taskArrival.entity.TaskArrivalEntity
import com.silkysys.driver.domain.tasks.taskArrival.useCase.TaskArrivalUseCase
import com.silkysys.driver.domain.tasks.taskDetails.useCase.TaskDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 9/11/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class MapViewModel @Inject constructor(
    private val nearestTasksUseCase: NearestTasksUseCase,
    private val taskDetailsUseCase: TaskDetailsUseCase,
    private val startTaskUseCase: StartTaskUseCase,
    private val arrivalTaskUseCase: TaskArrivalUseCase,
    private val cancelReasonsUseCase: CancelReasonsUseCase,
    private val cancelSubReasonsUseCase: CancelSubReasonsUseCase,
    private val cancelTaskUseCase: CancelTaskUseCase,
    private val getSortedOrderUseCase: GetSortedOrderUseCase
) : ViewModel() {
    // sorted orders
    private val _sortedOrderList = MutableStateFlow<SortOrder>(SortOrder.Init)
    val sortOrderList get() = _sortedOrderList

    fun getSortedOrderList(taskId: Int, lat: Double, lng: Double) {
        viewModelScope.launch {
            getSortedOrderUseCase(taskId, lat, lng).onStart {
                setSortedOrdersLoading(true)
            }.catch { ex ->
                setSortedOrdersLoading(false)
                showSortedOrdersError(ex.message.toString())
            }.collect { result ->
                setSortedOrdersLoading(false)
                when (result) {
                    is BaseResult.Error -> {
                        _sortedOrderList.value= SortOrder.ErrorSortOrder(result.rawResponse)
                    }

                    is BaseResult.Success -> {
                        _sortedOrderList.value = SortOrder.Success(result.data)
                    }
                }
            }
        }
    }

    private fun setSortedOrdersLoading(isLoading: Boolean) {
        _sortedOrderList.value = SortOrder.Loading(isLoading)
    }

    private fun showSortedOrdersError(message: String) {
        _sortedOrderList.value = SortOrder.ShowIssueSortOrders(message)
    }

    // nearest tasks methods
    private val _nearestStatus = MutableStateFlow<NearestStatus>(NearestStatus.Init)
    val nearestStatus: StateFlow<NearestStatus> get() = _nearestStatus
    private fun setNearestLoading(loading: Boolean) {
        _nearestStatus.value = NearestStatus.SetLoading(loading)
    }

    private fun showNearestError(message: String) {
        _nearestStatus.value = NearestStatus.ShowNearestError(message)
    }

    private fun clearGetNearestStatus() {
        _nearestStatus.value = NearestStatus.Init
    }

    // show task status and methods
    private val _taskStatus = MutableStateFlow<TaskStatus>(TaskStatus.Init)
    val taskStatus get() = _taskStatus
    private fun setLoading(loading: Boolean) {
        _taskStatus.value = TaskStatus.SetTaskLoading(loading)
    }

    private fun showError(message: String) {
        _taskStatus.value = TaskStatus.ShowError(message)
    }

    private fun clearTaskStatus() {
        _taskStatus.value = TaskStatus.Init
    }

    // start task status and methods
    private val _startTaskStatus = MutableStateFlow<StartTaskStatus>(StartTaskStatus.Init)
    val startTaskStatus: StateFlow<StartTaskStatus> get() = _startTaskStatus
    private fun setStartLoading(loading: Boolean) {
        _startTaskStatus.value = StartTaskStatus.SetStartTaskLoading(loading)
    }

    private fun showStartTaskError(message: String) {
        _startTaskStatus.value = StartTaskStatus.ShowStartTaskError(message)
    }

    private fun clearStartTaskStatus() {
        _startTaskStatus.value = StartTaskStatus.Init
    }

    // arrival task status and methods
    private val _arrivalStatus = MutableStateFlow<TaskArrivalStatus>(TaskArrivalStatus.Init)
    val arrivalStatus: StateFlow<TaskArrivalStatus> get() = _arrivalStatus
    private fun setArrivalLoading(loading: Boolean) {
        _arrivalStatus.value = TaskArrivalStatus.SetArrivalLoading(loading)
    }

    private fun showArrivalError(message: String) {
        _arrivalStatus.value = TaskArrivalStatus.ShowArrivalError(message)
    }

    private fun clearArrivalTaskStatus() {
        _arrivalStatus.value = TaskArrivalStatus.Init
    }

    // cancel reasons status and methods
    private val _reasonStatus = MutableStateFlow<CancelReasonsStatus>(CancelReasonsStatus.Init)
    val reasonStatus: StateFlow<CancelReasonsStatus> get() = _reasonStatus
    private fun setReasonsLoading(loading: Boolean) {
        _reasonStatus.value = CancelReasonsStatus.SetReasonsLoading(loading)
    }

    private fun showReasonsError(message: String) {
        _reasonStatus.value = CancelReasonsStatus.ShowReasonsError(message)
    }

    // cancel sub-reasons status and methods
    private val _subReasonStatus =
        MutableStateFlow<CancelSubReasonsStatus>(CancelSubReasonsStatus.Init)
    val subReasonStatus: StateFlow<CancelSubReasonsStatus> get() = _subReasonStatus
    private fun setSubReasonsLoading(loading: Boolean) {
        _subReasonStatus.value = CancelSubReasonsStatus.SetSubReasonsLoading(loading)
    }

    private fun showSubReasonsError(message: String) {
        _subReasonStatus.value = CancelSubReasonsStatus.ShowSubReasonsError(message)
    }

    // cancel task status and methods
    private val _cancelStatus = MutableStateFlow<CancelStatus>(CancelStatus.Init)
    val cancelStatus: StateFlow<CancelStatus> get() = _cancelStatus
    private fun setCancelLoading(loading: Boolean) {
        _cancelStatus.value = CancelStatus.SetCancelLoading(loading)
    }

    private fun showCancelError(message: String) {
        _cancelStatus.value = CancelStatus.ShowCancelError(message)
    }

    private fun clearCancelTaskStatus() {
        _cancelStatus.value = CancelStatus.Init
    }

    fun getNearestTasks( lat: Double, lng: Double) {
        viewModelScope.launch {
            nearestTasksUseCase.getNearestTasks(lat, lng)
                .onStart {
                    setNearestLoading(true)
                }.catch { ex ->
                    setNearestLoading(false)
                    showNearestError(ex.message.toString())
                    clearGetNearestStatus()
                }.collect { result ->
                    setNearestLoading(false)
                    when (result) {
                        is BaseResult.Success -> {
                            _nearestStatus.value = NearestStatus.SuccessNearest(result.data)
                            clearGetNearestStatus()
                        }

                        is BaseResult.Error -> {
                            _nearestStatus.value = NearestStatus.ErrorNearest(result.rawResponse)
                            clearGetNearestStatus()
                        }
                    }
                }
        }
    }

    fun cancelTask(taskId: Int, cancelTaskRequest: CancelTaskRequest) {
        viewModelScope.launch {
            cancelTaskUseCase.cancelTask(taskId, cancelTaskRequest).onStart {
                setCancelLoading(true)
            }.catch { ex ->
                setCancelLoading(false)
                showCancelError(ex.message.toString())
                clearCancelTaskStatus()
            }.collect { result ->
                setCancelLoading(false)
                when (result) {
                    is BaseResult.Success -> _cancelStatus.value =
                        CancelStatus.SuccessCancel(result.data)

                    is BaseResult.Error -> {
                        _cancelStatus.value = CancelStatus.ErrorCancel(result.rawResponse)
                        clearCancelTaskStatus()
                    }
                }
            }
        }
    }

    fun getTaskDetails(taskId: Int) {
        viewModelScope.launch {
            taskDetailsUseCase.getTaskDetails(taskId).onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showError(ex.message.toString())
                clearTaskStatus()
            }.collect { result ->
                setLoading(false)
                when (result) {
                    is BaseResult.Success -> {
                        _taskStatus.value = TaskStatus.TskSuccess(result.data)
                        clearTaskStatus()
                    }

                    is BaseResult.Error -> {
                        _taskStatus.value = TaskStatus.TaskError(result.rawResponse)
                        clearTaskStatus()
                    }
                }
            }
        }
    }

    fun startTask(taskId: Int, startTaskRequest: StartTaskRequest) {
        viewModelScope.launch {
            startTaskUseCase.startTask(taskId, startTaskRequest).onStart {
                setStartLoading(true)
            }.catch { ex ->
                setStartLoading(false)
                showStartTaskError(ex.message.toString())
                clearStartTaskStatus()
            }.collect { result ->
                setStartLoading(false)
                when (result) {
                    is BaseResult.Success -> {
                        _startTaskStatus.value = StartTaskStatus.StartSucceeded(result.data)
                        clearStartTaskStatus()
                    }

                    is BaseResult.Error -> {
                        _startTaskStatus.value = StartTaskStatus.StartTaskError(result.rawResponse)
                        clearStartTaskStatus()
                    }
                }
            }
        }
    }

    fun taskArrival(taskId: Int, arrivalTaskRequest: TaskArrivalRequest) {
        viewModelScope.launch {
            arrivalTaskUseCase.taskArrival(taskId, arrivalTaskRequest).onStart {
                setArrivalLoading(true)
            }.catch { ex ->
                setArrivalLoading(false)
                showArrivalError(ex.message.toString())
                clearArrivalTaskStatus()
            }.collect { result ->
                setArrivalLoading(false)
                when (result) {
                    is BaseResult.Success -> {
                        _arrivalStatus.value = TaskArrivalStatus.SuccessArrival(result.data)
                        clearArrivalTaskStatus()
                    }

                    is BaseResult.Error -> {
                        _arrivalStatus.value = TaskArrivalStatus.ErrorArrival(result.rawResponse)
                        clearArrivalTaskStatus()
                    }
                }
            }
        }
    }

    fun getCancelReasons() {
        viewModelScope.launch {
            cancelReasonsUseCase.cancelReasons().onStart {
                setReasonsLoading(true)
            }.catch { ex ->
                setReasonsLoading(false)
                showReasonsError(ex.message.toString())
            }.collect { result ->
                setReasonsLoading(false)
                when (result) {
                    is BaseResult.Success -> _reasonStatus.value =
                        CancelReasonsStatus.SuccessReasons(result.data)

                    is BaseResult.Error -> _reasonStatus.value =
                        CancelReasonsStatus.ErrorReasons(result.rawResponse)
                }
            }
        }
    }

    fun getSubCancelReasons(reasonId: Int) {
        viewModelScope.launch {
            cancelSubReasonsUseCase.cancelSubReasons(reasonId).onStart {
                setSubReasonsLoading(true)
            }.catch { ex ->
                setSubReasonsLoading(false)
                showSubReasonsError(ex.message.toString())
            }.collect { result ->
                setSubReasonsLoading(false)
                when (result) {
                    is BaseResult.Success -> _subReasonStatus.value =
                        CancelSubReasonsStatus.SuccessSubReasons(result.data)

                    is BaseResult.Error -> _subReasonStatus.value =
                        CancelSubReasonsStatus.ErrorSubReasons(result.rawResponse)
                }
            }
        }
    }
}

sealed class NearestStatus {
    object Init : NearestStatus()
    data class SuccessNearest(val nearestTasksEntity: NearestTasksEntity) : NearestStatus()
    data class ErrorNearest(val nearestResponse: WrappedResponse<NearestTasksResponse>) :
        NearestStatus()

    data class ShowNearestError(val message: String) : NearestStatus()
    data class SetLoading(val loading: Boolean) : NearestStatus()
}

sealed class StartTaskStatus {
    object Init : StartTaskStatus()
    data class StartSucceeded(val startTaskEntity: StartTaskEntity) : StartTaskStatus()
    data class StartTaskError(val startTaskResponse: WrappedResponse<StartTaskResponse>) :
        StartTaskStatus()

    data class SetStartTaskLoading(val loading: Boolean) : StartTaskStatus()
    data class ShowStartTaskError(val message: String) : StartTaskStatus()
}

sealed class TaskArrivalStatus {
    object Init : TaskArrivalStatus()
    data class SuccessArrival(val taskArrivalEntity: TaskArrivalEntity) : TaskArrivalStatus()
    data class ErrorArrival(val taskArrivalResponse: WrappedResponse<TaskArrivalResponse>) :
        TaskArrivalStatus()

    data class SetArrivalLoading(val loading: Boolean) : TaskArrivalStatus()
    data class ShowArrivalError(val message: String) : TaskArrivalStatus()
}

sealed class CancelReasonsStatus {
    object Init : CancelReasonsStatus()
    data class SuccessReasons(val cancelReasonsEntity: CancelReasonsEntity) : CancelReasonsStatus()
    data class ErrorReasons(val cancelReasonsResponse: WrappedListResponse<CancelReasonsResponse>) :
        CancelReasonsStatus()

    data class SetReasonsLoading(val loading: Boolean) : CancelReasonsStatus()
    data class ShowReasonsError(val message: String) : CancelReasonsStatus()
}

sealed class CancelSubReasonsStatus {
    object Init : CancelSubReasonsStatus()
    data class SuccessSubReasons(val cancelSubReasonsEntity: CancelSubReasonsEntity) :
        CancelSubReasonsStatus()

    data class ErrorSubReasons(val cancelSubReasonsResponse: WrappedListResponse<CancelSubReasonsResponse>) :
        CancelSubReasonsStatus()

    data class SetSubReasonsLoading(val loading: Boolean) : CancelSubReasonsStatus()
    data class ShowSubReasonsError(val message: String) : CancelSubReasonsStatus()
}

sealed class CancelStatus {
    object Init : CancelStatus()
    data class SuccessCancel(val cancelTaskEntity: CancelTaskEntity) : CancelStatus()
    data class ErrorCancel(val cancelTaskResponse: WrappedResponse<CancelTaskResponse>) :
        CancelStatus()

    data class SetCancelLoading(val loading: Boolean) : CancelStatus()
    data class ShowCancelError(val message: String) : CancelStatus()
}

sealed class SortOrder {
    object Init : SortOrder()
    data class Success(val data: SortOrderEntity) : SortOrder()
    data class Loading(val isLoading: Boolean) : SortOrder()
    data class ShowIssueSortOrders(val message: String) : SortOrder()
    data class ErrorSortOrder(val error: WrappedResponse<SortOrderResponse>) : SortOrder()
}