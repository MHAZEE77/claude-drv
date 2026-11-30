package com.silkysys.driver.domain.tasks.sortOrder.useCases

import com.silkysys.driver.domain.tasks.sortOrder.SortOrderRepo
import javax.inject.Inject

class GetSortedOrderUseCase @Inject constructor(private val sortOrderRepo: SortOrderRepo) {

    suspend operator fun invoke(taskId:Int ,lat: Double, lng: Double) = sortOrderRepo.getSortedOrder(taskId,lat, lng)
}