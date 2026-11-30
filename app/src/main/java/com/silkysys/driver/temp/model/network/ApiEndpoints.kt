package com.silkysys.driver.temp.model.network

import com.google.gson.JsonObject
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*

interface ApiEndpoints {

    /**
     * Auth
    * */
    // login
    @POST("drivers/auth/login")
    fun login(
        @Body body: RequestBody
    ): Call<ResponseBody>

//    // logout
//    @POST("drivers/auth/logout")
//    fun logout(): Call<ResponseBody>

    // User data
    @GET("drivers/auth/me")
    fun me(): Call<ResponseBody>

    // Configuration
    @GET("drivers/config")
    fun configuration(): Call<ResponseBody>

    /**
     * Profile
     * */
    // update location
    @POST("drivers/profile/update_location")
    fun updateLocation(
        @Body body: RequestBody
    ): Call<ResponseBody>

    // update location
    @POST("bulk_update_location")
    fun bulkUpdateLocation(
        @Body body: JsonObject
    ): Call<ResponseBody>

    // report behavior
    @POST("drivers/profile/report_behavior")
    fun reportBehavior(
        @Body body: RequestBody
    ): Call<ResponseBody>

    // Toggle duty
    @POST("profile/toggle_duty")
    fun toggleDuty( @Query("latitude") latitude: String,
                    @Query("longitude") longitude: String
    ): Call<ResponseBody>

    // Change Locale
    @POST("drivers/profile/change_locale")
    fun changeLocale(
        @Body body: RequestBody
    ): Call<ResponseBody>

    /**
     * Delivery Sheet
     * */
    // Delivery Sheet
    @GET("drivers/delivery_sheet/list")
    fun deliverySheetList(): Call<ResponseBody>

    // Receive Delivery Sheet
    @POST("drivers/delivery_sheet/receive")
    fun deliverySheetReceive(
        @Query("code") code: String
    ): Call<ResponseBody>

    // Confirm Delivery Sheet
    @POST("drivers/delivery_sheet/confirm")
    fun deliverySheetConfirm(
        @Body body: RequestBody
    ): Call<ResponseBody>

    /**
     * Task
     * */
    // Tasks
//    @GET("drivers/delivery_sheet_task/list")
//    fun tasks(): Call<ResponseBody>

    // Complete Topics
//    @GET("drivers/delivery_sheet_task/complete_topics")
//    fun completeTopics(): Call<ResponseBody>

    // Cancel Topics
//    @GET("drivers/delivery_sheet_task/cancel_topics")
//    fun cancelTopics(): Call<ResponseBody>

    // Complete task
//    @POST("drivers/delivery_sheet_task/complete_task")
//    fun completeTask(
//        @Body() body: RequestBody
//    ) : Call<ResponseBody>

    // Cancel Task : task_id , status_id , note
//    @POST("drivers/delivery_sheet_task/cancel_task")
//    fun cancelTask(
//        @Body() body: RequestBody
//    ): Call<ResponseBody>

    // Rate Task
//    @POST("drivers/delivery_sheet_task/rate")
//    fun rateTask(
//        @Query("task_id") taskID: String,
//        @Query("rate_value") rate: String,
//        @Query("note") note: String
//    ) : Call<ResponseBody>

    /**
     * Issue
     **/
    // report issue
//    @GET("drivers/driver_issue/get_report_issue")
//    fun reportIssue(): Call<ResponseBody>

    @GET("drivers/driver_issue/report_history_issues")
    fun reportIssueHistory(): Call<ResponseBody>

    // post report issue
    @POST("drivers/driver_issue/post_report_issue")
    fun postReportIssue(
        @Body body: RequestBody
    ): Call<ResponseBody>

    /**
     * Driver
     **/
    // History
//    @GET("drivers/driver_issue/history")
//    fun history(): Call<ResponseBody>

    // Performance
//    @GET("drivers/driver_issue/performance")
//    fun performance(): Call<ResponseBody>

    /**
     * Pickup Sheet
     **/
    // list
//    @GET("drivers/pickup_sheet/list")
//    fun pickupSheetList(): Call<ResponseBody>

    // pickup exception topic
//    @GET("drivers/pickup_sheet/pickup_exception_topic")
//    fun pickupExceptionTopic(): Call<ResponseBody>

    // cancel
//    @POST("drivers/pickup_sheet/cancel")
//    fun cancelPickupSheetList(
//        @Body body: RequestBody
//    ): Call<ResponseBody>

    // complete
//    @POST("drivers/pickup_sheet/complete")
//    fun completePickupSheetList(
//        @Body body: JsonObject
//    ): Call<ResponseBody>

    /**
    * New Task
    * */
    // Get Task list
    @GET("drivers/tasks")
    fun tasksList(): Call<ResponseBody>

    // Show task by id
    @GET("drivers/tasks/{id}")
    fun getTask(
        @Path("id") id: String
    ): Call<ResponseBody>

    // Update Task to Start
//    @FormUrlEncoded
//    @POST("drivers/tasks/{id}/start")
//    fun startTask(
//        @Path("id") id: String,
//        @Field("latitude") latitude: String,
//        @Field("longitude") longitude: String,
//        @Field("time") time: String
//    ): Call<ResponseBody>

    // Update Task to Arrive
    @FormUrlEncoded
    @POST("drivers/tasks/{id}/arrive")
    fun arriveTask(
        @Path("id") id: String,
        @Field("latitude") latitude: String,
        @Field("longitude") longitude: String,
        @Field("time") time: String
    ): Call<ResponseBody>

    // Complete Success Task
    @POST("drivers/tasks/{id}/completion_success")
    fun completeSuccessTask(
        @Path("id") id: String,
        @Body body: RequestBody
    ): Call<ResponseBody>

    // Complete Fail Task
    @FormUrlEncoded
    @POST("drivers/tasks/{id}/completion_fail")
    fun completeFailTask(
        @Path("id") id: String,
        @Field("latitude") latitude: String,
        @Field("longitude") longitude: String,
        @Field("time") time: String,
        @Field("note") note: String,
        @Field("remark_id") remarkID: String,
        @Field("remark_value") remarkValue: String
    ): Call<ResponseBody>

//    @FormUrlEncoded
//    @POST("drivers/tasks/{id}/rate")
//    fun rateTask(
//        @Path("id") id: String,
//        @Field("value") value: String,
//        @Field("note") note: String
//    ): Call<ResponseBody>
    
    @GET("drivers/shipments/checkpionts")
    fun checkPoints(): Call<ResponseBody>

    @FormUrlEncoded
    @POST("drivers/tasks/report_driver_call/{id}")
    fun reportDriverCall(
        @Path("id") id: String,
        @Field("latitude") latitude: String,
        @Field("longitude") longitude: String,
        @Field("time") time: String
    ): Call<ResponseBody>

    /**
     * Odometer
     * */
    @POST("drivers/vehicle/store_meter")
    fun storeMeter(
        @Body body: RequestBody
    ): Call<ResponseBody>

}