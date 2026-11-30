package com.silkysys.driver.app.tasks.collectMoney

import androidx.lifecycle.*
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.collectItems.dto.CollectItemsResponse
import com.silkysys.driver.data.tasks.collectItems.request.CollectItemsRequest
import com.silkysys.driver.data.tasks.completeOption.dto.CompleteOptionsResponse
import com.silkysys.driver.data.tasks.completeStatus.dto.CompleteStatusResponse
import com.silkysys.driver.data.tasks.completeTask.dto.CompleteTaskResponse
import com.silkysys.driver.data.tasks.exceptions.dto.ExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.dto.PostExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.request.ExceptionReasonsRequest
import com.silkysys.driver.data.tasks.getOrderDetails.dto.GetOrderDetailsResponse
import com.silkysys.driver.data.tasks.pod.dto.PodResponse
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskRequest
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskResponse
import com.silkysys.driver.domain.tasks.collectItems.entity.CollectItemsEntity
import com.silkysys.driver.domain.tasks.collectItems.useCase.CollectItemsUseCase
import com.silkysys.driver.domain.tasks.completeOptions.entity.CompleteOptionsEntity
import com.silkysys.driver.domain.tasks.completeOptions.useCase.CompleteOptionsUseCase
import com.silkysys.driver.domain.tasks.completeStatus.entity.CompleteStatusEntity
import com.silkysys.driver.domain.tasks.completeStatus.useCase.CompleteStatusUseCase
import com.silkysys.driver.domain.tasks.completeTask.entity.CompleteTaskEntity
import com.silkysys.driver.domain.tasks.completeTask.useCase.CompleteTaskUseCase
import com.silkysys.driver.domain.tasks.exceptions.entity.ExceptionReasonsEntity
import com.silkysys.driver.domain.tasks.exceptions.entity.PostExceptionReasonsEntity
import com.silkysys.driver.domain.tasks.exceptions.useCase.GetExceptionReasonsUseCase
import com.silkysys.driver.domain.tasks.exceptions.useCase.PostExceptionReasonUseCase
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import com.silkysys.driver.domain.tasks.getOrderDetails.useCase.GetOrderDetailsUseCase
import com.silkysys.driver.domain.tasks.pod.entity.PodEntity
import com.silkysys.driver.domain.tasks.pod.entity.CollectMoneyEntity
import com.silkysys.driver.domain.tasks.pod.entity.SelectedPodEntity
import com.silkysys.driver.domain.tasks.pod.useCase.PodUseCase
import com.silkysys.driver.domain.tasks.rateTask.entity.RateTaskEntity
import com.silkysys.driver.domain.tasks.rateTask.useCase.RateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/21/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class CompleteTaskViewModel @Inject constructor(
    private val podUseCase: PodUseCase,
    private val completeStatusUseCase: CompleteStatusUseCase,
    private val completeOptionsUseCase: CompleteOptionsUseCase,
    private val rateTaskUseCase: RateTaskUseCase,
    private val completeTaskUseCase: CompleteTaskUseCase,
    private val collectItemsUseCase: CollectItemsUseCase,
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val getExceptionReasonsUseCase: GetExceptionReasonsUseCase,
    private val postExceptionReasonUseCase: PostExceptionReasonUseCase
) : ViewModel() {

    // collect money in Collect Screen
    private val _collectItemsMoney = MutableStateFlow<CollectItems>(CollectItems.Init)
    val collectItemsMoney get() = _collectItemsMoney
    private fun setLoading(isLoading: Boolean) {
        _collectItemsMoney.value = CollectItems.SetLoading(isLoading)
    }

    private fun showError(errorMessage: String) {
        _collectItemsMoney.value = CollectItems.ShowIssuePostCollectItems(errorMessage)
    }

    fun postCollectItems(request: CollectItemsRequest) {
        viewModelScope.launch {
            collectItemsUseCase.collectItems(request).onStart {
                setLoading(true)
            }.catch { ex ->
                setLoading(false)
                showError(ex.message.toString())
            }.collect { result ->
                setLoading(false)
                when (result) {
                    is BaseResult.Success ->
                        _collectItemsMoney.value = CollectItems.Success(result.data)

                    is BaseResult.Error ->
                        _collectItemsMoney.value =
                            CollectItems.ErrorPostCollectItems(result.rawResponse)
                }

            }
        }
    }

    // Get Exception Reasons
    private val _exceptionReasons =
        MutableStateFlow<ExceptionReason>(ExceptionReason.ExceptionReasonsInit)
    val exceptionReasons get() = _exceptionReasons

    private fun setExceptionReasonsLoading(isLoading: Boolean) {
        _exceptionReasons.value = ExceptionReason.ExceptionReasonsLoading(isLoading)
    }

    private fun showExceptionReasonsError(message: String) {
        _exceptionReasons.value = ExceptionReason.ShowIssueExceptionReasons(message)
    }

    fun getExceptionReasons(status: String) {
        viewModelScope.launch {
            getExceptionReasonsUseCase(status).onStart {
                setExceptionReasonsLoading(true)
            }.catch {
                setExceptionReasonsLoading(false)
                showExceptionReasonsError(it.message.toString())
            }.collect { result ->
                setExceptionReasonsLoading(false)
                when (result) {
                    is BaseResult.Error -> {
                        _exceptionReasons.value =
                            ExceptionReason.ErrorExceptionReasons(result.rawResponse)
                    }

                    is BaseResult.Success -> {
                        _exceptionReasons.value =
                            ExceptionReason.SuccessExceptionReasons(result.data)
                    }
                }
            }
        }
    }

    // Post Exception Reason
    private val _postExceptionReason =
        MutableStateFlow<PostExceptionReason>(PostExceptionReason.PostExceptionReasonsInit)
    val postExceptionReason get() = _postExceptionReason
    private fun setPostExceptionLoading(isLoading: Boolean) {
        _postExceptionReason.value = PostExceptionReason.PostExceptionReasonsSetLoading(isLoading)
    }

    private fun showErrorPostException(message: String) {
        _postExceptionReason.value = PostExceptionReason.ShowIssuePostExceptionReasons(message)
    }

    fun postExceptionReason(request: ExceptionReasonsRequest) {
        viewModelScope.launch {
            postExceptionReasonUseCase.invoke(request).onStart {
                setPostExceptionLoading(true)
            }.catch {
                setPostExceptionLoading(false)
                showErrorPostException(it.message.toString())
            }.collect {
                when (it) {
                    is BaseResult.Error -> {
                        _postExceptionReason.value =
                            PostExceptionReason.ErrorPostExceptionReasons(it.rawResponse)
                    }
                    is BaseResult.Success -> {
                        _postExceptionReason.value =
                            PostExceptionReason.PostSuccessExceptionReasons(it.data)
                    }
                }
            }
        }
    }

    // getOrder Detail
    private val _detailsStatus = MutableStateFlow<OrderDetails>(OrderDetails.Init)
    val detailsStatus get() = _detailsStatus
    private fun setLoadingOrderDetails(loading: Boolean) {
        _detailsStatus.value = OrderDetails.SetLoading(loading)
    }

    private fun showErrorOrderDetails(message: String) {
        _detailsStatus.value = OrderDetails.ShowIssueOrderDetails(message)
    }

    fun getOrderDetails(taskId: Int,lat: Double,lng: Double) {
        viewModelScope.launch {
            getOrderDetailsUseCase.getOrderDetails(taskId,lat,lng).onStart {
                setLoadingOrderDetails(true)
            }.catch { ex ->
                setLoadingOrderDetails(false)
                showErrorOrderDetails(ex.message.toString())
            }.collect { result ->
                setLoadingOrderDetails(false)
                when (result) {
                    is BaseResult.Success ->
                        _detailsStatus.value = OrderDetails.SuccessOrderDetails(result.data)

                    is BaseResult.Error ->
                        _detailsStatus.value = OrderDetails.ErrorOrderDetails(result.rawResponse)
                }

            }
        }
    }


    // get pod status
    private val _podStatus = MutableStateFlow<PodStatus>(PodStatus.Init)
    val podStatus: StateFlow<PodStatus> get() = _podStatus

    // get Complete Status
    private val _completeStatus = MutableStateFlow<CompleteStatus>(CompleteStatus.Init)
    val completeStatus: StateFlow<CompleteStatus> get() = _completeStatus

    // get  options Status
    private val _optionsStatus = MutableStateFlow<OptionsStatus>(OptionsStatus.Init)
    val optionsStatus: StateFlow<OptionsStatus> get() = _optionsStatus

    // rate task Status
    private val _rateStatus = MutableStateFlow<RateStatus>(RateStatus.Init)
    val rateStatus: StateFlow<RateStatus> get() = _rateStatus

    // complete task status
    private val _completeTaskStatus = MutableStateFlow<CompleteTaskStatus>(CompleteTaskStatus.Init)
    val completeTaskStatus: StateFlow<CompleteTaskStatus> get() = _completeTaskStatus

    // collect money container
    private var _collectMoney: MutableLiveData<CollectMoneyEntity> = MutableLiveData()
    val collectMoney: LiveData<CollectMoneyEntity>
        get() = _collectMoney

    // pod container
    private var _pod: MutableLiveData<SelectedPodEntity> = MutableLiveData()
    val pod: LiveData<SelectedPodEntity>
        get() = _pod

    fun setPod(selectedPodEntity: SelectedPodEntity) {
        _pod.value = SelectedPodEntity(
            verificationCode = selectedPodEntity.verificationCode,
            idPicture = selectedPodEntity.idPicture,
            taskPicture = selectedPodEntity.taskPicture,
            signature = selectedPodEntity.signature
        )
    }

    // save collect money
    fun setCollectMoney(collectMoneyEntity: CollectMoneyEntity) {
        _collectMoney.value =
            CollectMoneyEntity(cash = collectMoneyEntity.cash, pos = collectMoneyEntity.pos)
    }

    // save cod amount
    private val _codAmount: MutableLiveData<String> = MutableLiveData()
    val codAmount: LiveData<String>
        get() = _codAmount

    fun setCodAmount(codAmountString: String) {
        _codAmount.value = codAmountString
    }

    // save task Id
    private val _taskIdSharedValue: MutableLiveData<Int> = MutableLiveData()
    val taskIdSharedValue: LiveData<Int>
        get() = _taskIdSharedValue

    fun setTaskId(taskId: Int) {
        _taskIdSharedValue.value = taskId
    }

    // pod setting methods
    private fun setPodLoading(loading: Boolean) {
        _podStatus.value = PodStatus.SetPodLoading(loading)
    }

    private fun setPodError(message: String) {
        _podStatus.value = PodStatus.ShowPodError(message)
    }

    // complete status methods
    private fun setCompleteStatusLoading(loading: Boolean) {
        _completeStatus.value = CompleteStatus.SetLoading(loading)
    }

    private fun setCompleteStatusError(message: String) {
        _completeStatus.value = CompleteStatus.ShowError(message)
    }

    // complete options methods
    private fun setOptionsLoading(loading: Boolean) {
        _optionsStatus.value = OptionsStatus.SetOptionsLoading(loading)
    }

    private fun showOptionsError(message: String) {
        _optionsStatus.value = OptionsStatus.ShowOptionsError(message)
    }

    // rate methods
    private fun setRateLoading(loading: Boolean) {
        _rateStatus.value = RateStatus.SetRateLoading(loading)
    }

    private fun showRateError(message: String) {
        _rateStatus.value = RateStatus.ShowRateError(message)
    }

    // complete task methods
    private fun setCompleteTaskLoading(loading: Boolean) {
        _completeTaskStatus.value = CompleteTaskStatus.SetCompleteTaskLoading(loading)
    }

    private fun showCompleteTaskError(message: String) {
        _completeTaskStatus.value = CompleteTaskStatus.ShowCompleteTaskError(message)
    }

    fun getPodSetting(taskId: Int) {
        viewModelScope.launch {
            podUseCase.getPodSetting(taskId).onStart {
                setPodLoading(true)
            }.catch { ex ->
                setPodLoading(false)
                setPodError(ex.message.toString())
            }.collect { result ->
                setPodLoading(false)
                when (result) {
                    is BaseResult.Success -> _podStatus.value = PodStatus.SuccessPod(result.data)
                    is BaseResult.Error -> _podStatus.value = PodStatus.ErrorPod(result.rawResponse)
                }
            }
        }
    }

    fun getCompleteStatus() {
        viewModelScope.launch {
            completeStatusUseCase.getCompleteStatus().onStart {
                setCompleteStatusLoading(true)
            }.catch { ex ->
                setCompleteStatusLoading(false)
                setCompleteStatusError(ex.message.toString())
            }.collect { result ->
                setCompleteStatusLoading(false)
                when (result) {
                    is BaseResult.Success -> _completeStatus.value =
                        CompleteStatus.SuccessStatus(result.data)

                    is BaseResult.Error -> _completeStatus.value =
                        CompleteStatus.ErrorStatus(result.rawResponse)
                }
            }
        }
    }

    fun getStatusOptions(statusId: Int) {
        viewModelScope.launch {
            completeOptionsUseCase.getCompleteOptions(statusId).onStart {
                setOptionsLoading(true)
            }.catch { ex ->
                setOptionsLoading(false)
                showOptionsError(ex.message.toString())
            }.collect { result ->
                setOptionsLoading(false)
                when (result) {
                    is BaseResult.Success -> _optionsStatus.value =
                        OptionsStatus.SuccessOptions(result.data)

                    is BaseResult.Error -> _optionsStatus.value =
                        OptionsStatus.ErrorOptions(result.rawResponse)
                }
            }

        }
    }

    fun completeTask(
        taskId: Int, time: String, code: String,
        signature: MultipartBody.Part?,
        picture: MultipartBody.Part?,
        idPhoto: MultipartBody.Part?,
        latitude: String, longitude: String
    ) {
        viewModelScope.launch {
            completeTaskUseCase.completeTask(
                taskId, time, code, signature, picture, idPhoto,
                latitude, longitude
            ).onStart {
                setCompleteTaskLoading(true)
            }.catch { ex ->
                setCompleteTaskLoading(false)
                showCompleteTaskError(ex.message.toString())
            }.collect { result ->
                setCompleteTaskLoading(false)
                when (result) {
                    is BaseResult.Success -> _completeTaskStatus.value =
                        CompleteTaskStatus.SuccessCompleteTask(result.data)

                    is BaseResult.Error -> _completeTaskStatus.value =
                        CompleteTaskStatus.ErrorCompleteTask(result.rawResponse)
                }
            }

        }
    }

    fun submitTaskRate(rateTaskRequest: RateTaskRequest) {
        viewModelScope.launch {
            rateTaskUseCase.submitTaskRate(rateTaskRequest).onStart {
                setRateLoading(true)
            }.catch { ex ->
                setRateLoading(false)
                showRateError(ex.message.toString())
            }.collect { result ->
                setRateLoading(false)
                when (result) {
                    is BaseResult.Success -> _rateStatus.value = RateStatus.SuccessRate(result.data)
                    is BaseResult.Error -> _rateStatus.value =
                        RateStatus.ErrorRate(result.rawResponse)
                }
            }
        }
    }
}

