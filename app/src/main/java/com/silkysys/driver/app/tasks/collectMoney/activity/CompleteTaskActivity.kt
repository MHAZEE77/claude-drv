package com.silkysys.driver.app.tasks.collectMoney.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import com.silkysys.driver.app.tasks.collectMoney.CompleteTaskViewModel
import com.silkysys.driver.databinding.ActivityCompleteTaskBinding
import com.silkysys.driver.app.utility.BaseActivity
import com.silkysys.driver.app.utility.Constants
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
 class CompleteTaskActivity : BaseActivity() {
    private lateinit var binding: ActivityCompleteTaskBinding
    private val completeTaskViewModel: CompleteTaskViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityCompleteTaskBinding.inflate(layoutInflater)
        completeTaskViewModel.setTaskId(intent.getIntExtra(Constants.ORDER_ID_KEY,0))
        Log.i(Constants.ORDER_ID_KEY," in Activity "+intent.getIntExtra(Constants.ORDER_ID_KEY,0))
        setContentView(binding.root)
    }
}