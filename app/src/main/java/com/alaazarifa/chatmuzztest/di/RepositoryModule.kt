package com.alaazarifa.chatmuzztest.di


import com.alaazarifa.chatmuzztest.data.repository.MessageRepositoryImpl
import com.alaazarifa.chatmuzztest.domain.repository.MessageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMessageRepository(
        messageRepositoryImpl: MessageRepositoryImpl,
    ): MessageRepository
}