package com.silkysys.driver.data.network

import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordRequest
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordResponse
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordRequest
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordResponse
import com.silkysys.driver.data.authentication.dashboard.dto.DashboardResponse
import com.silkysys.driver.data.authentication.driverAvailability.dto.DriverAvailabilityResponse
import com.silkysys.driver.data.authentication.profile.dto.UserResponse
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailRequest
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailResponse
import com.silkysys.driver.data.authentication.signIn.dto.SignInRequest
import com.silkysys.driver.data.authentication.signIn.dto.SignInResponse
import com.silkysys.driver.data.authentication.updatePicture.dto.UpdatePictureResponse
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileRequest
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileResponse
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeRequest
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeResponse
import com.silkysys.driver.data.base.WrappedListResponse
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetRequest
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetResponse
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetRequest
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetResponse
import com.silkysys.driver.data.deliverySheet.showDeliverySheet.dto.GetDeliverySheetResponse
import com.silkysys.driver.data.deliverySheet.showOneSheet.dto.ShowSheetResponse
import com.silkysys.driver.data.performance.showPerformance.dto.PerformanceResponse
import com.silkysys.driver.data.reportIssue.reportTypes.dto.ReportTypesResponse
import com.silkysys.driver.data.reportIssue.reportsHistory.dto.ReportsHistoryResponse
import com.silkysys.driver.data.reportIssue.submitReport.dto.SubmitReportResponse
import com.silkysys.driver.data.tasks.allTasks.dto.GetTasksResponse
import com.silkysys.driver.data.tasks.cancelReasons.dto.CancelReasonsResponse
import com.silkysys.driver.data.tasks.cancelSubReasons.dto.CancelSubReasonsResponse
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskRequest
import com.silkysys.driver.data.tasks.cancelTask.dto.CancelTaskResponse
import com.silkysys.driver.data.tasks.collectItems.dto.CollectItemsResponse
import com.silkysys.driver.data.tasks.collectItems.request.CollectItemsRequest
import com.silkysys.driver.data.tasks.completeOption.dto.CompleteOptionsResponse
import com.silkysys.driver.data.tasks.completeStatus.dto.CompleteStatusResponse
import com.silkysys.driver.data.tasks.completeTask.dto.CompleteTaskResponse
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderRequest
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderResponse
import com.silkysys.driver.data.tasks.exceptions.dto.ExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.dto.PostExceptionReasonsResponse
import com.silkysys.driver.data.tasks.exceptions.request.ExceptionReasonsRequest
import com.silkysys.driver.data.tasks.nearestTasks.dto.NearestTasksResponse
import com.silkysys.driver.data.tasks.pod.dto.PodResponse
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskRequest
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskResponse
import com.silkysys.driver.data.tasks.getOrderDetails.dto.GetOrderDetailsResponse
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageRequest
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageResponse
import com.silkysys.driver.data.tasks.sortOrder.dto.SortOrderResponse
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskRequest
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskResponse
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalRequest
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalResponse
import com.silkysys.driver.data.tasks.taskDetails.dto.TaskDetailsResponse
import com.silkysys.driver.data.tasks.timeline.dto.TimelineResponse
import com.silkysys.driver.data.tasks.timeline.request.TimelineRequestBody
import com.silkysys.driver.data.transactions.showTransactions.dto.TransactionsResponse
import com.silkysys.driver.data.vehicle.showVehicle.dto.ShowVehicleResponse
import com.silkysys.driver.data.vehicle.submitFuel.dto.SubmitFuelResponse
import com.silkysys.driver.domain.authentication.signIn.entity.LogoutResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

