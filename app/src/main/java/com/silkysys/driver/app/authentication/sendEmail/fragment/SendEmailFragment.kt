package com.silkysys.driver.app.authentication.sendEmail.fragment

import android.app.ProgressDialog
import android.app.job.JobInfo
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.sendEmail.SendEmailStatus
import com.silkysys.driver.app.authentication.sendEmail.SendEmailViewModel
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.authentication.sendEmail.dto.SendEmailRequest
import com.silkysys.driver.databinding.FragmentSendEmailBinding
import com.silkysys.driver.temp.extension.showErrorAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class SendEmailFragment : Fragment() {
    lateinit var binding: FragmentSendEmailBinding
    private lateinit var progress: ProgressDialog
    private val sendEmailViewModel: SendEmailViewModel by viewModels()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?):View {
        // Inflate the layout for this fragment
        binding= FragmentSendEmailBinding.inflate(inflater,container,false)
        progress = Constants.getProgressDialog(requireActivity())
        observeSendEmail()
        setOnClicks()
         return binding.root
    }
    private fun observeSendEmail() {
        sendEmailViewModel.sendStatus.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleSend(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleSend(result: SendEmailStatus) {
        when (result) {
            is SendEmailStatus.Init -> Unit
            is SendEmailStatus.SuccessSend -> handleSuccess(result)
            is SendEmailStatus.ErrorSendEmail -> requireActivity().showErrorAlert(result.response.message)
            is SendEmailStatus.SetLoading -> handleLoading(result.loading)
            is SendEmailStatus.ShowError -> {
                requireActivity().showErrorAlert(getString(R.string.api_request_error))
                Log.i("error in send ", result.message)
            }
        }
    }

    private fun handleLoading(loading: Boolean) {
        if (loading)
            progress.show()
        else
            progress.dismiss()
    }

    private fun handleSuccess(result: SendEmailStatus.SuccessSend) {
            sendEmailViewModel.clearStatus()
            val action = SendEmailFragmentDirections.
            actionSendEmailFragmentToVerifyCodeFragment(
                binding.etEmail.text.toString()
            )
            findNavController().navigate(action)
    }

    private fun setOnClicks() {
        binding.btSendEmail.setOnClickListener {
            if(binding.etEmail.text.toString().isNotEmpty())
            sendEmailViewModel.sendEmail(SendEmailRequest(
                binding.etEmail.text.toString()))
            else
                requireActivity().showErrorAlert(getString(R.string.enter_valid_email))
        }
    }
}