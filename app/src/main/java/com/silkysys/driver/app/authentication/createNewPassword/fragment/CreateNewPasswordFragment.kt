package com.silkysys.driver.app.authentication.createNewPassword.fragment

import android.app.ProgressDialog
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.createNewPassword.CreateNewPasswordViewModel
import com.silkysys.driver.app.authentication.createNewPassword.CreateStatus
import com.silkysys.driver.app.authentication.verifyCode.fragment.VerifyCodeFragmentArgs
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.authentication.createNewPassword.dto.CreateNewPasswordRequest
import com.silkysys.driver.databinding.FragmentCreateNewPasswordBinding
import com.silkysys.driver.domain.authentication.createNewPassword.entity.CreateNewPasswordEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class CreateNewPasswordFragment : Fragment() {
    lateinit var binding: FragmentCreateNewPasswordBinding
    private lateinit var progress: ProgressDialog
    private lateinit var email: String
    private val createNewPasswordViewModel: CreateNewPasswordViewModel by viewModels()
    private val args: CreateNewPasswordFragmentArgs by navArgs()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?
    ): View {
        binding= FragmentCreateNewPasswordBinding.inflate(layoutInflater)
        progress = Constants.getProgressDialog(requireActivity())
        email= args.email
        // Inflate the layout for this fragment
        setOnClicks()
        observeCreatePass()
        return binding.root
    }
    private fun observeCreatePass() {
        createNewPasswordViewModel.createStatus.flowWithLifecycle(
            lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleCreate(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleCreate(result: CreateStatus) {
        when(result){
            is CreateStatus.Init -> Unit
            is CreateStatus.SuccessCreate -> handleSuccessCreate(result.createNewPasswordEntity)
            is CreateStatus.ErrorCreate -> requireActivity().showErrorAlert(result.createNewPasswordResponse.message)
            is CreateStatus.SetLoading -> handleLoading(result.loading)
            is CreateStatus.ShowError -> {
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
                Log.i("Error in create",result.message)
            }
        }
    }
    private fun handleLoading(loading: Boolean) {
        if (loading)
            progress.show()
        else
            progress.dismiss()
    }

    private fun handleSuccessCreate(createNewPasswordEntity: CreateNewPasswordEntity) {
         requireActivity().showSuccessAlert(createNewPasswordEntity.message){
            requireActivity().finish()
        }
        createNewPasswordViewModel.clearStatus()
    }

    private fun setOnClicks() {
        binding.btnShowPassword.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.password.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
            } else {
                binding.password.transformationMethod =
                    PasswordTransformationMethod.getInstance()
            }
        }
        binding.btnShowConfirmPassword.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.confirmPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
            } else {
                binding.confirmPassword.transformationMethod =
                    PasswordTransformationMethod.getInstance()
            }
        }

        binding.createButton.setOnClickListener {
            if (isValid()) {
                createNewPasswordViewModel.createNewPassword(
                    CreateNewPasswordRequest(
                        email,
                        binding.password.text.toString(),
                        binding.confirmPassword.text.toString()
                    )
                )
            }
        }
    }

    private fun isValid(): Boolean {
        val passwordText = binding.password.text.toString()
        val confirmPasswordText = binding.confirmPassword.text.toString()
        if (passwordText.isEmpty()) {
            binding.password.error = getString(R.string.password_empty_error)
            return false
        }
        if (passwordText.count() < 6 || passwordText.count() > 14) {
            binding.password.error = getString(R.string.enter_your_password_to_be_between_6_to_14_characters)
            return  false
        }
        if (confirmPasswordText.isEmpty()) {
            binding.confirmPassword.error = getString(R.string.password_empty_error)
            return false
        }
        if (confirmPasswordText != passwordText) {
            binding.confirmPassword.error = getString(R.string.alarm_not_matching_password)
            return false
        }
        return true
    }
}