sealed class PodStatus {
    object Init : PodStatus()
    data class SuccessPod(val podEntity: PodEntity) : PodStatus()
    data class ErrorPod(val podResponse: WrappedListResponse<PodResponse>) : PodStatus()
    data class SetPodLoading(val loading: Boolean) : PodStatus()
    data class ShowPodError(val message: String) : PodStatus()
}

sealed class CompleteStatus {
    object Init : CompleteStatus()
    data class SuccessStatus(val completeStatusEntity: CompleteStatusEntity) : CompleteStatus()
    data class ErrorStatus(val completeStatusResponse: WrappedListResponse<CompleteStatusResponse>) :
        CompleteStatus()

    data class ShowError(val message: String) : CompleteStatus()
    data class SetLoading(val loading: Boolean) : CompleteStatus()
}

sealed class OptionsStatus {
    object Init : OptionsStatus()
    data class SuccessOptions(val completeOptionsEntity: CompleteOptionsEntity) : OptionsStatus()
    data class ErrorOptions(val completeOptionsResponse: WrappedListResponse<CompleteOptionsResponse>) :
        OptionsStatus()

    data class SetOptionsLoading(val loading: Boolean) : OptionsStatus()
    data class ShowOptionsError(val message: String) : OptionsStatus()
}

sealed class RateStatus {
    object Init : RateStatus()
    data class SuccessRate(val rateTaskEntity: RateTaskEntity) : RateStatus()
    data class ErrorRate(val rateTaskResponse: WrappedResponse<RateTaskResponse>) : RateStatus()
    data class SetRateLoading(val loading: Boolean) : RateStatus()
    data class ShowRateError(val message: String) : RateStatus()
}

