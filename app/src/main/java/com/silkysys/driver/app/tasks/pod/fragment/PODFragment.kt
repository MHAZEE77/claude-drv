package com.silkysys.driver.app.tasks.pod.fragment

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.ProgressDialog
import android.content.ContentResolver
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.location.Location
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
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.collectMoney.CompleteTaskStatus
import com.silkysys.driver.app.tasks.collectMoney.CompleteTaskViewModel
import com.silkysys.driver.app.tasks.collectMoney.PodStatus
import com.silkysys.driver.app.tasks.collectMoney.activity.CompleteTaskActivity
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Constants.ORDER_ID_KEY
import com.silkysys.driver.app.utility.PermissionsUtils
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.app.utility.Utility
import com.silkysys.driver.databinding.FragmentPODBinding
import com.silkysys.driver.domain.tasks.completeTask.entity.CompleteTaskEntity
import com.silkysys.driver.domain.tasks.pod.entity.PodEntity
import com.silkysys.driver.domain.tasks.pod.entity.SelectedPodEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.*
import javax.inject.Inject


@AndroidEntryPoint
class PODFragment : Fragment() {
    private lateinit var progressDialog: ProgressDialog
    private lateinit var binding: FragmentPODBinding
    private val completeTaskViewModel: CompleteTaskViewModel by activityViewModels()
    private var verificationCodeRequired: Boolean = false
    private var idPictureRequired: Boolean = false
    private var signatureRequired: Boolean = false
    private var pictureRequired: Boolean = false
    private var verificationCodeDone: Boolean = false
    private var idPictureDone: Boolean = false
    private var signatureDone: Boolean = false
    private var pictureDone: Boolean = false
    @Inject
    lateinit var savePref: SavePref
    private var correctCode: String = ""
    private var verificationCode: String = ""
    private lateinit var permissionUtils: PermissionsUtils
    private var pictureUri: Uri? = null
    private var idUri: Uri? = null
    private var pictureMultipart: MultipartBody.Part? = null
    private var idMultipart: MultipartBody.Part? = null
    private var signatureMultipart: MultipartBody.Part? = null
    private  var latitude: String="0.0"
    private  var longitude: String= "0.0"
    private var orderId : Int = 0
    private lateinit var currentLocation: Location
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View{
        binding= FragmentPODBinding.inflate(layoutInflater)
        progressDialog= Constants.getProgressDialog(requireActivity())
        binding.podCustomBar.tvBarTitle.text= requireActivity().getString(R.string.pod)
        orderId = requireActivity().intent.getIntExtra(ORDER_ID_KEY,0)
        Log.i(ORDER_ID_KEY, " $orderId")
        completeTaskViewModel.getPodSetting(orderId)
        permissionUtils = PermissionsUtils(requireActivity())
        permissionsValidation()
        observeGetPODs()
        observeCompleteTask()
        setOnClickListener()
        return binding.root
    }


