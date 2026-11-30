package com.silkysys.driver.app.authentication.profile.activity

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.TranslateAnimation
import android.webkit.MimeTypeMap
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.changePassword.activity.ChangePasswordActivity
import com.silkysys.driver.app.authentication.profile.ProfileViewModel
import com.silkysys.driver.app.authentication.profile.UpdatePicStatus
import com.silkysys.driver.app.authentication.profile.UserStatus
import com.silkysys.driver.app.authentication.profile.fragment.UpdateImageFragment
import com.silkysys.driver.app.authentication.updateProfile.activity.UpdateProfileActivity
import com.silkysys.driver.app.utility.BaseActivityWithSideMenu
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.PermissionsUtils
 import com.silkysys.driver.domain.authentication.profile.entity.UserEntity
import com.silkysys.driver.domain.authentication.updatePicture.entity.UpdatePictureEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.model.User
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.databinding.ActivityProfileBinding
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
import javax.inject.Inject


@AndroidEntryPoint
class ProfileActivity : BaseActivityWithSideMenu() {
    lateinit var binding: ActivityProfileBinding
    private var personalOpened: Boolean = false
    private var vehicleOpened: Boolean = true
    private lateinit var personalLayout : LinearLayout
    private lateinit var vehicleLayout : LinearLayout
    private lateinit var progressDialog: ProgressDialog
    private lateinit var permissionUtils: PermissionsUtils
    private var updateImageFragment= UpdateImageFragment()
    @Inject
    lateinit var savePref: SavePref
    private val profileViewModel: ProfileViewModel by viewModels()
     override fun onCreate(savedInstanceState: Bundle?) {
         super.onCreate(savedInstanceState)
         binding = ActivityProfileBinding.inflate(layoutInflater)
         setContentView(binding.root)
         progressDialog= Constants.getProgressDialog(this)
         permissionUtils = PermissionsUtils(this)
         personalLayout= binding.linPersonalInfo
         vehicleLayout= binding.linVehicleInfo
         observeGetUser()
         observeUpdate()
         setOnClicks()
     }

