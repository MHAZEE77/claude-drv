package com.silkysys.driver.app.authentication.updateProfile.activity

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.updateProfile.UpdateProfileViewModel
import com.silkysys.driver.app.authentication.updateProfile.UpdateStatus
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.authentication.updateProfile.dto.UpdateProfileRequest
import com.silkysys.driver.domain.authentication.updateProfile.entity.UpdateProfileEntity
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.databinding.ActivityUpdateProfileBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class UpdateProfileActivity : BaseActivity() {
    @Inject
    lateinit var savePref: SavePref
    lateinit var binding: ActivityUpdateProfileBinding
    private var phoneValid: Boolean= true
    private val updateProfileViewModel: UpdateProfileViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityUpdateProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        progressDialog= Constants.getProgressDialog(this)
        setUserValues()
        setOnClick()
        observeUpdate()
    }
    private fun observeUpdate() {
        updateProfileViewModel.updateStatus.flowWithLifecycle(
            lifecycle,Lifecycle.State.STARTED
        ).onEach { result -> handleUpdate(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleUpdate(result: UpdateStatus) {
        when(result){
         is UpdateStatus.Init -> Unit
         is UpdateStatus.SuccessUpdate -> handleSuccessUpdate(result.updateProfileEntity)
         is UpdateStatus.ErrorUpdate -> showErrorAlert(result.updateProfileResponse.message)
         is UpdateStatus.SetLoading -> handleLoading(result.loading)
         is UpdateStatus.ShowError -> {
             Log.i("Error in update profile",result.message)
             showErrorAlert(getString(R.string.api_request_error))
            }
        }
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progressDialog.show()
        else
            progressDialog.dismiss()
    }

    private fun handleSuccessUpdate(updateProfileEntity: UpdateProfileEntity) {
         showSuccessAlert(updateProfileEntity.message){
            finish()
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun setUserValues() {
         if (savePref.user!=null){
            binding.etUserName.setText(savePref.user!!.username)
            binding.etAddress.setText(savePref.user!!.address)
            binding.etEmail.setText(savePref.user!!.email)
            binding.etFirstName.setText(savePref.user!!.first_name)
            binding.etLastName.setText(savePref.user!!.last_name)
            binding.etPhone.setText(savePref.user!!.phone)
            if(!savePref.user!!.countryCode.isNullOrEmpty())
            binding.ccpPhone.setCountryForPhoneCode(savePref.user!!.countryCode!!.toInt())
        }
    }

    private fun validateDate(): Boolean {
        if(binding.etUserName.text.isEmpty()) {
            binding.etUserName.error = getString(R.string.enter_valid_user_name)
            return false
        }
        if(binding.etFirstName.text.isEmpty()) {
            binding.etFirstName.error = getString(R.string.enter_valid_name)
            return false
        }
        if(binding.etLastName.text.isEmpty()) {
            binding.etLastName.error = getString(R.string.enter_valid_name)
            return false
        }
        if(binding.etPhone.text.isEmpty() || !phoneValid) {
            binding.tvValidity.text= getString(R.string.enter_valid_phone)
            binding.tvValidity.setTextColor( ContextCompat.getColor(this,R.color.red))
            return false
        }
        if(binding.etAddress.text.isEmpty()) {
            binding.etAddress.error = getString(R.string.enter_valid_address)
            return false
        }
        return true
    }

    private fun setOnClick() {
        binding.ivBackProfile.setOnClickListener {
            finish()
        }
        binding.ccpPhone.registerCarrierNumberEditText(binding.etPhone)
         binding.ccpPhone.setPhoneNumberValidityChangeListener { isValidNumber ->
            if (isValidNumber){
                phoneValid= true
                binding.tvValidity.setTextColor( ContextCompat.getColor(this,R.color.colorAccent))
                binding.tvValidity.text= getString(R.string.valid_number)
                binding.etPhone.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.ic_valid,0)
            }else {
                phoneValid= false
                binding.tvValidity.setTextColor(ContextCompat.getColor(this,R.color.red))
                binding.tvValidity.text= getString(R.string.invalid_number)
                binding.etPhone.setCompoundDrawablesWithIntrinsicBounds(0,0,R.drawable.ic_invalid,0)
            }
        }
        binding.btSave.setOnClickListener {
            if (validateDate()){
                updateProfileViewModel.updateProfile(UpdateProfileRequest(
                    binding.etUserName.text.toString(),
                    binding.etAddress.text.toString(),
                    binding.etPhone.text.toString(),
                    binding.etFirstName.text.toString(),
                    binding.etLastName.text.toString(),
                    binding.ccpPhone.selectedCountryCode,
                    binding.ccpPhone.selectedCountryNameCode.lowercase(Locale.getDefault())
                ))
            }
        }
    }
}