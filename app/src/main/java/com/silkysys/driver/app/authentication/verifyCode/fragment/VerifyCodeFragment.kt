package com.silkysys.driver.app.authentication.verifyCode.fragment

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.verifyCode.VerifyCodeViewModel
import com.silkysys.driver.app.authentication.verifyCode.VerifyStatus
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.app.utility.Constants.OTP_LENGTH
import com.silkysys.driver.data.authentication.verifyCode.dto.VerifyCodeRequest
import com.silkysys.driver.databinding.FragmentVerifyCodeBinding
import com.silkysys.driver.domain.authentication.verifyCode.entity.VerifyCodeEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class VerifyCodeFragment : Fragment() {
    lateinit var binding: FragmentVerifyCodeBinding
    private lateinit var email: String
    private lateinit var progress: ProgressDialog
    private val args: VerifyCodeFragmentArgs by navArgs()
    private val verifyViewMode: VerifyCodeViewModel by viewModels()

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentVerifyCodeBinding.inflate(inflater, container, false)
        // Inflate the layout for this fragment
        progress = Constants.getProgressDialog(requireActivity())
        email = args.email
        setOnClicks()
        observeVerify()
        binding.verificationCodeTv.text =
            "${getString(R.string.we_have_sent_verification_code_to_your_email)} $email"
        return binding.root
    }


    private fun observeVerify() {
        verifyViewMode.verifyStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleVerify(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleVerify(result: VerifyStatus) {
        when (result) {
            is VerifyStatus.Init -> Unit
            is VerifyStatus.SuccessVerify -> handleSuccess(result.verifyCodeEntity)
            is VerifyStatus.ErrorVerify -> requireActivity().showErrorAlert(result.verifyCodeResponse.message)
            is VerifyStatus.SetLoading -> handleLoading(result.loading)
            is VerifyStatus.ShowError -> {
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
                Log.i("Error in verify code ", result.message)
            }
        }
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progress.show()
        else
            progress.dismiss()
    }

    private fun handleSuccess(verifyCodeEntity: VerifyCodeEntity) {
        verifyViewMode.clearStatus()
        val action =
            VerifyCodeFragmentDirections.actionVerifyCodeFragmentToCreateNewPasswordFragment(email)
        findNavController().navigate(action)
    }

    private fun setOnClicks() {
        binding.btSendCode.setOnClickListener {
            if (validateCode()) {
                if (binding.otpView.text.toString().length < OTP_LENGTH)
                Toast.makeText(context,getString(R.string.complete_code), Toast.LENGTH_LONG).show()
                else
                    verifyViewMode.verifyCode(
                        VerifyCodeRequest(
                            email,
                            binding.otpView.text.toString()
                        )
                    )
            } else
            Toast.makeText(context,getString(R.string.enter_code), Toast.LENGTH_LONG).show()

        }


    }

    private fun validateCode(): Boolean {
        return (binding.otpView.text.toString().isNotEmpty())
    }
}