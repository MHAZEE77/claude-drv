package com.silkysys.driver.app.deliverySheet.showDeliverySheet.activity

import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.vision.barcode.Barcode
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.barcodeReader.BarcodeReaderActivity
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.AssignSheetStatus
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.ShowDeliverySheetViewModel
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.ShowDeliveryStatus
import com.silkysys.driver.app.deliverySheet.showDeliverySheet.adapter.DeliverySheetPageAdapter
import com.silkysys.driver.app.utility.BaseActivityWithSideMenu
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.data.deliverySheet.assignSheet.dto.AssignSheetRequest
import com.silkysys.driver.databinding.ActivityDeliverySheetBinding
import com.silkysys.driver.domain.deliverySheet.assignSheet.entity.AssignSheetEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
@AndroidEntryPoint
class DeliverySheetActivity: BaseActivityWithSideMenu() {
    private lateinit var binding: ActivityDeliverySheetBinding
    private lateinit var progressDialog: ProgressDialog
    private lateinit var mediaPlayer: MediaPlayer
    private val showViewModel: ShowDeliverySheetViewModel by viewModels()
    @Inject
    lateinit var savePref: SavePref
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityDeliverySheetBinding.inflate(layoutInflater)
        progressDialog = Constants.getProgressDialog(this)
        observeShow()
        observeAssignSheet()
        setOnClicks()
        setContentView(binding.root)
    }

    private fun observeAssignSheet() {
        showViewModel.assingSheetStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED).
                onEach { result -> handleAssignSheet(result) }.
                launchIn(lifecycleScope)
    }
    private fun handleAssignSheet(result: AssignSheetStatus) {
        when(result){
            is AssignSheetStatus.Init -> Unit
            is AssignSheetStatus.SuccessAssign -> handleSuccessAssign(result.assignSheetEntity)
            is AssignSheetStatus.ErrorAssign ->handleErrorAssign(result.result.message)
            is AssignSheetStatus.SetLoading-> setLoading(result.loading)
            is AssignSheetStatus.ShowAssignError -> {
                Log.i("error in assign", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleErrorAssign(message: String) {
        val vibrator= getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >=26){
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        }else{
            vibrator.vibrate(200)
        }
        mediaPlayer= MediaPlayer.create(applicationContext,R.raw.wrong)
        mediaPlayer.start()
        showErrorAlert(message)
    }

    private fun handleSuccessAssign(assignSheetEntity: AssignSheetEntity) {
        mediaPlayer= MediaPlayer.create(applicationContext,R.raw.correct)
        mediaPlayer.start()
        showSuccessAlert(assignSheetEntity.message) {
            showViewModel.showDeliverySheet()
        }
    }
    private fun observeShow() {
        showViewModel.showDelivery.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result-> handleResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: ShowDeliveryStatus) {
        when(result){
            is ShowDeliveryStatus.Init -> Unit
            is ShowDeliveryStatus.SuccessShow -> handleSuccess(result.canAccept)
            is ShowDeliveryStatus.ErrorShow -> showErrorAlert(result.showDeliverySheetResponse.message)
            is ShowDeliveryStatus.SetLoading -> setLoading(result.loading)
            is ShowDeliveryStatus.ShowError -> {
                Log.i("error in show delivery",result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }
    private fun handleSuccess(canAccept: Int) {
        val adapter = DeliverySheetPageAdapter(canAccept,supportFragmentManager, lifecycle)
        binding.viewpagerMain.adapter = adapter
        // to save selected delivery tab position

        if (savePref.language == "ar")
            binding.viewpagerMain.layoutDirection = View.LAYOUT_DIRECTION_RTL
        else
            binding.viewpagerMain.layoutDirection = View.LAYOUT_DIRECTION_LTR

        if (canAccept == 1) {
            binding.fabAddDeliverySheet.visibility = View.VISIBLE
            val statusArray = arrayOf(
                getString(R.string.status_pending),
                getString(R.string.status_assigned),
                getString(R.string.status_confirmed)
            )
            TabLayoutMediator(binding.tabsMain, binding.viewpagerMain) { tab, position ->
                tab.text = statusArray[position]
            }.attach()
        } else {
            binding.fabAddDeliverySheet.visibility = View.GONE
            val statusArray = arrayOf(getString(R.string.status_assigned), getString(R.string.status_confirmed))
            TabLayoutMediator(binding.tabsMain, binding.viewpagerMain) { tab, position ->
                tab.text = statusArray[position]
            }.attach()
        }

    }
    override fun setToolBarSetting(){
        baseTitle.text=getString(R.string.delivery_sheet)

    }
    private fun setOnClicks() {
        binding.fabAddDeliverySheet.setOnClickListener {
            val launchIntent = BarcodeReaderActivity.getLaunchIntent(this, true, false)
            launchIntent.putExtra("type","addDelivery")
            startActivityForResult(launchIntent, BarcodeReaderActivity.BARCODE_READER_ACTIVITY_REQUEST)
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) {
            Toast.makeText(applicationContext,getString(R.string.error_in_scanning), Toast.LENGTH_LONG).show()

            return
        }
        if (requestCode == BarcodeReaderActivity.BARCODE_READER_ACTIVITY_REQUEST
            && data != null) {
            val barcode = data.getParcelableExtra<Barcode>(BarcodeReaderActivity.KEY_CAPTURED_BARCODE)
            if (barcode == null) {
                val barcodeString= data.getStringExtra((BarcodeReaderActivity.KEY_CAPTURED_BARCODE))
                Toast.makeText(applicationContext,barcodeString!!, Toast.LENGTH_LONG).show()

                setScannedBarcode(barcodeString)
            } else {
                barcode.let {
                    Toast.makeText(applicationContext,it.rawValue, Toast.LENGTH_LONG).show()
                    setScannedBarcode(it.rawValue)
                }
            }
        }
    }

    private fun setScannedBarcode(barcodeString: String) {
        showViewModel.assignDeliverySheet(AssignSheetRequest(barcodeString))
    }

    override fun onResume() {
        super.onResume()
        showViewModel.showDeliverySheet()
        val size = navigationView.menu.getItem(0).subMenu?.size()!!
        for (i in 0 until size) {
            navigationView.menu.getItem(0).subMenu!!.getItem(i).isChecked= false
        }
        navigationView.menu.getItem(1).subMenu!!.getItem(0).isChecked= false
        navigationView.menu.getItem(0).subMenu?.getItem(4)?.isChecked= true
     }
}