    private var cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                if (pictureUri != null) {
                    pictureDone = true
                    binding.ivPictureDone.setImageURI(pictureUri)
                    binding.ivPictureDone.visibility = View.VISIBLE
                    successTakePicture(pictureUri!!, "pods[picture]")
                    pictureUri = null
                } else {
                    idPictureDone = true
                    binding.ivIdDone.setImageURI(idUri)
                    binding.ivIdDone.visibility = View.VISIBLE
                    successTakePicture(idUri!!, "pods[photo_id]")
                    idUri = null
                }
            }
        }
    @SuppressLint("Recycle", "SuspiciousIndentation")
    private fun successTakePicture(imageUri: Uri, pictureType: String) {
        val bitmap: Bitmap? = getImageBitmap(imageUri)
        val fileExt = MimeTypeMap.getFileExtensionFromUrl(imageUri.toString())
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExt)
        val parcelFileDescriptor =
            requireActivity().contentResolver.openFileDescriptor(getImageUri(bitmap!!)!!, "r", null)?: return
        val inputStream = FileInputStream(parcelFileDescriptor.fileDescriptor)
        val fileBody = inputStream.use { it.readBytes() }.toRequestBody(mimeType?.toMediaType())
        when(pictureType) {
            "pods[picture]" -> pictureMultipart =
                MultipartBody.Part.createFormData(pictureType, imageUri.toString(), fileBody)
            "pods[photo_id]" -> idMultipart =
                MultipartBody.Part.createFormData(pictureType, imageUri.toString(), fileBody)
            "pods[signature]" -> signatureMultipart =
                MultipartBody.Part.createFormData(pictureType, imageUri.toString(), fileBody)
        }
    }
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
    private fun takeTaskPicture(pictureType: String){
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){
//            if(permissionUtils.isGrantedPermission(permissionUtils.requestStoragePermission)) {
                if (pictureType == "picture") {
                    pictureUri = FileProvider.getUriForFile(requireContext(),"com.silkysys.driver.provider", createImageFile(pictureType))
                    cameraLauncher.launch(pictureUri)
                }else{
                    idUri = FileProvider.getUriForFile(requireContext(),"com.silkysys.driver.provider", createImageFile(pictureType))
                    cameraLauncher.launch(idUri)
                }
            }
    private fun createImageFile(pictureType: String): File {
        val storageDir= requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(pictureType,".jpg",storageDir)
    }
    private fun permissionsValidation() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            if (permissionUtils.isGrantedPermission(permissionUtils.requestStoragePermission)) {
                return
            } else {
                permissionUtils.requestPermission(
                    permissionUtils.requestStoragePermission,
                    PermissionsUtils.REQUEST_PERMISSIONS_CODE_STORAGE
                )
            }
        } else {
            if (permissionUtils.isGrantedPermission(permissionUtils.requestStoragePermissionAndroid13)) {
                    return
                } else {
                    permissionUtils.requestPermission(
                        permissionUtils.requestStoragePermissionAndroid13,
                        PermissionsUtils.REQUEST_PERMISSIONS_CODE_STORAGE
                    )
                }
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun setOnClickListener() {
        binding.podCustomBar.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.verificationCard.setOnClickListener {
            val verificationDialog= Dialog(requireContext())
            verificationDialog.setContentView(R.layout.verification_dialog)
            val verifyButton: Button= verificationDialog.findViewById(R.id.bt_verify)
            val verifyCode: EditText= verificationDialog.findViewById(R.id.et_codeInDialog)
            verifyButton.setOnClickListener {
                if (verifyCode.text.toString()==  correctCode && verifyCode.text.toString().isNotEmpty()){
                    verificationCode= verifyCode.text.toString().trim()
                    binding.ivCodeDone.visibility= View.VISIBLE
                    verificationCodeDone= true
                    verificationDialog.dismiss()
                }else{
                    verifyCode.error= getString(R.string.enter_valid_code)
                    binding.ivCodeDone.visibility= View.INVISIBLE
                }
            }
            // open in animation
            verificationDialog.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT)
            verificationDialog.window?.attributes?.windowAnimations = R.style.animation
            verificationDialog.show()
        }
        binding.idCard.setOnClickListener {
            takeTaskPicture("photo_id")
        }
        binding.pictureCard.setOnClickListener {
            takeTaskPicture("picture")
        }
        binding.signatureCard.setOnClickListener {
        val signaturePop= Dialog(requireContext())
            signaturePop.setContentView(R.layout.signature_pop_up)
            val completeButton: Button= signaturePop.findViewById(R.id.bt_completeSignature)
            val cancelButton: Button= signaturePop.findViewById(R.id.bt_cancelSignature)
            val captureSignatureView: CaptureSignatureView = signaturePop.findViewById(R.id.captureSignatureView)
            completeButton.setOnClickListener {
                 val byteArray =  captureSignatureView.getBytes(20)
                byteArray?.let {
                    val absolutePath = createFileFromByteBitmap(it)
                    if (absolutePath == null) {
                        Toast.makeText(context,getString(R.string.error_signature_can_not_saved),
                            Toast.LENGTH_LONG).show()

                    } else {
                        signatureDone= true
                        val signatureBitmap = BitmapFactory.decodeByteArray(it, 0, it.size)
                        successTakePicture(getImageUri(signatureBitmap)!!,"pods[signature]")
                        binding.ivSignatureDone.setImageBitmap(signatureBitmap)
                        binding.ivSignatureDone.visibility= View.VISIBLE
                        signaturePop.dismiss()
                    }
                }
            }
            cancelButton.setOnClickListener {
                captureSignatureView.ClearCanvas()
            }
            val window= signaturePop.window!!
            window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT)
            signaturePop.show()
        }

        binding.btPodNext.setOnClickListener {
            if (validatePod()){
                    completeTaskViewModel.completeTask(
                        orderId, Utility.getCurrentDateTime(),verificationCode,
                        signatureMultipart,
                        pictureMultipart,
                        idMultipart,
                        latitude,
                        longitude)
            }
        }
    }
    @SuppressLint("MissingPermission")
    private fun getCurrentLocation(){
        fusedLocationProviderClient =  LocationServices.getFusedLocationProviderClient(requireActivity())
        val location = fusedLocationProviderClient.lastLocation
        location.addOnSuccessListener {
            if (it != null) {
                currentLocation = it
                latitude = currentLocation.latitude.toString()
                longitude = currentLocation.longitude.toString()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        getCurrentLocation()
    }

    private fun createFileFromByteBitmap(byteArray: ByteArray): String? {
        val file = (createImageFile("signature"))
        val fos = FileOutputStream(file)
        fos.write(byteArray)
        fos.flush()
        fos.close()
        return file.absolutePath
    }

    @SuppressLint("SuspiciousIndentation")
    private fun validatePod(): Boolean {
        var codeValidated = true
        var idPictureValidated = true
        var taskPictureValidated = true
        var signatureValidated = true
        if (verificationCodeRequired) {
            codeValidated = if (verificationCodeDone) true
            else {
                Toast.makeText(context,getString(R.string.please_enter_the_code),Toast.LENGTH_LONG).show()

                false
            }
        }
        if (idPictureRequired) {
            idPictureValidated = if (idPictureDone) true
            else {
                Toast.makeText(context,getString(R.string.please_take_id_picture),Toast.LENGTH_LONG).show()

                false
            }
        }
        if (pictureRequired) {
            taskPictureValidated = if (pictureDone) true
            else {
                Toast.makeText(context,getString(R.string.please_take_a_picture),Toast.LENGTH_LONG).show()

                false
            }
        }
        if (signatureRequired) {
            signatureValidated = if (signatureDone) true
            else {
                Toast.makeText(context,getString(R.string.please_take_a_signature),Toast.LENGTH_LONG).show()

                false
            }
        }
        return (codeValidated && idPictureValidated && taskPictureValidated && signatureValidated)
    }

    private fun observeGetPODs() {
        completeTaskViewModel.podStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleComplete(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleComplete(result: PodStatus) {
        when (result) {
            is PodStatus.Init -> Unit
            is PodStatus.SuccessPod -> handleSuccessPodSetting(result.podEntity)
            is PodStatus.ErrorPod -> requireActivity().showErrorAlert(result.podResponse.message)
            is PodStatus.SetPodLoading -> {
                Log.d("POD-Fragment", "Loading = ${result.loading}")
                handleLoading(result.loading)
            }

            is PodStatus.ShowPodError -> {
                Log.i("error in getPod setting", result.message)
                requireActivity().showErrorAlert(result.message)
            }
        }
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    private fun observeCompleteTask() {
        completeTaskViewModel.completeTaskStatus.flowWithLifecycle(
            lifecycle,
            Lifecycle.State.STARTED
        )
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
            savePref.apply {
                tripIdPref = completeTaskEntity.tripId
                orderIdPref = 0
                hasOrderArrived = false
                tripCompleted = completeTaskEntity.tripId==0
            }
           Log.e("POD-Fragment", "tripId: ${savePref.tripIdPref}")
           Log.e("POD-Fragment", "orderIdPref: ${savePref.orderIdPref}")
           Log.e("POD-Fragment", "hasOrderArrived: ${savePref.hasOrderArrived}")
           Log.e("POD-Fragment", "tripCompleted: ${savePref.hasOrderArrived}")
           requireActivity().finish()
       }
    }

    private fun handleSuccessPodSetting(podEntity: PodEntity) {
        Log.d("POD-Fragment", "handleSuccessPodSetting: $podEntity")
        Log.d("POD-Fragment", "Handle Loading: ${progressDialog.isShowing}")
        for (podItem in podEntity.Pods) {
//         required = > 2
//          optional => 1
//          hide view => 0
            when (podItem.type) {
                "otp_code" -> {
                    when (podItem.required) {
                        0 -> binding.verificationCard.visibility = View.GONE
                        1 -> {
                            binding.verificationCard.visibility = View.VISIBLE
                            binding.ivCodeRequired.visibility = View.INVISIBLE
                            correctCode = podItem.value!!
                            verificationCodeRequired = false
                        }
                        2 -> {
                            binding.verificationCard.visibility = View.VISIBLE
                            binding.ivCodeRequired.visibility = View.VISIBLE
                            correctCode = podItem.value!!
                            verificationCodeRequired = true
                        }
                    }
                }
                "photo_id" -> {
                    when (podItem.required) {
                        0 -> binding.idCard.visibility = View.GONE
                        1 -> {
                            binding.idCard.visibility = View.VISIBLE
                            binding.ivIdRequired.visibility = View.INVISIBLE
                            idPictureRequired = false
                        }

                        2 -> {
                            binding.idCard.visibility = View.VISIBLE
                            binding.ivIdRequired.visibility = View.VISIBLE
                            idPictureRequired = true
                        }
                    }
                }

                "signature" -> {
                    when (podItem.required) {
                        0 -> binding.signatureCard.visibility = View.GONE
                        1 -> {
                            binding.signatureCard.visibility = View.VISIBLE
                            binding.ivSignatureRequired.visibility = View.INVISIBLE
                            signatureRequired = false
                        }

                        2 -> {
                            binding.signatureCard.visibility = View.VISIBLE
                            binding.ivSignatureRequired.visibility = View.VISIBLE
                            signatureRequired = true
                        }
                    }
                }

                "picture" -> {
                    when (podItem.required) {
                        0 -> binding.pictureCard.visibility = View.GONE
                        1 -> {
                            binding.pictureCard.visibility = View.VISIBLE
                            binding.ivPictureRequired.visibility = View.INVISIBLE
                            pictureRequired = false
                        }

                        2 -> {
                            binding.pictureCard.visibility = View.VISIBLE
                            binding.ivPictureRequired.visibility = View.VISIBLE
                            pictureRequired = true
                        }
                    }
                }
            }
        }
    }

}