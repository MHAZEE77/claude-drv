package com.silkysys.driver.data.tasks.timeline

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.data.tasks.timeline.dto.TimelineResponse
import com.silkysys.driver.data.tasks.timeline.request.TimelineRequestBody
import com.silkysys.driver.data.transactions.showTransactions.dto.TransactionsResponse
import com.silkysys.driver.domain.tasks.timeline.GetTimelineRepo
import com.silkysys.driver.domain.tasks.timeline.entity.TimelineEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.sql.Time
import javax.inject.Inject

class GetTimelineRepoImpl @Inject constructor(private val apiService: ApiService) :
    GetTimelineRepo {
    override suspend fun getTimeline(taskId: Int): Flow<BaseResult<TimelineEntity, WrappedListResponse<TimelineResponse>>> {
        return flow {
            val response = apiService.getTimeline(taskId)
            val entityTimelineList = ArrayList<TimelineEntity.TimelineData>()
            if (response.isSuccessful) {
                val data = response.body()?.data
                data?.forEach {
                    entityTimelineList.add(
                        TimelineEntity.TimelineData(
                            name = it.name,
                            date = it.date,
                            userName = it.userName,
                            notes = it.notes,
                            orderCode = it.orderCode
                        )
                    )
                }
                emit(BaseResult.Success(TimelineEntity(entityTimelineList)))
            } else {
                val type = object : TypeToken<WrappedListResponse<TimelineResponse>>() {}.type
                val error: WrappedListResponse<TimelineResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(), type)
                emit(BaseResult.Error(error))
            }
        }
    }
}