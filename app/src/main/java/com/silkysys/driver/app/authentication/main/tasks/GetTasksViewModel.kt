package com.silkysys.driver.app.authentication.main.tasks

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.tasks.allTasks.dto.GetTasksResponse
import com.silkysys.driver.domain.tasks.allTasks.entity.GetTasksEntity
import com.silkysys.driver.domain.tasks.allTasks.useCase.GetTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 8/7/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@HiltViewModel
class GetTasksViewModel @Inject constructor(private val getTasksUseCase: GetTasksUseCase): ViewModel() {
    private val _tasksStatus= MutableStateFlow<GetTasksStatus>(GetTasksStatus.Init)
    val tasksStatus: StateFlow<GetTasksStatus> get() = _tasksStatus

    val tasks= MutableLiveData<GetTasksEntity>()

    private fun setTasks(getTasksEntity: GetTasksEntity){
        tasks.value= getTasksEntity
    }

    private fun setLoading(loading: Boolean){
        _tasksStatus.value= GetTasksStatus.SetLoading(loading)
    }

    private fun showError(message: String){
        _tasksStatus.value= GetTasksStatus.ShowError(message)
    }

    fun getAllTasks(){
        viewModelScope.launch {
            getTasksUseCase.getTasks().onStart {
                setLoading(true)
            }.catch {ex->
                setLoading(false)
                showError(ex.message.toString())
            }.collect{result->
                setLoading(false)
                when(result){
                    is BaseResult.Success ->{
                        setTasks(result.data)
                        _tasksStatus.value= GetTasksStatus.SuccessTasks(result.data)
                    }
                    is BaseResult.Error -> _tasksStatus.value=
                        GetTasksStatus.ErrorTasks(result.rawResponse)
                }
            }
        }
    }
}
sealed class GetTasksStatus{
    object Init: GetTasksStatus()
    data class SuccessTasks(val getTasksEntity: GetTasksEntity): GetTasksStatus()
    data class ErrorTasks(val getTasksResponse: WrappedResponse<GetTasksResponse>): GetTasksStatus()
    data class ShowError(val message: String): GetTasksStatus()
    data class SetLoading(val loading: Boolean): GetTasksStatus()
}