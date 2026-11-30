package com.silkysys.driver.app.tasks.taskDetails.activity

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.collectMoney.activity.CompleteTaskActivity
import com.silkysys.driver.app.tasks.map.activity.MapActivity
import com.silkysys.driver.app.tasks.taskDetails.*
import com.silkysys.driver.app.tasks.taskDetails.adapter.PiecesAdapter
import com.silkysys.driver.app.tasks.taskDetails.fragment.CancelBottomSheetFragment
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.tasks.startTask.dto.StartTaskRequest
import com.silkysys.driver.data.tasks.taskArrival.dto.TaskArrivalRequest
import com.silkysys.driver.databinding.ActivityTaskDetailsBinding
import com.silkysys.driver.domain.tasks.startTask.entity.StartTaskEntity
import com.silkysys.driver.domain.tasks.taskArrival.entity.TaskArrivalEntity
import com.silkysys.driver.domain.tasks.taskDetails.entity.TaskDetailsEntity
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import com.silkysys.driver.app.utility.Utility
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class TaskDetailsActivity : BaseActivity(){
    private lateinit var binding: ActivityTaskDetailsBinding
    private val taskDetailsViewModel: TaskDetailsViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var taskType: String
    private var latitude: String="0"
    private var longitude: String ="0"
    private var codAmount: String= " "
    private lateinit var phoneNumber: String
    private lateinit var currentLocation: Location
    @Inject
    lateinit var savePref: SavePref
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
     private var taskId: Int= 0
    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityTaskDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog= Constants.getProgressDialog(this)
        taskType= intent.getStringExtra("type").toString()
        taskId= intent.getIntExtra("taskId",0)
        taskDetailsViewModel.getTaskDetails(taskId)
        setView()
        setOnClicks()
        observeTaskDetails()
        observeStartTask()
        observeTaskArrival()
     }

    private fun setBottomSheet() {
        val bottomSheetFragment = CancelBottomSheetFragment()
        val bundle= Bundle()
        bundle.putInt("taskId",taskId)
        bundle.putString("latitude",latitude)
        bundle.putString("longitude",longitude)
        bottomSheetFragment.arguments= bundle
        bottomSheetFragment.show(supportFragmentManager, bottomSheetFragment.tag)
    }
    @SuppressLint("UseCompatLoadingForDrawables")
    private fun setView() {
        when (savePref.hasVehicle) {
            true -> {
                when (taskType) {
                    "notStarted" -> {
                        binding.btTaskAction.text = getString(R.string.start)
                        binding.btTaskAction.setBackgroundResource ( R.drawable.primary_solid_bg)
                        binding.btTaskAction.setTextColor ( resources.getColor(R.color.colorWhite))
                    }
                    "started" -> {
                        binding.btTaskAction.text = getString(R.string.arrived)
                        binding.btTaskAction.setBackgroundResource( R.drawable.primary_strokel_bg)
                        binding.btTaskAction.setTextColor ( resources.getColor(R.color.colorPrimary))
                    }
                    "arrived" -> {
                        binding.btTaskAction.text = getString(R.string.completed)
                        binding.btTaskAction.setBackgroundResource (R.drawable.accent_solid_bg)
                        binding.btTaskAction.setTextColor ( resources.getColor(R.color.colorWhite))
                    }
                    else -> {
                        binding.linTaskContrloers.visibility = View.GONE
                    }
                }
            }
            false ->{
                    binding.linTaskContrloers.visibility = View.GONE
                    binding.tvHaveVehicle.visibility = View.VISIBLE
                }
            }
        }
    private fun observeTaskArrival() {
        taskDetailsViewModel.arrivalStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result-> handleArrivalResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleArrivalResult(result: TaskArrivalStatus) {
        when(result){
            is TaskArrivalStatus.Init-> Unit
            is TaskArrivalStatus.SuccessArrival -> handleSuccessArrival(result.taskArrivalEntity)
            is TaskArrivalStatus.ErrorArrival -> showErrorAlert(result.taskArrivalResponse.message)
            is TaskArrivalStatus.SetArrivalLoading -> handleLoading(result.loading)
            is TaskArrivalStatus.ShowArrivalError -> {
                Log.i("error in arrival", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }
    private fun handleSuccessArrival(taskArrivalEntity: TaskArrivalEntity) {
        showSuccessAlert(taskArrivalEntity.message){
            val intent = Intent(this,MapActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    private fun observeStartTask() {
        taskDetailsViewModel.startTaskStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleStartResult(result)}
            .launchIn(lifecycleScope)
    }
    private fun handleStartResult(result: StartTaskStatus) {
        when(result){
            is StartTaskStatus.Init-> Unit
            is StartTaskStatus.StartSucceeded -> handleSuccessStart(result.startTaskEntity)
            is StartTaskStatus.StartTaskError -> showErrorAlert(result.startTaskResponse.message)
            is StartTaskStatus.SetStartTaskLoading -> handleLoading(result.loading)
            is StartTaskStatus.ShowStartTaskError ->{
                Log.i("error in start", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }
    private fun handleSuccessStart(startTaskEntity: StartTaskEntity) {
        showSuccessAlert(""){
            val intent = Intent(this,MapActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun observeTaskDetails() {
        taskDetailsViewModel.taskStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach {result ->  handleTaskDetails(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleTaskDetails(result: TaskStatus) {
        when(result){
            is TaskStatus.Init -> Unit
            is TaskStatus.TskSuccess -> handleSuccessTask(result.taskDetailsEntity)
            is TaskStatus.TaskError -> showErrorAlert(result.taskDetailsResponse.message)
            is TaskStatus.SetTaskLoading -> handleLoading(result.loading)
            is TaskStatus.ShowError -> {
                Log.i("error in get details", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(){
        fusedLocationProviderClient =  LocationServices.getFusedLocationProviderClient(this)
        val location = fusedLocationProviderClient.lastLocation
        location.addOnSuccessListener {
            if (it != null) {
                currentLocation = it
                latitude= currentLocation.latitude.toString()
                longitude= currentLocation.longitude.toString()
            }
        }
    }
    private fun handleSuccessTask(taskDetailsEntity: TaskDetailsEntity) {
        this.codAmount= taskDetailsEntity.codAmount!!
        binding.tvClientName.text =taskDetailsEntity.fullName
        binding.tvTaskCodeHeader.text =taskDetailsEntity.code
        phoneNumber= taskDetailsEntity.phone!!
        binding.tvTaskDetailsTime.text = taskDetailsEntity.startTime
        binding.tvTaskDetailsDate.text = taskDetailsEntity.startDate
        when(taskDetailsEntity.type){
            "delivery" ->{
                binding.linPickupAddress.visibility= View.GONE
                binding.linAddress.visibility= View.VISIBLE
                binding.tvTaskLocation.text = taskDetailsEntity.deliveryAddress
                binding.tvDeliveryType.visibility= View.VISIBLE
                binding.tvPickUpType.visibility= View.GONE
                binding.tvDeliveryType.text= getString(R.string.delivery_label)
            }
            "pickup" -> {
                binding.linPickupAddress.visibility= View.VISIBLE
                binding.linAddress.visibility= View.GONE
                binding.tvTaskPickupLocation.text = taskDetailsEntity.pickupAddress
                binding.tvDeliveryType.visibility= View.GONE
                binding.tvPickUpType.visibility= View.VISIBLE
                binding.tvDeliveryType.text= getString(R.string.pick_up_label)
            }
            else -> {
                binding.linPickupAddress.visibility= View.VISIBLE
                binding.tvTaskLocation.text = taskDetailsEntity.deliveryAddress
                binding.linAddress.visibility= View.VISIBLE
                binding.tvTaskPickupLocation.text = taskDetailsEntity.pickupAddress
                binding.tvDeliveryType.visibility= View.VISIBLE
                binding.tvPickUpType.visibility= View.VISIBLE
                binding.tvDeliveryType.text= getString(R.string.delivery_label)
                binding.tvPickUpType.text= getString(R.string.pick_up_label)
            }
        }


        binding.tvTaskDetailsCost.text = taskDetailsEntity.codAmount
        binding.tvPiecesCount.text = taskDetailsEntity.piecesCount.toString()
        binding.tvTaskDetailsPieces.text = taskDetailsEntity.piecesCount.toString()
        if(taskDetailsEntity.piecesCount>1){
            binding.tvTaskDetailsPieces.append(getString(R.string.piecesLabel))
            binding.tvPiecesContainer.text= getString(R.string.piecesLabel)
        }
        else {
            binding.tvTaskDetailsPieces.append(getString(R.string.onePiecesLabel))
            binding.tvPiecesContainer.text = getString(R.string.onePiecesLabel)
        }

        val adapter= PiecesAdapter(taskDetailsEntity.pieces!!)
        binding.rvTaskPieces.adapter= adapter
        binding.rvTaskPieces.layoutManager= LinearLayoutManager(this)
    }
    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

     @SuppressLint("SimpleDateFormat")
     private fun setOnClicks() {
         binding.ivBackTaskDetails.setOnClickListener {
             finish()
         }
         binding.btCancel.setOnClickListener {
             setBottomSheet()
         }
         binding.ivTaskDetailsCall.setOnClickListener {
             if (phoneNumber.isNotEmpty()) {
                 val callIntent = Intent(Intent.ACTION_DIAL)
                 callIntent.data = Uri.parse("tel:+$phoneNumber")
                 startActivity(callIntent)
              } else {
                 Toast.makeText(applicationContext,getString(R.string.phone_not_correct),
                     Toast.LENGTH_LONG).show()

             }
         }
         binding.btTaskAction.setOnClickListener {
             when(taskType){
                     "notStarted" -> {
                         taskDetailsViewModel.startTask(taskId, StartTaskRequest(latitude,longitude,
                             Utility.getCurrentDateTime()))
                     }
                     "started" -> {
                         taskDetailsViewModel.taskArrival(taskId, TaskArrivalRequest(latitude,longitude,
                             Utility.getCurrentDateTime()))
                     }
                     "arrived" -> {
                         val intent= Intent(this,CompleteTaskActivity::class.java)
                         intent.putExtra("codAmount",codAmount)
                         intent.putExtra("taskId",taskId)
                         startActivity(intent)
                     }else -> {
                        binding.linTaskContrloers.visibility= View.GONE
                    }
                }
            }
        }
    override fun onResume() {
        super.onResume()
        // get current location
        getCurrentLocation()
    }
}