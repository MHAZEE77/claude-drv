package com.silkysys.driver.app.authentication.sendEmail.activity

 import android.os.Bundle
 import androidx.navigation.NavController
 import androidx.navigation.findNavController
 import com.silkysys.driver.R
 import com.silkysys.driver.databinding.ActivityForgetPasswordBinding
 import com.silkysys.driver.app.utility.BaseActivity
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class ForgetPasswordActivity : BaseActivity() {
    lateinit var binding: ActivityForgetPasswordBinding
    private lateinit var navController: NavController
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityForgetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        navController = findNavController(R.id.my_nav_host_fragment)
        setUpTextHeader()
        setOnClicks()
    }

    private fun setUpTextHeader() {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            // Check the id of the current destination
            when (destination.id) {
                R.id.sendEmailFragment -> {
                  binding.tvHeader.text = getString(R.string.forgot_password_header)
                }
                R.id.verifyCodeFragment -> {
                    binding.tvHeader.text = getString(R.string.verify_your_email)
                }
                R.id.createNewPasswordFragment -> {
                    binding.tvHeader.text = getString(R.string.create_new_password)
                }
            }
        }
    }

    private fun setOnClicks() {
        binding.ivBack.setOnClickListener {
        onBackPressed()
        }
    }
}