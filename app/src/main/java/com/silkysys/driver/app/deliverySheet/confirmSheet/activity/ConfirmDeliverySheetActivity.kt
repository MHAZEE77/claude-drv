package com.silkysys.driver.app.deliverySheet.confirmSheet.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ProgressDialog
import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.vision.barcode.Barcode
import com.google.android.material.snackbar.Snackbar
import com.silkysys.driver.R
import com.silkysys.driver.app.deliverySheet.barcodeReader.BarcodeReaderActivity
import com.silkysys.driver.app.deliverySheet.confirmSheet.ConfirmDeliverySheetViewModel
import com.silkysys.driver.app.deliverySheet.confirmSheet.ConfirmSheetStatus
import com.silkysys.driver.app.deliverySheet.confirmSheet.ShowSheetStatus
import com.silkysys.driver.app.deliverySheet.confirmSheet.adapter.PiecesAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.base.WrappedResponse
import com.silkysys.driver.data.deliverySheet.confirmSheet.dto.ConfirmSheetResponse
import com.silkysys.driver.databinding.ActivityConfirmDeliverySheetBinding
import com.silkysys.driver.domain.deliverySheet.confirmSheet.entity.ConfirmSheetEntity
import com.silkysys.driver.domain.deliverySheet.showOneSheet.entity.ShowSheetEntity
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import com.silkysys.driver.app.utility.SavePref
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.text.NumberFormat
import java.util.*
import javax.inject.Inject
import kotlin.collections.ArrayList

