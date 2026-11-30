package com.silkysys.driver.app.authentication.signIn.activity

import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.widget.CompoundButton
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.silkysys.driver.BuildConfig
import com.silkysys.driver.R
import com.silkysys.driver.app.authentication.sendEmail.activity.ForgetPasswordActivity
import com.silkysys.driver.app.authentication.signIn.SignInStatus
import com.silkysys.driver.app.authentication.signIn.SignInViewModel
import com.silkysys.driver.app.utility.Constants
import com.silkysys.driver.data.authentication.signIn.dto.SignInRequest
 import com.silkysys.driver.domain.authentication.signIn.entity.SignInEntity
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.app.authentication.main.dashboard.activity.DashboardActivity
import com.silkysys.driver.temp.extension.showErrorAlert
import com.silkysys.driver.app.utility.SavePref
import com.silkysys.driver.databinding.ActivitySignInBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
@AndroidEntryPoint
class SignInActivity : BaseActivity(), CompoundButton.OnCheckedChangeListener {

    lateinit var binding: ActivitySignInBinding
    private val signInViewModel: SignInViewModel by viewModels()
    private lateinit var progress: ProgressDialog
    @Inject
    lateinit var savePref: SavePref
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
         binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)
         progress = Constants.getProgressDialog(this)
        if (savePref.rememberMe){
            binding.cbRemeberMe.isChecked= true
            binding.usernameEditText.setText(savePref.email)
            binding.passwordEditText.setText(savePref.password)
        }
        if(BuildConfig.DEBUG){
//      Sandbox user
//             binding.usernameEditText.setText("m.jumah")
//             binding.passwordEditText.setText("12341234")
               // production user
               binding.usernameEditText.setText("m.himas@silkysys.com")
               binding.passwordEditText.setText("12345678")
//             binding.usernameEditText.setText("mahmoud")
//             binding.passwordEditText.setText("driver2024")
//             binding.usernameEditText.setText("m.abdul_almogod@silkysys.com")
//             binding.usernameEditText.setText("msamir")
//             binding.passwordEditText.setText("12345678")
        }
        setOnClicks()
        observeSignIn()
    }
    private fun observeSignIn() {
        signInViewModel.signInStatus.flowWithLifecycle(
            lifecycle,Lifecycle.State.STARTED)
            .onEach { result -> handleSignIn(result) }
            .launchIn(lifecycleScope)

    }
    private fun handleSignIn(result: SignInStatus) {
        when(result){
            is SignInStatus.Init -> Unit
            is SignInStatus.SuccessSignIn  ->  handleSuccessSignIn(result.signInEntity)
            is SignInStatus.ErrorSignIn -> showErrorAlert(result.signInResponse.message)
            is SignInStatus.ShowError ->{
                Log.i("ShowError in signIn",result.message)
                showErrorAlert(getString(R.string.api_request_error))
            }
            is SignInStatus.SetLoading ->  setLoading(result.loading)
        }
    }

    private fun setLoading(loading: Boolean){
        if (loading)
            progress.show()
        else
            progress.dismiss()
    }

    private fun handleSuccessSignIn(signInEntity: SignInEntity) {
        savePref.apply {
            tenant= signInEntity.tenant
            bearerAuthorization= signInEntity.token
            hasOrderArrived=false
            tripIdPref=0
            orderIdPref=0
        }
         val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
     }
    private fun setOnClicks() {
        binding.cbRemeberMe.setOnCheckedChangeListener(this)
        binding.tvForgotPassword.setOnClickListener {
            val intent = Intent(this,ForgetPasswordActivity::class.java)
            startActivity(intent)
        }
        binding.signInButton.setOnClickListener {
            if (isValidEditText()) {
                if (binding.cbRemeberMe.isChecked){
                    savePref.email= binding.usernameEditText.text.toString()
                    savePref.password= binding.passwordEditText.text.toString()
                }
                val userName = binding.usernameEditText.text.toString().trim()
                val password = binding.passwordEditText.text.toString().trim()
                signInViewModel.signIn(SignInRequest(userName,password,savePref.deviceToken))
            }
        }
        binding.btnShowPassword.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.passwordEditText.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
            } else {
                binding.passwordEditText.transformationMethod =
                    PasswordTransformationMethod.getInstance()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (savePref.authorization != "" && savePref.tenant != "" ){
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun isValidEditText(): Boolean {
        if (binding.usernameEditText.text.toString().isEmpty()) {
            binding.usernameEditText.error = getString(R.string.username_empty_error)
            return false
        }
        if (binding.passwordEditText.text.toString().isEmpty()) {
            binding.passwordEditText.error = getString(R.string.password_empty_error)
            return false
        }
        return true
    }
    override fun onCheckedChanged(
        buttonView: CompoundButton,
        isChecked: Boolean
    ){
        if (isChecked){
            savePref.rememberMe= true
            savePref.email= binding.usernameEditText.text.toString().trim()
            savePref.password= binding.passwordEditText.text.toString().trim()
        }else{
            savePref.rememberMe= false
            savePref.email= ""
            savePref.password= ""
        }
    }
}