package com.silkysys.driver.app.di

import com.silkysys.driver.data.authentication.sendEmail.SendEmailRepoImpl
import com.silkysys.driver.data.network.ApiService
import com.silkysys.driver.domain.authentication.sendEmail.SendEmailRepo
import com.silkysys.driver.domain.authentication.sendEmail.useCase.SendEmailUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *
 * Created by: Mahmoud Ibrahim on 5/28/2023
 * Email: mahmoudibrahiem57@gmail.com
 *
 **/
@Module
@InstallIn(SingletonComponent::class)
object SendEmailModule {

    @Provides
    @Singleton
    fun provideSendEmailRepo(apiService: ApiService): SendEmailRepo{
        return SendEmailRepoImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideSendEmailUseCase(sendEmailRepo: SendEmailRepo): SendEmailUseCase{
        return SendEmailUseCase(sendEmailRepo)
    }

}