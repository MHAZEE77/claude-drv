package com.silkysys.driver.app.tasks.completeTask.fragment

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.content.Intent
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.widget.RatingBar.OnRatingBarChangeListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.collectMoney.*
import com.silkysys.driver.app.tasks.collectMoney.CompleteStatus
import com.silkysys.driver.app.tasks.collectMoney.CompleteTaskStatus
import com.silkysys.driver.app.tasks.collectMoney.CompleteTaskViewModel
import com.silkysys.driver.app.tasks.collectMoney.OptionsStatus
import com.silkysys.driver.app.tasks.collectMoney.RateStatus
import com.silkysys.driver.app.tasks.completeTask.adapter.RemarkValuesAdapter
import com.silkysys.driver.app.tasks.map.activity.MapActivity
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.tasks.completeTask.dto.CompleteTaskRequest
import com.silkysys.driver.data.tasks.rateTask.dto.RateTaskRequest
import com.silkysys.driver.databinding.FragmentCompleteTaskBinding
import com.silkysys.driver.domain.tasks.completeOptions.entity.CompleteOptionsEntity
import com.silkysys.driver.domain.tasks.completeStatus.entity.CompleteStatusEntity
import com.silkysys.driver.domain.tasks.completeTask.entity.CompleteTaskEntity
import com.silkysys.driver.domain.tasks.rateTask.entity.RateTaskEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import com.silkysys.driver.app.utility.Utility
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.json.JSONArray
import org.json.JSONObject
import java.util.*