/**
 *
 * Created by: Mahmoud Ibrahim on 5/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/

interface ApiService {

    // available switch
    @POST("profile/toggle_duty")
    suspend fun setDriverAvailability(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ):
            Response<WrappedResponse<DriverAvailabilityResponse>>

    // login
    @POST("auth/login")
    suspend fun signIn(@Body signInRequest: SignInRequest):
            Response<WrappedResponse<SignInResponse>>

    @POST("auth/logout")
    suspend fun logout(): Response<WrappedResponse<LogoutResponse>>

    //send code to E-mail
    @POST("auth/send_code")
    suspend fun sendEmail(@Body sendEmailRequest: SendEmailRequest):
            Response<WrappedResponse<SendEmailResponse>>

    // verify the code
    @POST("auth/verify_code")
    suspend fun verifyCode(@Body verifyCodeRequest: VerifyCodeRequest):
            Response<WrappedResponse<VerifyCodeResponse>>

    // create new password
    @POST("auth/reset_password")
    suspend fun createNewPassword(@Body createNewPasswordRequest: CreateNewPasswordRequest):
            Response<WrappedResponse<CreateNewPasswordResponse>>

    // get user info
    @GET("v2/auth/me")
    suspend fun getUser(): Response<WrappedResponse<UserResponse>>

    // change password
    @POST("change-password")
    suspend fun changePassword(@Body changePasswordRequest: ChangePasswordRequest):
            Response<WrappedResponse<ChangePasswordResponse>>

    // update profile pic
    @Multipart
    @POST("auth/update")
    suspend fun updateProfilePicture(
        @Part image: MultipartBody.Part
    )
            : Response<WrappedResponse<UpdatePictureResponse>>

    // update profile
    @POST("auth/update")
    suspend fun updateProfile(
        @Body updateProfileRequest: UpdateProfileRequest
    )
            : Response<WrappedResponse<UpdateProfileResponse>>

    // get report issue history
    @GET("v2/driver_issue/index")
    suspend fun getReportsHistory(): Response<WrappedResponse<ReportsHistoryResponse>>

    // get report types
    @GET("driver_issue/get_report_issue")
    suspend fun getReportTypes(): Response<WrappedListResponse<ReportTypesResponse>>

    // submit report with pic
    @Multipart
    @POST("driver_issue/post_report_issue")
    suspend fun submitReportWithPicture(
        @Query("issue_id") issue_id: Int,
        @Query("description") description: String,
        @Part image: MultipartBody.Part
    )
            : Response<WrappedResponse<SubmitReportResponse>>

    // submit report issue
    @POST("driver_issue/post_report_issue")
    suspend fun submitReportWithoutPicture(
        @Query("issue_id") issue_id: Int,
        @Query("description") description: String
    )
            : Response<WrappedResponse<SubmitReportResponse>>

    // submit odometer value with pic
    @Multipart
    @POST("v2/vehicle/meter")
    suspend fun submitOdometerWithPicture(
        @Query("value") value: Double,
        @Part image: MultipartBody.Part
    )
            : Response<WrappedResponse<SubmitReportResponse>>

    // submit odometer without image
    @POST("v2/vehicle/meter")
    suspend fun submitOdometer(@Query("value") value: Double): Response<WrappedResponse<SubmitReportResponse>>

    @GET("v2/delivery-sheets")
    suspend fun getDeliverySheet(): Response<WrappedResponse<GetDeliverySheetResponse>>

    // assign delivery sheet after scan or type code
    @POST("v2/delivery-sheets/receive")
    suspend fun assignSheet(@Body assignSheetRequest: AssignSheetRequest): Response<WrappedResponse<AssignSheetResponse>>

    // to show one delivery sheet
    @GET("v2/delivery-sheets")
    suspend fun showSheet(@Query("code") code: String): Response<WrappedResponse<ShowSheetResponse>>

    @POST("v2/delivery-sheets/confirm")
    suspend fun confirmSheet(@Body confirmSheetRequest: ConfirmSheetRequest): Response<WrappedResponse<ConfirmSheetResponse>>

    @GET("v2/delivery_task/list")
    suspend fun getAllTasks(): Response<WrappedResponse<GetTasksResponse>>

    @GET("v2/delivery_task/show/{task_id}")
    suspend fun getTaskDetails(@Path("task_id") taskId: Int): Response<WrappedResponse<TaskDetailsResponse>>

    @POST("v2/delivery_task/start/{task_id}")
    suspend fun startTask(
        @Path("task_id") taskId: Int,
        @Body startTaskRequest: StartTaskRequest
    ):
            Response<WrappedResponse<StartTaskResponse>>

    @POST("tasks/{task_id}/arrive")
    suspend fun taskArrival(
        @Path("task_id") taskId: Int,
        @Body taskArrivalRequest: TaskArrivalRequest
    ):
            Response<WrappedResponse<TaskArrivalResponse>>

    @GET("v2/delivery_task/exceptions")
    suspend fun cancelReasons(): Response<WrappedListResponse<CancelReasonsResponse>>

    @GET("v2/delivery_task/exceptionData/{reason_id}")
    suspend fun cancelSubReasons(@Path("reason_id") reasonId: Int): Response<WrappedListResponse<CancelSubReasonsResponse>>

    @POST("v2/delivery_task/completion_fail/{task_id}")
    suspend fun cancelTask(
        @Path("task_id") taskId: Int,
        @Body cancelTaskRequest: CancelTaskRequest
    ):
            Response<WrappedResponse<CancelTaskResponse>>

    @GET("v2/delivery-tasks/pod")
    suspend fun getPodSetting(@Query("delivery_task_id") taskId: Int): Response<WrappedListResponse<PodResponse>>

    @GET("v2/delivery_task/completions")
    suspend fun getCompleteStatus(): Response<WrappedListResponse<CompleteStatusResponse>>

    @GET("v2/delivery_task/completionData/{status_id}")
    suspend fun getCompleteOptions(@Path("status_id") statusId: Int): Response<WrappedListResponse<CompleteOptionsResponse>>

    @POST("v2/delivery_task/rate")
    suspend fun submitTaskRate(@Body rateTaskRequest: RateTaskRequest): Response<WrappedResponse<RateTaskResponse>>

    @Multipart
    @POST("v2/delivery_task/{task_id}/completion-success")
    suspend fun completeTask(
        @Path("task_id") taskId: Int,
        @Query("time") time: String,
        @Query("pods[otp_code]") code: String,
        @Part signature: MultipartBody.Part?,
        @Part picture: MultipartBody.Part?,
        @Part idPhoto: MultipartBody.Part?,
        @Query("latitude") latitude: String,
        @Query("longitude") longitude: String
    ):
            Response<WrappedResponse<CompleteTaskResponse>>

    @GET("v2/delivery_task/trips")
    suspend fun getNearestTasks(
        @Query("driver_lat") lat: Double,
        @Query("driver_lng") lng: Double
    ):
            Response<WrappedResponse<NearestTasksResponse>>

    @GET("v2/driver/transaction")
    suspend fun getTransactions(): Response<WrappedListResponse<TransactionsResponse>>

    @GET("v2/driver/performance")
    suspend fun getPerformance(): Response<WrappedResponse<PerformanceResponse>>

    @GET("v2/home")
    suspend fun showDashboardDetails(): Response<WrappedResponse<DashboardResponse>>

    @GET("v2/vehicle/summary")
    suspend fun getVehicleDetails(): Response<WrappedResponse<ShowVehicleResponse>>

    @Multipart
    @POST("v2/fuels")
    suspend fun submitFuelWithPicture(
        @Query("date") date: String,
        @Query("fuel_value") value: Double,
        @Query("mileage") mileage: Double,
        @Query("fuel_unit") unit: Double,
        @Query("price") price: Double,
        @Part image: MultipartBody.Part
    )
            : Response<WrappedResponse<SubmitFuelResponse>>

    // submit fuel without image
    @POST("v2/fuels")
    suspend fun submitFuel(
        @Query("date") date: String,
        @Query("fuel_value") value: Double,
        @Query("mileage") mileage: Double,
        @Query("fuel_unit") unit: Double,
        @Query("price") price: Double,
    ): Response<WrappedResponse<SubmitFuelResponse>>

    @GET("v2/delivery_task/packages")
    suspend fun getOrderDetails(
        @Query("task_id") taskId: Int,
        @Query("driver_lat") lat: Double,
        @Query("driver_lng") lng: Double
    ):
            Response<WrappedResponse<GetOrderDetailsResponse>>

    @POST("v2/delivery_task/packages/change_status")
    suspend fun scanPackage(@Body scanPackageRequest: ScanPackageRequest): Response<WrappedResponse<ScanPackageResponse>>

    @POST("v2/delivery_task/packages")
    suspend fun confirmOrder(@Body confirmOrderRequest: ConfirmOrderRequest): Response<WrappedResponse<ConfirmOrderResponse>>

    @POST("v2/delivery_task/packages/items/collect")
    suspend fun postItems(@Body request: CollectItemsRequest): Response<WrappedResponse<CollectItemsResponse>>

    @GET("v2/delivery_task/trips/sort/{task_id}")
    suspend fun getSortedOrder(
        @Path("task_id") taskId: Int,
        @Query("driver_lat") lat: Double,
        @Query("driver_lng") lng: Double
    ): Response<WrappedResponse<SortOrderResponse>>

    @GET("v2/delivery_task/status/reasons")
    suspend fun getExceptionsDetails(
        @Query("status") status: String
    ): Response<WrappedListResponse<ExceptionReasonsResponse>>

    @POST("v2/delivery_task/status/reasons")
    suspend fun postExceptionReason(
        @Body request: ExceptionReasonsRequest
    ): Response<WrappedResponse<PostExceptionReasonsResponse>>

    @GET("v2/delivery_task/timeline")
    suspend fun getTimeline(
        @Query("task_id") taskId: Int
    ): Response<WrappedListResponse<TimelineResponse>>


}