sealed class CompleteTaskStatus {
    object Init : CompleteTaskStatus()
    data class SuccessCompleteTask(val completeTaskEntity: CompleteTaskEntity) :
        CompleteTaskStatus()

    data class ErrorCompleteTask(val completeTaskResponse: WrappedResponse<CompleteTaskResponse>) :
        CompleteTaskStatus()

    data class SetCompleteTaskLoading(val loading: Boolean) : CompleteTaskStatus()
    data class ShowCompleteTaskError(val message: String) : CompleteTaskStatus()
}

sealed class CollectItems {
    object Init : CollectItems()
    data class Success(val collectItemsEntity: CollectItemsEntity) : CollectItems()
    data class ShowIssuePostCollectItems(val message: String) : CollectItems()

    data class ErrorPostCollectItems(val error: WrappedResponse<CollectItemsResponse>) :
        CollectItems()

    data class SetLoading(val loading: Boolean) : CollectItems()
}

sealed class ExceptionReason {
    object ExceptionReasonsInit : ExceptionReason()
    data class SuccessExceptionReasons(val exceptionReasonsEntity: ExceptionReasonsEntity) :
        ExceptionReason()

    data class ExceptionReasonsLoading(val isLoading: Boolean) : ExceptionReason()
    data class ErrorExceptionReasons(val error: WrappedListResponse<ExceptionReasonsResponse>) :
        ExceptionReason()

    data class ShowIssueExceptionReasons(val message: String) : ExceptionReason()

}

sealed class PostExceptionReason {
    object PostExceptionReasonsInit : PostExceptionReason()
    data class PostSuccessExceptionReasons(val postExceptionReasonsEntity: PostExceptionReasonsEntity) :
        PostExceptionReason()

    data class PostExceptionReasonsSetLoading(val isLoading: Boolean) : PostExceptionReason()
    data class ErrorPostExceptionReasons(val error: WrappedResponse<PostExceptionReasonsResponse>) :
        PostExceptionReason()

    data class ShowIssuePostExceptionReasons(val message: String) : PostExceptionReason()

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