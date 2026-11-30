package com.silkysys.driver.app.reportIssue.submitReport.fragment

import android.Manifest
import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.ContentResolver
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.silkysys.driver.R
import com.silkysys.driver.app.reportIssue.submitReport.SubmitReportViewModel
import com.silkysys.driver.app.reportIssue.submitReport.SubmitStatus
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.PermissionsUtils
import com.silkysys.driver.databinding.FragmentSubmitReportBinding
import com.silkysys.driver.domain.reportIssue.submitReport.entity.SubmitReportEntity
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
import java.io.OutputStream
import java.util.*


@AndroidEntryPoint
class SubmitReportFragment : Fragment() {
    private lateinit var binding: FragmentSubmitReportBinding
    private val submitReportViewModel: SubmitReportViewModel by viewModels()
    private val args: SubmitReportFragmentArgs by navArgs()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var permissionUtils: PermissionsUtils
    private var tempUri:Uri? =null
    private var issueId: Int = 0
    private  var image: MultipartBody.Part? =null
    private var cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            binding.ivReportImage.setImageURI(tempUri)
            successTakePicture(tempUri!!)
        }
    }
     @SuppressLint("ResourceAsColor")
     override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        binding = FragmentSubmitReportBinding.inflate(layoutInflater, container, false)
         progressDialog= Constants.getProgressDialog(requireActivity())
         permissionUtils = PermissionsUtils(requireActivity())

         issueId= args.reportId
        setOnClicks()
        observeSubmitReport()
        return binding.root
    }
    private fun setOnClicks() {
        binding.ivTakeReportImage.setOnClickListener {
                takeReportPicture()
        }
        binding.ivCaptureAgain.setOnClickListener {
            takeReportPicture()
        }
        binding.ivDeleteImage.setOnClickListener {
                tempUri=null
                binding.rlReportImage.visibility = View.GONE
                binding.rlTakeReportImage.visibility = View.VISIBLE
        }
        binding.btSubmitReport.setOnClickListener {
            if (validateDescription()) {
                if (tempUri != null && image != null )
                    submitReportViewModel.submitReportWithPicture(
                        issueId,
                        binding.etReportDescription.text.toString(),
                        image!!
                    )
                else
                    submitReportViewModel.submitReportWithoutPicture(
                        issueId,
                        binding.etReportDescription.text.toString()
                    )
            } else
                Toast.makeText(
                    context,
                    getString(R.string.enter_valid_description),
                    Toast.LENGTH_LONG
                ).show()

        }
    }

    private fun validateDescription(): Boolean {
        return binding.etReportDescription.text.toString().isNotEmpty()
    }

    private fun observeSubmitReport() {
        submitReportViewModel.submitStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleStatus(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleStatus(result: SubmitStatus) {
        when(result){
            is SubmitStatus.Init -> Unit
            is SubmitStatus.SuccessSubmit -> handleSuccessSubmit(result.submitReportEntity)
            is SubmitStatus.ErrorSubmit -> requireActivity().showErrorAlert(result.submitReportResponse.message)
            is SubmitStatus.SetLoading -> handleLoading(result.loading)
            is SubmitStatus.ShowError -> {
                Log.i("error in submit report",result.message)
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleSuccessSubmit(submitReportEntity: SubmitReportEntity) {
        submitReportViewModel.clearSubmitStatus()
        requireActivity().showSuccessAlert(submitReportEntity.message){
            findNavController().navigate(R.id.action_submitReportFragment_to_reportsHistoryFragment)
        }
    }
    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }
    private fun getImageUri(inImage: Bitmap): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val bytes = ByteArrayOutputStream()
            inImage.compress(Bitmap.CompressFormat.JPEG, 1, bytes)
            val path = MediaStore.Images.Media.insertImage(
                requireActivity().contentResolver,
                inImage,
                "Title",
                null
            )
            return Uri.parse(path)
        } else {
            val filename = "IMG_${System.currentTimeMillis()}.jpg"
            var fos: OutputStream? = null
            var imageUri: Uri? = null
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val contentResolver = requireContext().contentResolver
            contentResolver.also { resolver ->
                imageUri =
                    resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                fos = imageUri.let { resolver.openOutputStream(it!!) }
            }
            fos?.use { inImage.compress(Bitmap.CompressFormat.JPEG, 1, it) }
            contentValues.clear()
            contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
            contentResolver.update(imageUri!!, contentValues, null, null)
            return imageUri
        }
    }

    @SuppressLint("Recycle", "SuspiciousIndentation")
    private fun successTakePicture(imageUri: Uri) {
        binding.rlTakeReportImage.visibility= View.GONE
        binding.rlReportImage.visibility= View.VISIBLE
        val bitmap: Bitmap? = getImageBitmap(imageUri)
        val fileExt = MimeTypeMap.getFileExtensionFromUrl(imageUri.toString())
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExt)
          val parcelFileDescriptor =
            requireActivity().contentResolver.openFileDescriptor(getImageUri(bitmap!!)!!, "r", null)?: return
        val inputStream = FileInputStream(parcelFileDescriptor.fileDescriptor)
        val fileBody = inputStream.use { it.readBytes() }.toRequestBody(mimeType?.toMediaType())
        image = MultipartBody.Part.createFormData("image", imageUri.toString(), fileBody)
    }

    @SuppressLint("SuspiciousIndentation")
    private fun getImageBitmap(imageUri: Uri): Bitmap? {
        var bitmap: Bitmap?=null
        val contentResolver: ContentResolver = requireActivity().contentResolver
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
    private fun takeReportPicture(){
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){
            if(permissionUtils.isGrantedPermission(permissionUtils.requestStoragePermission)) {
                    tempUri = FileProvider.getUriForFile(
                        requireContext(),
                        "com.silkysys.driver.provider",
                        createImageFile()
                    )
                    cameraLauncher.launch(tempUri)
                } else
                    permissionUtils.requestPermission(permissionUtils.requestStoragePermission,PermissionsUtils.REQUEST_PERMISSIONS_CODE_STORAGE)
            }else if(permissionUtils.isGrantedPermission(permissionUtils.requestStoragePermissionAndroid13)){
                tempUri = FileProvider.getUriForFile(requireContext(),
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
    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()
        binding.bar.tvBarTitle.text=getString(R.string.submitting_issue)
        binding.bar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }
    private fun createImageFile(): File {
        val storageDir= requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("user_picture",".jpg",storageDir)
    }
}