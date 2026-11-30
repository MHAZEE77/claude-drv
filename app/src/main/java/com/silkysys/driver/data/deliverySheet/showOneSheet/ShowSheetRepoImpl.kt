package com.silkysys.driver.data.deliverySheet.showOneSheet

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.silkysys.driver.data.base.BaseResult
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.showOneSheet.dto.ShowSheetResponse
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.deliverySheet.showOneSheet.ShowSheetRepo
import com.silkysys.driver.domain.deliverySheet.showOneSheet.entity.ShowSheetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 *
 * Created by: Mahmoud Ibrahim on 7/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
class ShowSheetRepoImpl @Inject constructor(private val apiService: ApiService): ShowSheetRepo {
    override suspend fun showSheet(code: String): Flow<BaseResult<ShowSheetEntity, WrappedResponse<ShowSheetResponse>>> {
        return flow {
            val response= apiService.showSheet(code)
            if (response.isSuccessful){
                val sheet= response.body()?.data!!
                val pieces= ArrayList<ShowSheetEntity.SheetPieces>()
                 response.body()?.data?.sheetPieces?.forEach {
                    pieces.add(ShowSheetEntity.SheetPieces(it.code))
                }
                val sheetEntity= ShowSheetEntity(
                    sheet.id,sheet.code,sheet.pieces,sheet.status,sheet.created_at,pieces)
                emit(BaseResult.Success(sheetEntity))
            }else{
                val type= object :TypeToken<WrappedResponse<ShowSheetResponse>>(){}.type
                val error: WrappedResponse<ShowSheetResponse> =
                    Gson().fromJson(response.errorBody()?.charStream(),type)
                    error.status= response.code()
                emit(BaseResult.Error(error))
            }
        }
    }
}