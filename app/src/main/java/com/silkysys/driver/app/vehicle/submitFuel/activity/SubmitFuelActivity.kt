package com.silkysys.driver.app.vehicle.submitFuel.activity

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.PersistableBundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.silkysys.driver.R
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.PermissionsUtils
import com.silkysys.driver.app.utility.Utility
import com.silkysys.driver.app.vehicle.submitFuel.SubmitFuelViewModel
import com.silkysys.driver.app.vehicle.submitFuel.SubmitStatus
import com.silkysys.driver.app.vehicle.submitOdometer.SubmitOdometerViewModel
import com.silkysys.driver.databinding.ActivitySubmitFuelBinding
import com.silkysys.driver.databinding.ActivitySubmitOdometerBinding
import com.silkysys.driver.domain.vehicle.submitFuel.entity.SubmitFuelEntity
import com.silkysys.driver.domain.vehicle.submitOdometer.entity.SubmitOdometerEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream

@AndroidEntryPoint
class SubmitFuelActivity : BaseActivity() {

    lateinit var binding: ActivitySubmitFuelBinding
    private val submitFuelViewModel: SubmitFuelViewModel by viewModels()
    private var tempUri: Uri? =null
    private  var fuelValue: Double = 0.0
    private  var fuelUnit: Double =0.0
    private  var fuelTimeAgo: String? =""
    private lateinit var progressDialog: ProgressDialog
    private var image: MultipartBody.Part? =null
    private lateinit var permissionUtils: PermissionsUtils
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivitySubmitFuelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog= Constants.getProgressDialog(this)
        permissionUtils = PermissionsUtils(this)
        setOnClicks()
        observeSubmitStatus()
        setValues()
    }
    private var cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            binding.ivFuelImage.setImageURI(tempUri)
            successTakePicture(tempUri!!)
        }
    }
    private fun setValues() {
        binding.bar.tvBarTitle.text= getString(R.string.fuel)
        fuelValue= intent.getDoubleExtra("fuelValue",0.0)
        fuelUnit= intent.getDoubleExtra("fuelUnit",0.0)
        fuelTimeAgo= intent.getStringExtra("fuelTimeAgo")
        binding.tvOdometerUnit.text= fuelUnit.toString()
        binding.tvOdometerDetails.append("$fuelValue ($fuelTimeAgo)")
    }
    private fun takeReportPicture(){
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){
            if(permissionUtils.isGrantedPermission(permissionUtils.requestStoragePermission)) {
                tempUri = FileProvider.getUriForFile(
                    this,
                    "com.silkysys.driver.provider",
                    createImageFile()
                )
                cameraLauncher.launch(tempUri)
            }else
                permissionUtils.requestPermission(
                    permissionUtils.requestStoragePermission,
                    PermissionsUtils.REQUEST_PERMISSIONS_CODE_STORAGE
                )
        }else if(permissionUtils.isGrantedPermission(permissionUtils.requestStoragePermissionAndroid13)){
            tempUri = FileProvider.getUriForFile(this,
                "com.silkysys.driver.provider",
                createImageFile()
            )
            cameraLauncher.launch(tempUri)
        } else
            permissionUtils.requestPermission(
                permissionUtils.requestStoragePermissionAndroid13,
                PermissionsUtils.REQUEST_PERMISSIONS_CODE_STORAGE
            )
    }
    private fun createImageFile(): File {
        val storageDir= getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("user_picture",".jpg",storageDir)
    }
    @SuppressLint("Recycle", "SuspiciousIndentation")
    private fun successTakePicture(imageUri: Uri) {
        binding.rlTakeOdometerImage.visibility= View.GONE
        binding.rlOdometerImage.visibility= View.VISIBLE
        val bitmap: Bitmap? = getImageBitmap(imageUri)
        val fileExt = MimeTypeMap.getFileExtensionFromUrl(imageUri.toString())
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExt)
        val parcelFileDescriptor =
            contentResolver.openFileDescriptor(getImageUri(bitmap!!)!!, "r", null)?: return
        val inputStream = FileInputStream(parcelFileDescriptor.fileDescriptor)
        val fileBody = inputStream.use { it.readBytes() }.toRequestBody(mimeType?.toMediaType())
        // we get image to send to the api (multi part)
        image = MultipartBody.Part.createFormData("image", imageUri.toString(), fileBody)
    }
    private fun getImageBitmap(imageUri: Uri): Bitmap? {
        var bitmap: Bitmap?=null
        val contentResolver: ContentResolver = contentResolver
        try {
            bitmap = if (Build.VERSION.SDK_INT < 28) {
                MediaStore.Images.Media.getBitmap(contentResolver, imageUri)
            } else {
                val source: ImageDecoder.Source =
                    ImageDecoder.createSource(contentResolver, imageUri)
                ImageDecoder.decodeBitmap(source)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return bitmap
    }
    private fun getImageUri(inImage: Bitmap): Uri? {
        val bytes = ByteArrayOutputStream()
        inImage.compress(Bitmap.CompressFormat.JPEG, 1, bytes)
        val path = MediaStore.Images.Media.insertImage(contentResolver, inImage, "Title", null)
        return Uri.parse(path)
    }
    private fun validateDescription(): Boolean {
        return binding.etFuelLevel.text.toString().isNotEmpty()
    }
    private fun setOnClicks() {
        binding.ivTakeOdometerImage.setOnClickListener {
            takeReportPicture()
        }
        binding.ivCaptureAgain.setOnClickListener {
            takeReportPicture()
        }
        binding.ivDeleteImage.setOnClickListener {
            tempUri=null
            binding.rlOdometerImage.visibility = View.GONE
            binding.rlTakeOdometerImage.visibility = View.VISIBLE
        }
        binding.bar.ivBack.setOnClickListener {
            finish()
        }
        binding.btSubmitOdometer.setOnClickListener {
            if (validateDescription()) {
                if (tempUri != null&& image != null)
                    submitFuelViewModel.submitFuelWithImage(
                        Utility.getCurrentDateTime(),
                        binding.etFuelLevel.text.toString().toDouble(),
                        binding.etMillage.text.toString().toDouble(),
                        fuelValue,
                        binding.etFuelPrice.text.toString().toDouble(),
                        image!!
                    )
                else
                    submitFuelViewModel.submitFuel(
                        Utility.getCurrentDateTime(),
                             binding.etFuelLevel.text.toString().toDouble(),
                             binding.etMillage.text.toString().toDouble(),
                            fuelValue,
                            binding.etFuelPrice.text.toString().toDouble())
            }else
            Toast.makeText(applicationContext,getString(R.string.enter_valid_odometer), Toast.LENGTH_LONG).show()

        }
    }
    private fun observeSubmitStatus() {
        submitFuelViewModel.submitStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleSubmitStatus(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleSubmitStatus(result: SubmitStatus) {
        when(result){
            is SubmitStatus.Init -> Unit
            is SubmitStatus.SuccessSubmit -> handleSuccessSubmit(result.submitFuelEntity)
            is SubmitStatus.ErrorSubmit -> {
                showErrorAlert(result.response.message)
                submitFuelViewModel.clearStatus()
            }
            is SubmitStatus.SetLoading -> setLoading(result.loading)
            is SubmitStatus.ShowError -> {
                Log.i("error in submit", result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        if(loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    private fun handleSuccessSubmit(submitFuelEntity: SubmitFuelEntity) {
        showSuccessAlert(submitFuelEntity.message){
            finish()
        }
    }

}