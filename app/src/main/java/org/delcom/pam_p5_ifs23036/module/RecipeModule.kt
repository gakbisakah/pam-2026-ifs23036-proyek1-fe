package org.delcom.pam_p5_ifs23036.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_p5_ifs23036.network.recipes.service.IRecipeRepository
import org.delcom.pam_p5_ifs23036.network.recipes.service.RecipeApiService
import org.delcom.pam_p5_ifs23036.network.recipes.service.RecipeRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RecipeModule {
    @Provides
    @Singleton
    fun provideRecipeApiService(retrofit: Retrofit): RecipeApiService {
        return retrofit.create(RecipeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideRecipeRepository(apiService: RecipeApiService): IRecipeRepository {
        return RecipeRepository(apiService)
    }
}
