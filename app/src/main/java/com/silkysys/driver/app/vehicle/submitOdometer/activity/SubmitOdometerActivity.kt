package com.silkysys.driver.app.vehicle.submitOdometer.activity
import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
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
import com.silkysys.driver.app.vehicle.submitOdometer.SubmitOdometerViewModel
import com.silkysys.driver.app.vehicle.submitOdometer.SubmitStatus
import com.silkysys.driver.databinding.ActivitySubmitOdometerBinding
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
class SubmitOdometerActivity : BaseActivity(){
    private lateinit var binding: ActivitySubmitOdometerBinding
    private val submitViewModel: SubmitOdometerViewModel by viewModels()
    private var tempUri: Uri? =null
     private  var odometerValue: String? = ""
    private  var odometerUnit: String? =""
    private  var odometerTimeAgo: String? =""
    private lateinit var progressDialog: ProgressDialog
    private var image: MultipartBody.Part? =null
    private lateinit var permissionUtils: PermissionsUtils
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivitySubmitOdometerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog= Constants.getProgressDialog(this)
        permissionUtils = PermissionsUtils(this)
        setOnClicks()
        observeSubmitStatus()
        setValues()
    }
    private fun setValues() {
        binding.customBar.tvBarTitle.text= getString(R.string.odometer)
        odometerValue= intent.getIntExtra("odoValue",0).toString()
        odometerUnit= intent.getStringExtra("odoUnit")
        odometerTimeAgo= intent.getStringExtra("odoTimeAgo")
        binding.tvOdometerUnit.text= odometerUnit
        binding.tvOdometerDetails.append("$odometerValue $odometerUnit ($odometerTimeAgo)")
    }

    private fun observeSubmitStatus() {
        submitViewModel.submitStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleSubmitStatus(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleSubmitStatus(result: SubmitStatus) {
        when(result){
            is SubmitStatus.Init -> Unit
            is SubmitStatus.SuccessSubmit -> handleSuccessSubmit(result.submitOdometerEntity)
            is SubmitStatus.ErrorSubmit -> {
              showErrorAlert(result.response.message)
                submitViewModel.clearStatus()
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

    private fun handleSuccessSubmit(submitOdometerEntity: SubmitOdometerEntity) {
      showSuccessAlert(submitOdometerEntity.message){
            finish()
        }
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
        binding.customBar.ivBack.setOnClickListener {
            finish()
        }
        binding.btSubmitOdometer.setOnClickListener {
            if (validateDescription()) {
                if (tempUri != null&& image != null)
                    submitViewModel.submitOdometerWithImage(
                        binding.etOdometerValue.text.toString().toDouble(),
                        image!!
                    )
                else
                    submitViewModel.submitOdometer(
                        binding.etOdometerValue.text.toString().toDouble())
            }else
            Toast.makeText(applicationContext,getString(R.string.enter_valid_odometer), Toast.LENGTH_LONG).show()

        }
        }
    private fun validateDescription(): Boolean {
        return binding.etOdometerValue.text.toString().isNotEmpty()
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
    private var cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            binding.ivOdometerImage.setImageURI(tempUri)
            successTakePicture(tempUri!!)
        }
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
}