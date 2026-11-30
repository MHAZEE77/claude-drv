package com.silkysys.driver.app.tasks.exceptions.fragment

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.silkysys.driver.R
import com.silkysys.driver.app.tasks.collectMoney.CompleteTaskViewModel
import com.silkysys.driver.app.tasks.collectMoney.ExceptionReason
import com.silkysys.driver.app.tasks.collectMoney.PostExceptionReason
import com.silkysys.driver.app.tasks.collectMoney.activity.CompleteTaskActivity
import com.silkysys.driver.app.tasks.exceptions.adapter.ExceptionReasonsAdapter
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.tasks.exceptions.request.ExceptionReasonsRequest
import com.silkysys.driver.databinding.FragmentExceptionReasonsBinding
import com.silkysys.driver.domain.tasks.exceptions.entity.ExceptionReasonsEntity
import com.silkysys.driver.domain.tasks.exceptions.entity.PostExceptionReasonsEntity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.temp.extension.showSuccessAlert
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlin.math.log

@AndroidEntryPoint
class ExceptionReasonsFragment : Fragment() {

    private val completeTaskViewModel by viewModels<CompleteTaskViewModel>()
    private lateinit var progressDialog: ProgressDialog
    private lateinit var binding: FragmentExceptionReasonsBinding
    private val args by navArgs<ExceptionReasonsFragmentArgs>()

    private var status: String? = ""
    private var orderId: Int = 0
    private var note: String? = ""
    private var reasonId = 0


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentExceptionReasonsBinding.inflate(inflater)
        status = args.status
        orderId = args.orderID
        note = args.note
        progressDialog = Constants.getProgressDialog(requireActivity())
        setUpToolbar()
        getExceptionReasons()
        observeToExceptionReasons()
        observeToPostExceptionReason()
        setOnClickListener()
        return binding.root
    }

    private fun observeToPostExceptionReason() {
        completeTaskViewModel.postExceptionReason.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handlePostExceptionResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handlePostExceptionResult(result: PostExceptionReason) {
        when (result) {
            is PostExceptionReason.PostExceptionReasonsInit -> Unit
            is PostExceptionReason.ErrorPostExceptionReasons -> handleError(result.error.message)
            is PostExceptionReason.PostExceptionReasonsSetLoading -> handleLoading(result.isLoading)
            is PostExceptionReason.PostSuccessExceptionReasons -> handlePostSuccess(result.postExceptionReasonsEntity)
            is PostExceptionReason.ShowIssuePostExceptionReasons -> handleError(result.message)
        }
    }

    private fun handlePostSuccess(reasonsEntity: PostExceptionReasonsEntity) {
        Log.d("ExceptionReasons", "Handle Loading: ${progressDialog.isShowing}")
        requireActivity().showSuccessAlert(
            if (reasonsEntity.message.isNullOrEmpty())
                getString(R.string.post_exception_message)
            else
                reasonsEntity.message
        ){
            val action = ExceptionReasonsFragmentDirections.actionExceptionReasonsFragmentToPODFragment()
            findNavController().navigate(action)
        }

    }

    private fun setOnClickListener() {
        binding.buttonNext.setOnClickListener {
            if (reasonId == 0) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.exception_reasons_required),
                    Toast.LENGTH_LONG
                ).show()
            } else if (binding.etNote.text.isEmpty()) {
                binding.etNote.error = getString(R.string.required_field)
                binding.etNote.requestFocus()
            } else {
                completeTaskViewModel.postExceptionReason(
                    request = ExceptionReasonsRequest(
                        orderId,
                        note.toString(),
                        reasonId
                    )
                )
                Log.d(
                    "Button-Exception",
                    "reason-id = $reasonId - Status = $status - note = $note - orderID = $orderId"
                )
            }
        }
    }

    private fun setUpToolbar() {
        binding.collectBar.apply {
            tvSharedBar.text = getString(R.string.collect)
            ivSharedBack.setOnClickListener {
                requireActivity().finish()
            }
        }
    }

    private fun getExceptionReasons() {
        completeTaskViewModel.getExceptionReasons(status.toString())
    }

    private fun observeToExceptionReasons() {
        completeTaskViewModel.exceptionReasons.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { result -> handleResult(result) }
            .launchIn(lifecycleScope)
    }

    private fun handleResult(result: ExceptionReason) {
        when (result) {
            is ExceptionReason.ExceptionReasonsInit -> Unit
            is ExceptionReason.ErrorExceptionReasons -> requireActivity().showErrorAlert(result.error.message)
            is ExceptionReason.ShowIssueExceptionReasons -> handleError(result.message)
            is ExceptionReason.SuccessExceptionReasons -> {
                handleSuccessExceptionReasons(result.exceptionReasonsEntity)
            }

            is ExceptionReason.ExceptionReasonsLoading -> handleLoading(result.isLoading)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun handleSuccessExceptionReasons(exceptionReasonsEntity: ExceptionReasonsEntity) {
        binding.apply {
            buttonNext.visibility = View.VISIBLE
            noteTv.visibility = View.VISIBLE
            etNote.visibility = View.VISIBLE
            orderNumber.visibility = View.VISIBLE
            cardOrderStatus.visibility = View.VISIBLE
            chooseExceptionTv.visibility = View.VISIBLE
            exceptionReasonsRv.visibility = View.VISIBLE

            orderNumber.text = "${getString(R.string.order)} ${orderId}"
            orderStatus.text = status
            etNote.setText(note)

            setupReasonsAdapter(exceptionReasonsEntity.exceptions)

        }

    }

    private fun setupReasonsAdapter(exceptions: List<ExceptionReasonsEntity.ExceptionsReasons>) {
        reasonId = exceptions[0].id!!
        val reasonsAdapter = ExceptionReasonsAdapter(exceptions) {
            reasonId = it.id!!
        }
        binding.exceptionReasonsRv.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            setHasFixedSize(true)
            adapter = reasonsAdapter

        }

    }

    private fun handleError(message: String) {
        Log.d("ExceptionReasons", "handleError: $message")
        requireActivity().showErrorAlert(message)
    }


    private fun handleLoading(loading: Boolean) {
        Log.d("ExceptionReasons", "Handle Loading: ${progressDialog.isShowing}")
        if (loading)
            progressDialog.show()
        else
           progressDialog.dismiss()

    }

    override fun onPause() {
        super.onPause()
        Log.d("ExceptionReasons", "onPause: ${progressDialog.isShowing}")
        progressDialog.dismiss()
    }

}












