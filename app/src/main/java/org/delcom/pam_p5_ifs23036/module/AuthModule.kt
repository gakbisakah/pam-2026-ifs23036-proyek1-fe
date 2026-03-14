package org.delcom.pam_p5_ifs23036.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_p5_ifs23036.network.auth.service.AuthApiService
import org.delcom.pam_p5_ifs23036.network.auth.service.AuthRepository
import org.delcom.pam_p5_ifs23036.network.auth.service.IAuthRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(apiService: AuthApiService): IAuthRepository {
        return AuthRepository(apiService)
    }
}
