package com.silkysys.driver.app.tasks.collectMoney.fragment

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.manager.ConnectivityMonitorFactory
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.collectMoney.CollectItems
import com.silkysys.driver.app.tasks.collectMoney.CompleteTaskViewModel
import com.silkysys.driver.app.tasks.collectMoney.OrderDetails
import com.silkysys.driver.app.tasks.collectMoney.activity.CompleteTaskActivity
import com.silkysys.driver.app.tasks.collectMoney.adapter.PackageAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Constants.ORDER_ID_KEY
import com.silkysys.driver.app.utility.Constants.showAlertDialog
import com.silkysys.driver.data.tasks.collectItems.request.CollectItemsRequest
import com.silkysys.driver.data.tasks.collectItems.request.PackagesItem
import com.silkysys.driver.databinding.FragmentCollectMoneyBinding
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlin.properties.Delegates

@AndroidEntryPoint
class CollectMoneyFragment : Fragment() {

    private val completeTaskViewModel: CompleteTaskViewModel by activityViewModels()

    private lateinit var binding: FragmentCollectMoneyBinding
    private lateinit var progressDialog: ProgressDialog
    private lateinit var packageAdapter: PackageAdapter

    private var note: String = ""
    private var orderId: Int = 0
    private var cashAmount: Double = 0.0
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentCollectMoneyBinding.inflate(layoutInflater)
        progressDialog = Constants.getProgressDialog(requireActivity())
        setUpToolbar()
        orderId = requireActivity().intent.getIntExtra(ORDER_ID_KEY, 0)
        showOrderDetails()
        setUpClickListener()
        observeToCollectItems()
        return binding.root
    }

    private fun setUpClickListener() {
        binding.buttonNext.setOnClickListener {
            if (packageAdapter.areAllItemsCompleted() && packageAdapter.areAllQuantitiesValid()) {
                // Proceed with your action
                val allItemsValues = packageAdapter.getAllEditTextValues()
                Log.d("AllItemsValue", "$allItemsValues")
                collectItems(allItemsValues)
                // Do something with allItemsValues

            } else {
                if (!packageAdapter.areAllItemsCompleted()) {
                    Toast.makeText(
                        requireContext(), "Please fill all fields",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(), "Quantities exceed the maximum allowed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun collectItems(values: List<PackagesItem>) {
        val request = CollectItemsRequest(
            orderId = orderId.toString(),
            notes = note,
            cashAmount = cashAmount.toString(),
            packages = values

        )
        Log.d("PayloadToServer", "$request")
        completeTaskViewModel.postCollectItems(request)

    }

    private fun observeToCollectItems() {
        completeTaskViewModel.collectItemsMoney.flowWithLifecycle(
            lifecycle,
            Lifecycle.State.STARTED
        )
            .onEach { result -> handleCollectItemsResult(result) }
            .launchIn(lifecycleScope)
    }


    private fun setUpToolbar() {
        binding.collectBar.apply {
            tvSharedBar.text = getString(R.string.collect)
            ivSharedBack.setOnClickListener {
                requireActivity().finish()
            }
        }
    }

    private fun handleResult(result: OrderDetails) {
        when (result) {
            is OrderDetails.Init -> Unit
            is OrderDetails.ErrorOrderDetails -> handleError(result.error.message)
            is OrderDetails.SetLoading -> handleLoading(result.loading)
            is OrderDetails.ShowIssueOrderDetails -> {
                handleApiServerError(result.message)
            }

            is OrderDetails.SuccessOrderDetails -> updateUi(result.getOrderDetailsEntity)
        }
    }

    private fun handleCollectItemsResult(result: CollectItems) {
        when (result) {
            is CollectItems.Init -> Unit
            is CollectItems.ErrorPostCollectItems -> requireActivity().showErrorAlert(result.error.message)
            is CollectItems.SetLoading -> handleLoading(result.loading)
            is CollectItems.ShowIssuePostCollectItems -> handleError(result.message)
            is CollectItems.Success -> {
                if (result.collectItemsEntity.status!!.contains(Constants.STATUS_NOT_DELIVERED) || result.collectItemsEntity.status.contains(
                        Constants.STATUS_PARTIAL_DELIVERED
                    )
                ) {
                    goTpExceptionReasons(result)
                } else {
                    goToPOD()
                }
//                showAlertDialog(requireContext(), result.collectItemsEntity.status.toString()) {

//
            }
        }
    }

    private fun goTpExceptionReasons(result: CollectItems.Success) {
        val action =
            CollectMoneyFragmentDirections.actionCollectMoneyFragmentToExceptionReasonsFragment(
                result.collectItemsEntity.status,
                orderId, note
            )
        findNavController().navigate(action)
    }


    private fun handleApiServerError(message: String) {
        Log.i("error in getDetails ", message)
        requireActivity().showErrorAlert(getString(R.string.api_request_error))
    }

    private fun goToPOD() {
        findNavController().navigate(R.id.action_collectMoneyFragment_to_PODFragment)
    }

    private fun handleError(message: String) {
        requireActivity().showErrorAlert(message)
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    @SuppressLint("SetTextI18n")
    private fun updateUi(order: GetOrderDetailsEntity) {
        cashAmount = order.amount!!
        binding.apply {
            buttonNext.isEnabled = true
            buttonNext.isClickable = true
            orderNumber.text = order.code
            cashValue.setText("${order.amount} ${getString(R.string.sar)}")
            collectingAmount.text = "${order.amount} ${getString(R.string.sar)}"
            packagesCount.text = "${order.packagesCount} Packages"
            if (order.amount != 0.0)
                collectingAmount.text = "${order.amount} ${getString(R.string.sar)}"
            setUpPackageAdapter(order.packages)
            cashValue.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

                override fun onTextChanged(input: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }

                override fun afterTextChanged(input: Editable?) {
                    cashAmount = if (input.toString()
                            .isNotBlank() && Constants.valueIsDouble(input.toString())
                    ) {
                        input.toString().toDouble()
                    } else {
                        0.1
                    }
                }

            })
            etNote.addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
                override fun onTextChanged(input: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    note = input.toString()
                }

                override fun afterTextChanged(p0: Editable?) {}
            })

        }
        Log.d("Cash-amount", "real = ${order.amount}")
        Log.d("Cash-amount", "own = ${cashAmount}")
    }
    @SuppressLint("MissingPermission")
    private fun showOrderDetails(){
        fusedLocationProviderClient =  LocationServices.getFusedLocationProviderClient(requireActivity())
        val location = fusedLocationProviderClient.lastLocation
        location.addOnSuccessListener {
            if (it != null) {
                val latitude= it.latitude
                val longitude= it.longitude
                completeTaskViewModel.apply {
                    getOrderDetails(orderId, latitude, longitude)
                    detailsStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                        .onEach { result -> handleResult(result) }
                        .launchIn(lifecycleScope)
                }
            }
        }
    }
    private fun setUpPackageAdapter(packages: List<GetOrderDetailsEntity.Packages>) {
        binding.rvPackages.apply {
            setHasFixedSize(true)
            packageAdapter = PackageAdapter(packages, binding)
            adapter = packageAdapter
        }
    }
}