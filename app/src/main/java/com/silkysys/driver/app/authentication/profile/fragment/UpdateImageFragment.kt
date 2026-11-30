package com.silkysys.driver.app.authentication.profile.fragment

import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.profile.ProfileViewModel
import com.silkysys.driver.app.utility.PermissionsUtils
import com.silkysys.driver.databinding.FragmentUpdateImageBinding
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream
class UpdateImageFragment : BottomSheetDialogFragment() {
    lateinit var binding: FragmentUpdateImageBinding
    private lateinit var permissionUtils: PermissionsUtils
    private val profileViewModel: ProfileViewModel by activityViewModels()
    private var tempUri:Uri? =null
    private lateinit var image: MultipartBody.Part
    private var cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            successTakePicture(tempUri!!)
        }
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View{
        binding= FragmentUpdateImageBinding.inflate(layoutInflater)
        permissionUtils = PermissionsUtils(requireActivity())
        setOnClicks()
        return binding.root
    }
    override fun getTheme(): Int {
        return R.style.AppBottomSheetDialogTheme
    }
    private fun setOnClicks() {
        binding.linTakePicture.setOnClickListener {
//          capture picture
            takePicture()
        }
//          pick from gallery
        binding.linChoosePicture.setOnClickListener {
            pickFromGallery()
        }
    }
    private fun pickFromGallery() {
                profileViewModel.clearStatus()
                val gallery = Intent(
                    Intent.ACTION_PICK,
                    MediaStore.Images.Media.INTERNAL_CONTENT_URI)
                requireActivity().startActivityForResult(gallery, 1)
    }

    private fun takePicture() {
                tempUri = FileProvider.getUriForFile(requireContext(),
                "com.silkysys.driver.provider",
                createImageFile())
            cameraLauncher.launch(tempUri)
    }
    @SuppressLint("Recycle")
    private fun successTakePicture(imageUri: Uri) {
        val bitmap: Bitmap? = getImageBitmap(imageUri)
        val fileExt = MimeTypeMap.getFileExtensionFromUrl(imageUri.toString())
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExt)
        val parcelFileDescriptor =
            requireActivity().contentResolver.openFileDescriptor(getImageUri(bitmap!!)!!, "r", null)?: return
        val inputStream = FileInputStream(parcelFileDescriptor.fileDescriptor)
        val fileBody = inputStream.use { it.readBytes() }.toRequestBody(mimeType?.toMediaType())
        image = MultipartBody.Part.createFormData("image", imageUri.toString(), fileBody)
        profileViewModel.updatePicture(image= image)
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
            val contentResolver =requireActivity().contentResolver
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
    private fun createImageFile(): File {
        val storageDir= requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("user_picture",".jpg",storageDir)
    }
}