@AndroidEntryPoint
class ConfirmDeliverySheetActivity : BaseActivity() {
    private val confirmViewModel: ConfirmDeliverySheetViewModel by viewModels()
      private lateinit var binding: ActivityConfirmDeliverySheetBinding
    @Inject
    lateinit var savePref: SavePref
    private lateinit var numberFormat: NumberFormat
    // list will send to recyclerview
    private var piecesList: ArrayList<ShowSheetEntity.SheetPieces> = arrayListOf()
    // list will send to the api to confirm it
    private var piecesCodes: MutableSet<String> = mutableSetOf()
    private lateinit var piecesAdapter: PiecesAdapter
     private lateinit var sheetCode: String
     private var scannedItems: Int =0
     private var totalItems: Int =0
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var progressDialog: ProgressDialog
     @SuppressLint("SetTextI18n")
     override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityConfirmDeliverySheetBinding.inflate(layoutInflater)
        progressDialog = Constants.getProgressDialog(this)
        sheetCode= intent.getStringExtra("code").toString()
        confirmViewModel.showSheet(sheetCode)
        binding.customToolBar.tvSheetCode.text= "#".plus(sheetCode)
        numberFormat= NumberFormat.getInstance(Locale(savePref.language))
        observeShow()
        observeConfirmSheet()
        setOnClicks()
        setContentView(binding.root)
    }
    @SuppressLint("UseCompatLoadingForDrawables")
    private fun setOnClicks() {
        binding.customToolBar.ivSheetBack.setOnClickListener {
            finish()
        }
        binding.customToolBar.ivSheetCopy.setOnClickListener {
            val clipManager= getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val codeText= ClipData.newPlainText("text",sheetCode)
            clipManager.setPrimaryClip(codeText)
            Toast.makeText(applicationContext,sheetCode.plus(getString(R.string.code_copied)),Toast.LENGTH_LONG).show()
        }
        binding.btAddPieces.setOnClickListener {
            if (canAddPieceCode()) {
                if (binding.etConfirmBarcode.text.isEmpty()) {
                        binding.etConfirmBarcode.error = getString(R.string.enter_valid_code)
                }else
                    addPiecesToConfirmSheet(binding.etConfirmBarcode.text.toString().trim())
            }
        }
        binding.ivScanPieces.setOnClickListener {
            if (canAddPieceCode()) {
                val launchIntent = BarcodeReaderActivity.getLaunchIntent(this, true, false)
                launchIntent.putExtra("type", "addDelivery")
                startActivityForResult(
                    launchIntent,
                    BarcodeReaderActivity.BARCODE_READER_ACTIVITY_REQUEST
                )
            }
        }
        binding.btConfirm.setOnClickListener {
            confirmViewModel.confirmSheet(sheetCode,piecesCodes)
        }
    }
    private fun canAddPieceCode(): Boolean {
        return if (scannedItems == totalItems){
            showErrorAlert(getString(R.string.you_added_all_pieces))
            return false
        }
            else true
    }

    private fun observeShow(){
        confirmViewModel.showSheetStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleShowSheet(result) }
            .launchIn(lifecycleScope)
    }
    private fun handleShowSheet(result: ShowSheetStatus) {
        when(result){
            is ShowSheetStatus.Init -> Unit
            is ShowSheetStatus.SuccessShowSheet -> handleSuccessShowSheet(result.showSheetEntity)
            is ShowSheetStatus.ErrorShowSheet -> showErrorAlert(result.response.message)
            is ShowSheetStatus.SetLoading -> handleLoading(result.loading)
            is ShowSheetStatus.ShowErrorMessage -> {
                Log.i("error in show sheet",result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
         }
    }

    private fun handleLoading(loading: Boolean) {
        if(loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }
    private fun observeConfirmSheet() {
        confirmViewModel.confirmStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: ConfirmSheetStatus) {
        when(result){
            is ConfirmSheetStatus.Init -> Unit
            is ConfirmSheetStatus.SuccessConfirm -> handleSuccessConfirm(result.confirmSheetEntity)
            is ConfirmSheetStatus.ErrorConfirm -> handleErrorConfirm(result.response)
            is ConfirmSheetStatus.SetConfirmLoading -> handleLoading(result.loading)
            is ConfirmSheetStatus.ShowErrorConfirm -> {
                showErrorAlert(getString(R.string.api_request_error))
                Log.i("error in confirm",result.message)
            }
         }
    }

    private fun handleErrorConfirm(response: WrappedResponse<ConfirmSheetResponse>) {
        val vibrator= getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >=26){
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        }else{
            vibrator.vibrate(200)
        }
        mediaPlayer= MediaPlayer.create(applicationContext,R.raw.wrong)
        mediaPlayer.start()
        showErrorAlert(response.message)
    }
    private fun handleSuccessConfirm(confirmSheetEntity: ConfirmSheetEntity) {
        showSuccessAlert(confirmSheetEntity.message){
            finish()
        }
    }

    @SuppressLint("SetTextI18n", "UseCompatLoadingForDrawables")
    private fun handleSuccessShowSheet(showSheetEntity: ShowSheetEntity) {
         val pieceLabel = if(showSheetEntity.pieces>1)
            getString(R.string.piecesLabel)
        else
            getString(R.string.onePiecesLabel)

        binding.tvConfirmDate.text= showSheetEntity.created_at
        val piecesCount= numberFormat.format(showSheetEntity.pieces)
        binding.tvConfirmPieces.text= piecesCount.toString().plus(pieceLabel)
         if (showSheetEntity.status== "assigned"){
             // hide show views according to status
            binding.btConfirm.visibility =  View.VISIBLE
            binding.linScanLayout.visibility = View.VISIBLE
            binding.linPiecesLayout.visibility = View.GONE
             // set data
             totalItems= showSheetEntity.pieces
             binding.tvConfirmItemsCount.text= "${numberFormat.format(scannedItems)}/${numberFormat.format(totalItems)}"
             binding.tvConfirmStatus.text= getString(R.string.status_assigned)
             binding.tvConfirmStatus.background= getDrawable(R.drawable.assigned_status_bg)
         }else{
             // hide show views according
             // to status
             binding.btConfirm.visibility =  View.GONE
             binding.linScanLayout.visibility = View.GONE
             binding.linPiecesLayout.visibility = View.VISIBLE
             // set data
             binding.tvConfirmStatus.text= getString(R.string.status_confirmed)
             binding.tvConfirmStatus.background= getDrawable(R.drawable.confirmed_status_bg)
             piecesAdapter= PiecesAdapter(showSheetEntity.sheetPieces)
             binding.rvPieces.adapter= piecesAdapter
             binding.rvPieces.layoutManager= LinearLayoutManager(this)
          }
    }
    private fun setSwipeToDelete(){
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0,ItemTouchHelper.LEFT){
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }
             @SuppressLint("SetTextI18n")
             override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val sheetItem= piecesList[viewHolder.adapterPosition]
                val position= viewHolder.adapterPosition
                piecesList.removeAt(position)
                piecesCodes.remove(sheetItem.code)
                piecesAdapter.notifyItemRemoved(position)
                updateRemovingUI()
                 Snackbar.make(binding.rvPieces,sheetItem.code,Snackbar.LENGTH_LONG).setAction(
                    "Undo"
                ){
                     piecesList.add(position,sheetItem)
                     piecesCodes.add(sheetItem.code)
                     piecesAdapter.notifyItemInserted(position)
                     updateAddingUI()
                }.show()
            }
        }).attachToRecyclerView(binding.rvPieces)
    }

    @SuppressLint("SetTextI18n")
    private fun updateAddingUI() {
        if (piecesList.size == 1) {
            binding.linPiecesLayout.visibility = View.VISIBLE
            binding.tvConfirmItemsCount.text = "${numberFormat.format( ++scannedItems)}/${numberFormat.format(totalItems)}"
             binding.btConfirm.isEnabled = true
        }else{
            binding.tvConfirmItemsCount.text = "${numberFormat.format(++scannedItems)}/${numberFormat.format(totalItems)}"
        }
    }

    @SuppressLint("SetTextI18n")
    private fun updateRemovingUI() {
        if (piecesList.size == 0) {
            binding.linPiecesLayout.visibility = View.GONE
            binding.tvConfirmItemsCount.text = "${numberFormat.format(--scannedItems)}/${numberFormat.format(totalItems)}"
            binding.btConfirm.isEnabled = false
        }else{
            binding.tvConfirmItemsCount.text = "${numberFormat.format(--scannedItems)}/${numberFormat.format(totalItems)}"
        }
    }

    @SuppressLint("SetTextI18n")
    private fun addPiecesToConfirmSheet(piecesCode: String) {
        // update ui
        if (!piecesList.contains(ShowSheetEntity.SheetPieces(piecesCode))) {
            // success sound
            mediaPlayer= MediaPlayer.create(applicationContext,R.raw.correct)
            mediaPlayer.start()
            Toast.makeText(applicationContext,piecesCode,Toast.LENGTH_LONG).show()
            binding.linPiecesLayout.visibility = View.VISIBLE
            binding.etConfirmBarcode.setText("")
            binding.tvConfirmItemsCount.text =
                "${numberFormat.format(++scannedItems)}/${numberFormat.format(totalItems)}"
            binding.btConfirm.isEnabled = true
            // add pieces to show adapter and add to list to send to confirm
            // this list to confirm
            piecesCodes.add(piecesCode)
            //this list to show adapter and update recylerView
            piecesList.add(ShowSheetEntity.SheetPieces(piecesCode))
            piecesAdapter = PiecesAdapter(piecesList)
            binding.rvPieces.adapter = piecesAdapter
            binding.rvPieces.layoutManager = LinearLayoutManager(this)
            setSwipeToDelete()
        }else{
            Toast.makeText(applicationContext,piecesCode.plus(getString(R.string.exist)),Toast.LENGTH_LONG).show()

        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) {
            Toast.makeText(applicationContext,getString(R.string.error_in_scanning),Toast.LENGTH_LONG).show()

            return
        }
        if (requestCode == BarcodeReaderActivity.BARCODE_READER_ACTIVITY_REQUEST
            && data != null) {
            val barcode = data.getParcelableExtra<Barcode>(BarcodeReaderActivity.KEY_CAPTURED_BARCODE)
            if (barcode == null) {
                val barcodeString= data.getStringExtra((BarcodeReaderActivity.KEY_CAPTURED_BARCODE))
                addPiecesToConfirmSheet(barcodeString!!)
//                toast(barcodeString!!)
            } else {
                barcode.let {
//                    toast(it.rawValue)
                    addPiecesToConfirmSheet(it.rawValue)
                 }
            }
        }
    }
}