    private fun observeGetUser() {
        profileViewModel.userStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: UserStatus) {
        when(result){
            is UserStatus.Init -> Unit
            is UserStatus.SuccessUser -> handleSuccessResult(result.userEntity)
            is UserStatus.ErrorUser -> showErrorAlert(result.userResponse.message)
            is UserStatus.SetLoading -> handleLoading(result.loading)
            is UserStatus.ShowError ->{
                Log.i("Error in GetUser",result.message)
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
    @SuppressLint("SetTextI18n", "SuspiciousIndentation")
    private fun handleSuccessResult(userEntity: UserEntity) {
        // profile
        savePref.user = User(
            userEntity.id, userEntity.username,
            userEntity.firstName, userEntity.lastName,
            userEntity.phone, userEntity.countryCode, userEntity.email,
            userEntity.image, userEntity.address
        )
        binding.tvName.text = userEntity.name
        binding.tvUsername.text = userEntity.username
        binding.tvEmail.text = userEntity.email
        binding.tvAddress.text = userEntity.address
        binding.tvPhone.text = userEntity.countryCode + " " + userEntity.phone
        if (!userEntity.image.isNullOrEmpty()) {
            Glide.with(this).load(userEntity.image)
                .fitCenter()
                .into(binding.userImage)
        }
        userEntity.vehicle?.let {
            binding.linVehicleLayout.visibility = View.VISIBLE
            binding.tvMarker.text = it.maker
            binding.tvModel.text = it.model
            binding.tvLicPlate.text = it.licensePlate
            binding.tvStartDate.text = it.startDate?.split(" ")?.get(0)
            binding.tvEndDate.text = it.endDate?.split(" ")?.get(0)
            binding.tvHanover.text = it.handoverDate?.split(" ")?.get(0)
        } ?: run {
            binding.linVehicleLayout.visibility = View.GONE
        }
    }
    @SuppressLint("SuspiciousIndentation")
    private fun setOnClicks() {
        binding.ivHideShowPersonalInfo.setOnClickListener {
            if (personalOpened) {
                // visibility of view
                binding.ivHideShowPersonalInfo.setImageResource(R.drawable.hide_icon)
                personalLayout.visibility = View.VISIBLE
                val animationSlideDown = AnimationUtils.loadAnimation(this, R.anim.from_top_bottom)
                personalLayout.startAnimation(animationSlideDown)
            } else {
                binding.ivHideShowPersonalInfo.setImageResource(R.drawable.show_icon)
                val animate = TranslateAnimation(0F, personalLayout.width.toFloat(), 0F, 0F)
                animate.duration = 0
                personalLayout.startAnimation(animate)
                personalLayout.visibility = View.GONE
            }
            personalOpened = !personalOpened
        }
        binding.ivHideShowVehicleInfo.setOnClickListener {
            if (vehicleOpened) {
                // visibility of view
                binding.ivHideShowVehicleInfo.setImageResource(R.drawable.hide_icon)
                vehicleLayout.visibility = View.VISIBLE
                val animationSlideDown = AnimationUtils.loadAnimation(this, R.anim.from_top_bottom)
                vehicleLayout.startAnimation(animationSlideDown)
            } else {
                binding.ivHideShowVehicleInfo.setImageResource(R.drawable.show_icon)
                val animate = TranslateAnimation(0F, 0F, 0F, vehicleLayout.height.toFloat())
                animate.duration = 0
                vehicleLayout.startAnimation(animate)
                vehicleLayout.visibility = View.GONE
            }
            vehicleOpened = !vehicleOpened
        }
        binding.tvChangePass.setOnClickListener {
            profileViewModel.clearStatus()
            val i = Intent(this, ChangePasswordActivity::class.java)
            startActivity(i)
        }
        binding.ivEditPic.setOnClickListener {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                if (permissionUtils.isGrantedPermission(permissionUtils.requestPickPermission)){
                    updateImageFragment = UpdateImageFragment()
                    updateImageFragment.show(supportFragmentManager, updateImageFragment.tag)
                } else {
                    permissionUtils.requestPermission(
                        permissionUtils.requestPickPermission,
                        PermissionsUtils.REQUEST_PERMISSIONS_CODE_STORAGE)
                }
            } else {
                if (permissionUtils.isGrantedPermission(permissionUtils.requestPickPermissionAndroid13)){
                    updateImageFragment = UpdateImageFragment()
                    updateImageFragment.show(supportFragmentManager, updateImageFragment.tag)
                } else {
                    permissionUtils.requestPermission(
                        permissionUtils.requestPickPermissionAndroid13,
                        PermissionsUtils.REQUEST_PERMISSIONS_CODE_STORAGE)
                }
            }
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == 1) {
             val imageUri = data?.data
              uploadImage(imageUri)
         }
    }
    override fun onRequestPermissionsResult(requestCode: Int,
                                            permissions: Array<String>,
                                            grantResults: IntArray){
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED &&
            grantResults[1] == PackageManager.PERMISSION_GRANTED) {
            updateImageFragment = UpdateImageFragment()
            updateImageFragment.show(supportFragmentManager,updateImageFragment.tag)
        }
        }
    @SuppressLint("Recycle", "SuspiciousIndentation")
    private fun uploadImage(imageUri: Uri?) {
        binding.userImage.setImageURI(imageUri)
        val fileExt = MimeTypeMap.getFileExtensionFromUrl(imageUri.toString())
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExt)
        val uri = Uri.parse(imageUri.toString())
        val parcelFileDescriptor =
          contentResolver.openFileDescriptor(uri, "r", null) ?: return
        val inputStream = FileInputStream(parcelFileDescriptor.fileDescriptor)
        val fileBody = inputStream.use { it.readBytes() }.toRequestBody(mimeType?.toMediaType())
        val image = MultipartBody.Part.createFormData("image", imageUri.toString(), fileBody)
        profileViewModel.updatePicture(image= image)
    }
    private fun observeUpdate() {
        profileViewModel.updatePicStatus.flowWithLifecycle(
            lifecycle,Lifecycle.State.STARTED
        ).onEach { result -> handleUpdate(result) }
            .launchIn(lifecycleScope)
    }
    private fun handleUpdate(result: UpdatePicStatus) {
        when(result){
            is UpdatePicStatus.Init -> Unit
            is UpdatePicStatus.SuccessUpdate -> handleSuccessUpdate(result.updatePictureEntity)
            is UpdatePicStatus.ErrorUpdate -> showErrorAlert(result.updatePictureResponse.message)
            is UpdatePicStatus.SetLoading -> handleLoading(result.loading)
            is UpdatePicStatus.ShowError -> {
                Log.i("Error in update picture",result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }
    private fun handleSuccessUpdate(updateProfileEntity: UpdatePictureEntity) {
        updateImageFragment.dismiss()
         Glide.with(this).load(updateProfileEntity.image)
             .fitCenter()
             .into(binding.userImage)
    }
    override fun onResume() {
        super.onResume()
        profileViewModel.getUser()
        Constants.unCheckedMenuItems(navigationView)
        navigationView.menu.getItem(1).subMenu?.getItem(0)?.isChecked = true
    }
    override fun setToolBarSetting() {
         baseTitle.text= getString(R.string.profile)
        editProfile.visibility= View.VISIBLE
        editProfile.setOnClickListener {
            profileViewModel.clearStatus()
            val i =  Intent(this, UpdateProfileActivity::class.java)
            startActivity(i)
        }
    }


}