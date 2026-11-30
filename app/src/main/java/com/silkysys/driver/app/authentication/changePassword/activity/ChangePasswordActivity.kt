package com.silkysys.driver.app.authentication.changePassword.activity

import android.app.ProgressDialog
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.changePassword.ChangePasswordViewModel
import com.silkysys.driver.app.authentication.changePassword.ChangeStatus
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.authentication.changePassword.dto.ChangePasswordRequest
import com.silkysys.driver.databinding.ActivityChangePasswordBinding
import com.silkysys.driver.domain.authentication.changePassword.entity.ChangePasswordEntity
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import com.silkysys.driver.app.utility.SavePref
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class ChangePasswordActivity : BaseActivity() {
    private val changePasswordViewModel: ChangePasswordViewModel by viewModels()
    @Inject
    lateinit var savePref: SavePref
    private lateinit var progressDialog: ProgressDialog
    lateinit var binding: ActivityChangePasswordBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityChangePasswordBinding.inflate(layoutInflater)
        progressDialog= Constants.getProgressDialog(this)
        setContentView(binding.root)
        setOnClicks()
        observeChangePassword()
    }
    private fun observeChangePassword() {
        changePasswordViewModel.changeStatus.flowWithLifecycle(lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleState(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleState(result: ChangeStatus) {
        when(result){
            is ChangeStatus.Init -> Unit
            is ChangeStatus.SuccessChange -> handleSuccessChange(result.changePasswordEntity)
            is ChangeStatus.ErrorChange -> showErrorAlert(result.changePasswordResponse.message)
            is ChangeStatus.SetLoading -> handleLoading(result.loading)
            is ChangeStatus.ShowError -> {
                Log.i("Error in ChangePassword", result.message)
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
    private fun handleSuccessChange(changePasswordEntity: ChangePasswordEntity) {
        showSuccessAlert(changePasswordEntity.message){
            finish()
        }
    }
    private fun setOnClicks() {
        binding.ivBackProfile.setOnClickListener {
            finish()
        }
        binding.btnShowPassword.setOnCheckedChangeListener() { _,isChecked ->
            if (isChecked){
                binding.etCurrentPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
            }else{
                binding.etCurrentPassword.transformationMethod=
                    PasswordTransformationMethod.getInstance()
            }
        }
        binding.btnShowNewPass.setOnCheckedChangeListener() { _,isChecked ->
            if (isChecked){
                binding.etNewPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
            }else{
                binding.etNewPassword.transformationMethod=
                    PasswordTransformationMethod.getInstance()
            }
        }
        binding.btnShowConfirmPass.setOnCheckedChangeListener() { _,isChecked ->
            if (isChecked){
                binding.etConfirmPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
            }else{
                binding.etConfirmPassword.transformationMethod=
                    PasswordTransformationMethod.getInstance()
            }
        }
        binding.btnShowPassword.setOnCheckedChangeListener() { _,isChecked ->
            if (isChecked){
                binding.etCurrentPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
            }else{
                binding.etCurrentPassword.transformationMethod=
                    PasswordTransformationMethod.getInstance()
            }
        }

        binding.btSave.setOnClickListener {
            if (validateDate()){
                changePasswordViewModel.changePassword(ChangePasswordRequest(
                    binding.etCurrentPassword.text.toString(),
                    binding.etNewPassword.text.toString(),
                    binding.etConfirmPassword.text.toString()
                ))
            }
        }
    }

    private fun validateDate(): Boolean {
        val oldPasswordText = binding.etCurrentPassword.text.toString()
        val newPasswordText = binding.etNewPassword.text.toString()
        val confirmPasswordText = binding.etConfirmPassword.text.toString()

        if (oldPasswordText.isEmpty()) {
            binding.etCurrentPassword.error = getString(R.string.password_empty_error)
            return false
        }
        if (newPasswordText.isEmpty()) {
            binding.etNewPassword.error = getString(R.string.password_empty_error)
            return false
        }
        if (newPasswordText.count() < 6 || newPasswordText.count() > 14) {
            binding.etNewPassword.error = getString(R.string.enter_your_password_to_be_between_6_to_14_characters)
            return  false
        }
        if (confirmPasswordText.isEmpty()) {
            binding.etConfirmPassword.error = getString(R.string.password_empty_error)
            return false
        }
        if (confirmPasswordText != newPasswordText) {
            binding.etConfirmPassword.error = getString(R.string.alarm_not_matching_password)
            return false
        }
        return true
    }
}