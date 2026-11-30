package com.silkysys.driver.app.di

import android.content.Context
 import com.silkysys.driver.app.utility.SavePref
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/**
 *
 * Created by: Mahmoud Ibrahim on 5/23/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object SavePrefModule {


    @Provides
    fun provideSavePref(@ApplicationContext context: Context): SavePref {
        return SavePref(context)
    }

}