@AndroidEntryPoint
class CompleteTaskFragment : Fragment(),AdapterView.OnItemSelectedListener,
    RemarkValuesAdapter.OnClickListener {
    private lateinit var binding: FragmentCompleteTaskBinding
    private val completeTaskViewModel: CompleteTaskViewModel by activityViewModels()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var completeStatusEntity: CompleteStatusEntity
    private lateinit var completeOptionsEntity: CompleteOptionsEntity
    private lateinit var pods: CompleteTaskRequest.Pods
    private var cashAmount: Int=0
    private var remarkId: Int = 0
    private var taskId: Int = 0
    private  var latitude: String="0.0"
    private  var longitude: String= "0.0"
    private lateinit var currentLocation: Location
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    @SuppressLint("MissingPermission", "SuspiciousIndentation")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        //  Inflate the layout for this fragment
        binding = FragmentCompleteTaskBinding.inflate(layoutInflater)
        progressDialog = Constants.getProgressDialog(requireActivity())
        binding.titleBar.tvBarTitle.text = getString(R.string.complete_task)
        completeTaskViewModel.getCompleteStatus()
        setOnClickListener()
        observeTaskStatus()
        observeTaskOptions()
        observeRateTask()
        observeCompleteTask()
        completeTaskViewModel.taskIdSharedValue.observe(viewLifecycleOwner) {
            taskId = it
        }
        completeTaskViewModel.pod.observe(viewLifecycleOwner) {
             pods = CompleteTaskRequest.Pods(
                it.verificationCode,
                it.idPicture,
                it.taskPicture,
                it.signature
            )
        }
        completeTaskViewModel.collectMoney.observe(viewLifecycleOwner) {
            if (!it.cash.isNullOrEmpty())
            cashAmount = it.cash.toString().toInt()
        }
        return binding.root
    }



    private fun observeCompleteTask() {
        completeTaskViewModel.completeTaskStatus.flowWithLifecycle(lifecycle,
            Lifecycle.State.STARTED)
            .onEach { result -> handleCompleteTask(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleCompleteTask(result: CompleteTaskStatus) {
        when (result) {
            is CompleteTaskStatus.Init -> Unit
            is CompleteTaskStatus.SuccessCompleteTask -> handleSuccessComplete(result.completeTaskEntity)
            is CompleteTaskStatus.ErrorCompleteTask -> requireActivity().showErrorAlert(result.completeTaskResponse.message)
            is CompleteTaskStatus.SetCompleteTaskLoading -> handleLoading(result.loading)
            is CompleteTaskStatus.ShowCompleteTaskError -> {
                Log.i("error in completeTask", result.message)
                requireActivity().showErrorAlert(result.message)
            }
        }
    }

    private fun handleSuccessComplete(completeTaskEntity: CompleteTaskEntity) {
        requireActivity().showSuccessAlert(completeTaskEntity.message) {
            showRatingDialog()
        }
    }

    private fun observeRateTask() {
        completeTaskViewModel.rateStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleRateResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleRateResult(result: RateStatus) {
        when (result) {
            is RateStatus.Init -> Unit
            is RateStatus.SuccessRate -> handleSuccessRate(result.rateTaskEntity)
            is RateStatus.ErrorRate -> requireActivity().showErrorAlert(result.rateTaskResponse.message)
            is RateStatus.SetRateLoading -> handleLoading(result.loading)
            is RateStatus.ShowRateError -> {
                Log.i("error in rate task", result.message)
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleSuccessRate(rateTaskEntity: RateTaskEntity) {
        val intent = Intent(activity, MapActivity::class.java)
        startActivity(intent)
        activity?.finish()
    }

    private fun observeTaskOptions() {
        completeTaskViewModel.optionsStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleOptions(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleOptions(result: OptionsStatus) {
        when (result) {
            is OptionsStatus.Init -> Unit
            is OptionsStatus.SuccessOptions -> handleSuccessOptions(result.completeOptionsEntity)
            is OptionsStatus.ErrorOptions -> requireActivity().showErrorAlert(result.completeOptionsResponse.message)
            is OptionsStatus.SetOptionsLoading -> handleLoading(result.loading)
            is OptionsStatus.ShowOptionsError -> {
                Log.i("error in getOptions", result.message)
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleSuccessOptions(completeOptionsEntity: CompleteOptionsEntity) {
        this.completeOptionsEntity = completeOptionsEntity
        val adapter: ArrayAdapter<CompleteOptionsEntity.CompleteOption> =
            ArrayAdapter<CompleteOptionsEntity.CompleteOption>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item, completeOptionsEntity.completeOption
            )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spOptions.adapter = adapter
    }

    private fun observeTaskStatus() {
        completeTaskViewModel.completeStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleTaskStatus(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleTaskStatus(result: CompleteStatus) {
        when (result) {
            is CompleteStatus.Init -> Unit
            is CompleteStatus.SuccessStatus -> handleSuccessTaskStatus(result.completeStatusEntity)
            is CompleteStatus.ErrorStatus -> requireActivity().showErrorAlert(result.completeStatusResponse.message)
            is CompleteStatus.SetLoading -> handleLoading(result.loading)
            is CompleteStatus.ShowError -> {
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
                Log.i("error in task status", result.message)
            }
        }
    }

    private fun handleSuccessTaskStatus(completeStatusEntity: CompleteStatusEntity) {
        this.completeStatusEntity = completeStatusEntity
        val adapter: ArrayAdapter<CompleteStatusEntity.CompleteStatus> =
            ArrayAdapter<CompleteStatusEntity.CompleteStatus>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                completeStatusEntity.completeStatusList
            )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spTaskStatus.adapter = adapter
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    @SuppressLint("SuspiciousIndentation", "SimpleDateFormat")
    private fun setOnClickListener() {
        binding.spTaskStatus.onItemSelectedListener = this
        binding.spOptions.onItemSelectedListener = this
        binding.titleBar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.btCompleteTask.setOnClickListener {
            completeTaskViewModel.completeTask(
                taskId, Utility.getCurrentDateTime(),pods.otpCode!!,
                pods.signature,
                pods.picture,
                pods.photo_id,
                latitude,
                longitude)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onItemSelected(p0: AdapterView<*>?, p1: View?, postion: Int, p3: Long) {
        when (p0!!.id) {
            binding.spTaskStatus.id -> {
                completeTaskViewModel.getStatusOptions(
                    completeStatusEntity.completeStatusList[postion].id
                )
            }
            binding.spOptions.id -> {
                remarkId = completeOptionsEntity.completeOption[postion].id
                val fieldsAdapter =
                    RemarkValuesAdapter(completeOptionsEntity.completeOption[postion].fields, this)
                fieldsAdapter.notifyDataSetChanged()
                binding.rvRemarkValues.layoutManager = LinearLayoutManager(context)
                binding.rvRemarkValues.adapter = fieldsAdapter
            }
        }
    }

    private fun showRatingDialog() {
        val ratingDialog = Dialog(requireContext())
        ratingDialog.setContentView(R.layout.rate_task_dialog)
        val rateComment: EditText = ratingDialog.findViewById(R.id.et_feadback)
        val ratingBar: RatingBar = ratingDialog.findViewById(R.id.rbRatingBar)
        val rateLater: Button = ratingDialog.findViewById(R.id.bt_notNow)
        rateLater.setOnClickListener {
            ratingDialog.dismiss()
            val intent = Intent(activity, MapActivity::class.java)
            startActivity(intent)
            activity?.finish()
        }
        val submitRate: Button = ratingDialog.findViewById(R.id.bt_submitRate)
        submitRate.setOnClickListener {
            ratingDialog.dismiss()
            completeTaskViewModel.submitTaskRate(
                RateTaskRequest(
                    taskId,
                    ratingBar.rating.toString(),
                    rateComment.text.toString()
                )
            )
        }
        ratingBar.onRatingBarChangeListener =
            OnRatingBarChangeListener { _, _, _ -> submitRate.isEnabled = true }
        val window = ratingDialog.window!!
        window.setLayout(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        ratingDialog.show()
    }

    override fun onNothingSelected(p0: AdapterView<*>?) {

    }

    @SuppressLint("SetTextI18n")
    override fun setRemarkDate(editText: EditText) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            DatePickerDialog.OnDateSetListener { _, selectedYear, selectedMonth, selectedDay ->
                editText.setText("$selectedDay/${selectedMonth + 1}/$selectedYear")
            }, year, month, day)
        datePickerDialog.show()
    }

    @SuppressLint("SuspiciousIndentation")
    private fun getRemarkValues(): JSONArray {
        var fields =JSONArray()
        val remarkCount = binding.rvRemarkValues.adapter?.itemCount
        try {
            for (i in 0 until remarkCount!!) {
                val remarkItem: RemarkValuesAdapter.RemarkViewHolder =
                    binding.rvRemarkValues.findViewHolderForAdapterPosition(i) as RemarkValuesAdapter.RemarkViewHolder
                val jsonObject = JSONObject()
                jsonObject.put("name", remarkItem.remarkTitle.text.toString())
                jsonObject.put("value", remarkItem.fieldEditText.text.toString())
                fields.put(jsonObject)
            }
        }catch (e: Exception){
             fields =JSONArray()
        }
         return fields
    }
    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(){
        fusedLocationProviderClient =  LocationServices.getFusedLocationProviderClient(requireActivity())
        val location = fusedLocationProviderClient.lastLocation
        location.addOnSuccessListener {
            if (it != null) {
                currentLocation = it
                latitude= currentLocation.latitude.toString()
                longitude= currentLocation.longitude.toString()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        getCurrentLocation()
    }
}
