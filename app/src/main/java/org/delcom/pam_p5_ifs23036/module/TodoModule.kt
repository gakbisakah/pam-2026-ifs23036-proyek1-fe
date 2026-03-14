package org.delcom.pam_p5_ifs23036.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_p5_ifs23036.network.todos.service.ITodoRepository
import org.delcom.pam_p5_ifs23036.network.todos.service.TodoApiService
import org.delcom.pam_p5_ifs23036.network.todos.service.TodoRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TodoModule {

    @Provides
    @Singleton
    fun provideTodoApiService(retrofit: Retrofit): TodoApiService {
        return retrofit.create(TodoApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideTodoRepository(apiService: TodoApiService): ITodoRepository {
        return TodoRepository(apiService)
    }
}
