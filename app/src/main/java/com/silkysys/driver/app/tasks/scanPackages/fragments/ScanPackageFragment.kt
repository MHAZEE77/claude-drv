package com.silkysys.driver.app.tasks.scanPackages.fragments

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.vision.barcode.Barcode
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.barcodeReader.BarcodeReaderActivity
import com.silkysys.driver.app.tasks.scanPackages.ConfirmOrder
import com.silkysys.driver.app.tasks.scanPackages.OrderDetails
import com.silkysys.driver.app.tasks.scanPackages.ScanPackage
import com.silkysys.driver.app.tasks.scanPackages.ScanPackagesViewModel
import com.silkysys.driver.app.tasks.scanPackages.activity.ScanPackagesActivity
import com.silkysys.driver.app.tasks.scanPackages.adapter.PackagesAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Constants.ARRIVED
import com.silkysys.driver.app.utility.Constants.ASSIGNED
import com.silkysys.driver.app.utility.Constants.CANCELLED
import com.silkysys.driver.app.utility.Constants.COMPLETED
import com.silkysys.driver.app.utility.Constants.DELIVERED
import com.silkysys.driver.app.utility.Constants.LOADED
import com.silkysys.driver.app.utility.Constants.NOT_DELIVERED
import com.silkysys.driver.app.utility.Constants.PARTIAL_LOADED
import com.silkysys.driver.data.tasks.confirmOrder.dto.ConfirmOrderRequest
import com.silkysys.driver.data.tasks.scanPackage.dto.ScanPackageRequest
import com.silkysys.driver.databinding.FragmentScanPackageBinding
import com.silkysys.driver.domain.tasks.confirmOrder.entity.ConfirmOrderEntity
import com.silkysys.driver.domain.tasks.getOrderDetails.entity.GetOrderDetailsEntity
import com.silkysys.driver.domain.tasks.scanPackage.entity.ScanPackageEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class ScanPackageFragment : Fragment() {

    private lateinit var binding: FragmentScanPackageBinding
    private lateinit var progressDialog: ProgressDialog
    private lateinit var customerPhone: String
    private var packageCodes = ArrayList<String>()
    private var scannedItems: Int = 0
    private var taskId: Int = 0
    private var totalItems: Int = 0
    private var scannedCode = ""
    private var latitude: String = "0"
    private var longitude: String = "0"
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private val scanPackagesViewModel: ScanPackagesViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View{
        // Inflate the layout for this fragment
        binding = FragmentScanPackageBinding.inflate(inflater)
        progressDialog = Constants.getProgressDialog(requireActivity())
        setOnClicks()
        observeOrderDetails()
        observeScanPackages()
        observeConfirmOrder()
        taskId=(requireActivity() as ScanPackagesActivity).getTask()

        return binding.root
    }

    private fun setOnClicks() {

        binding.callLayout.setOnClickListener {
            if (customerPhone.isNotEmpty()) {
                val callIntent = Intent(Intent.ACTION_DIAL)
                callIntent.data = Uri.parse("tel:+$customerPhone")
                startActivity(callIntent)
            } else {
                Toast.makeText(requireContext(),getString(R.string.phone_not_correct), Toast.LENGTH_LONG).show()

            }
        }
        binding.btAddPackage.setOnClickListener {
            scanPackagesViewModel.scanPackage(
                ScanPackageRequest(taskId, binding.etConfirmBarcode.text.toString())
            )
        }
        binding.btConfirm.setOnClickListener {
            if (packageCodes.isNotEmpty())
                scanPackagesViewModel.confirmOrder(ConfirmOrderRequest(taskId, packageCodes))
            else
                requireContext().showErrorAlert(getString(R.string.should_add_package_code))
        }
        binding.ivScanPackage.setOnClickListener {
            if (canAddPieceCode()) {
                val launchIntent =
                    BarcodeReaderActivity.getLaunchIntent(requireContext(), true, false)
                launchIntent.putExtra("type", "scanCode")
                startActivityForResult(
                    launchIntent,
                    BarcodeReaderActivity.BARCODE_READER_ACTIVITY_REQUEST
                )
            }
        }
    }

    private fun observeScanPackages() {
        scanPackagesViewModel.scanStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result ->
                handleScanResult(result)
            }.launchIn(lifecycleScope)
    }

    private fun handleScanResult(result: ScanPackage) {
        when (result) {
            is ScanPackage.Init -> Unit
            is ScanPackage.SetLoading -> setLoading(result.loading)
            is ScanPackage.SuccessScanPackage -> handleSuccessGetCode(result.scanPackageEntity)
            is ScanPackage.ErrorScanPackage -> requireContext().showErrorAlert(result.error.message)
            is ScanPackage.ShowIssueScanPackage -> {
                requireContext().showErrorAlert(getString(R.string.api_request_error))
                Log.i("error in scan api", result.message)
            }
        }
    }

    private fun handleSuccessGetCode(scanPackageEntity: ScanPackageEntity) {
        scannedItems++
        if (binding.etConfirmBarcode.text.isNotEmpty())
            packageCodes.add(binding.etConfirmBarcode.text.toString())
        else
            packageCodes.add(scannedCode)
        scanPackagesViewModel.getOrderDetails(taskId, latitude.toDouble(), longitude.toDouble())
    }

    private fun observeOrderDetails() {
        scanPackagesViewModel.detailsStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result ->
                handleResult(result)
            }.launchIn(lifecycleScope)
    }

    private fun handleResult(result: OrderDetails) {
        when (result) {
            is OrderDetails.Init -> Unit
            is OrderDetails.SetLoading -> setLoading(result.loading)
            is OrderDetails.SuccessOrderDetails -> handleSuccessScan(result.getOrderDetailsEntity)
            is OrderDetails.ErrorOrderDetails -> requireContext().showErrorAlert(result.error.message)
            is OrderDetails.ShowIssueOrderDetails -> {
                requireContext().showErrorAlert(getString(R.string.api_request_error))
                Log.i("error in scan api", result.message)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    private fun canAddPieceCode(): Boolean {
        return if (scannedItems == totalItems) {
            requireContext().showErrorAlert(getString(R.string.you_added_all_packages))
            return false
        } else true
    }

    @SuppressLint("SetTextI18n")
    private fun handleSuccessScan(orderDetailsEntity: GetOrderDetailsEntity) {
        binding.tvOrderName.text = orderDetailsEntity.code
        if (orderDetailsEntity.packagesCount > 1)
            binding.tvPackagesCount.text =
                "${orderDetailsEntity.packagesCount} ${getString(R.string.packages)}"
        else binding.tvPackagesCount.text =
            "${orderDetailsEntity.packagesCount} ${getString(R.string.package_label)}"
        binding.tvRates.text= orderDetailsEntity.rates.toString()
        totalItems = orderDetailsEntity.packagesCount
        binding.tvEstimatedTime.text = orderDetailsEntity.time
        binding.tvEstimatedDistance.text =
            "${orderDetailsEntity.distance} ${orderDetailsEntity.distanceUnit}"
        binding.tvStartDateTime.text = orderDetailsEntity.startTime
        binding.tvEndDateTime.text = orderDetailsEntity.endTime
        binding.tvOrderAddress.text = orderDetailsEntity.address.address
        binding.tvCustomerName.text = orderDetailsEntity.customerName
        binding.tvConfirmItemsCount.text =
            orderDetailsEntity.packages.size.toString().plus(getString(R.string.package_label))
        customerPhone = orderDetailsEntity.phone
        binding.rvPackages.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPackages.adapter = PackagesAdapter(orderDetailsEntity.packages,{
            scannedItems++
            packageCodes.add(it)
        }) {
            binding.etConfirmBarcode.setText(it)
        }
        // to get current location to send to the api
        val actionDrawable =
            ContextCompat.getDrawable(requireContext(), R.drawable.primary_solid_bg)
        when (orderDetailsEntity.status) {
            LOADED -> {
                binding.linScanLayout.visibility = View.GONE
                binding.btConfirm.visibility = View.GONE
                binding.tvOrderStatus.text = getString(R.string.loaded)
                changeLabelColor(actionDrawable, R.color.picked_action)
            }

            PARTIAL_LOADED -> {
                binding.linScanLayout.visibility = View.VISIBLE
                binding.btConfirm.visibility = View.VISIBLE
                binding.tvOrderStatus.text = getString(R.string.partial_loaded)
                changeLabelColor(actionDrawable, R.color.partial_action)
            }

            ASSIGNED -> {
                binding.linScanLayout.visibility = View.VISIBLE
                binding.linScanLayout.visibility = View.VISIBLE
                binding.tvOrderStatus.text = getString(R.string.status_assigned)
                changeLabelColor(actionDrawable, R.color.assigned_action)
            }
            ARRIVED -> {
                binding.linScanLayout.visibility = View.GONE
                binding.btConfirm.visibility = View.GONE
                binding.tvOrderStatus.text = getString(R.string.arrived)
                changeLabelColor(actionDrawable, R.color.arrived_action)
            }

            NOT_DELIVERED -> {
                binding.linScanLayout.visibility = View.GONE
                binding.btConfirm.visibility = View.GONE
                binding.tvOrderStatus.text = getString(R.string.not_delivered)
                changeLabelColor(actionDrawable, R.color.not_delivered_action)
            }

            DELIVERED -> {
                binding.linScanLayout.visibility = View.GONE
                binding.btConfirm.visibility = View.GONE
                binding.tvOrderStatus.text = getString(R.string.partia_delivered)
                changeLabelColor(actionDrawable, R.color.partial_action)
            }

           COMPLETED -> {
                binding.linScanLayout.visibility = View.GONE
                binding.btConfirm.visibility = View.GONE
               binding.tvOrderStatus.text = getString(R.string.completed)
               changeLabelColor(actionDrawable, R.color.colorAccent)
            }
        CANCELLED -> {
                binding.linScanLayout.visibility = View.GONE
                binding.btConfirm.visibility = View.GONE
                binding.tvOrderStatus.text = getString(R.string.canceled)
                changeLabelColor(actionDrawable, R.color.cancelled_action)
            }
        }
    }

    private fun changeLabelColor(actionDrawable: Drawable?, actionColorRes: Int) {
        actionDrawable?.let {
            val actionColor = ContextCompat.getColor(requireContext(), actionColorRes)
            val wrappedDrawable = DrawableCompat.wrap(it)
            DrawableCompat.setTint(wrappedDrawable, actionColor)
            binding.tvOrderStatus.background = wrappedDrawable
        }
    }

    private fun observeConfirmOrder() {
        scanPackagesViewModel.confirmStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleConfirmResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleConfirmResult(result: ConfirmOrder) {
        when (result) {
            is ConfirmOrder.Init -> Unit
            is ConfirmOrder.SetLoading -> setLoading(result.loading)
            is ConfirmOrder.SuccessConfirmOrder -> handleSuccessConfirm(result.scanPackageEntity)
            is ConfirmOrder.ErrorConfirmOrder -> requireContext().showErrorAlert(result.error.message)
            is ConfirmOrder.ShowIssueConfirmOrder -> {
                Log.i("error in confirm", result.message)
                requireContext().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentLocation() {
        fusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(requireContext())
        val location = fusedLocationProviderClient.lastLocation
        location.addOnSuccessListener {
            if (it != null) {
                latitude = it.latitude.toString()
                longitude = it.longitude.toString()
                scanPackagesViewModel.getOrderDetails(
                    taskId,
                    latitude.toDouble(),
                    longitude.toDouble()
                )
                Log.i("SCAN_PACKAGE ", latitude)
                Log.i("SCAN_PACKAGE ", longitude)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        getCurrentLocation()
    }

    private fun handleSuccessConfirm(scanPackageEntity: ConfirmOrderEntity) {
        requireContext().showSuccessAlert(scanPackageEntity.message) {
            val resultIntent = Intent()
            requireActivity().setResult(Activity.RESULT_OK, resultIntent)
            requireActivity().finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) {
            Toast.makeText(requireContext(),getString(R.string.error_in_scanning), Toast.LENGTH_LONG).show()

            return
        }
        if (requestCode == BarcodeReaderActivity.BARCODE_READER_ACTIVITY_REQUEST
            && data != null
        ) {
            val barcode =
                data.getParcelableExtra<Barcode>(BarcodeReaderActivity.KEY_CAPTURED_BARCODE)
            if (barcode == null) {
                val barcodeString =
                    data.getStringExtra((BarcodeReaderActivity.KEY_CAPTURED_BARCODE))
                scannedCode = barcodeString!!
                scanPackagesViewModel.scanPackage(ScanPackageRequest(taskId, barcodeString))
//                toast(barcodeString!!)
            } else {
                barcode.let {
                    scanPackagesViewModel.scanPackage(ScanPackageRequest(taskId, it.rawValue))
                    scannedCode = it.rawValue
//                    toast(it.rawValue)
                }
            }
        }
    }



}
