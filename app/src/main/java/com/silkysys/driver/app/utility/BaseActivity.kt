package com.silkysys.driver.app.utility

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.silkysys.driver.app.utility.LocaleManager

open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(LocaleManager.setLocale(base))
    }
}