package com.marcofidalgo.network.di

import com.marcofidalgo.network.data.repository.AuthRepository
import com.marcofidalgo.network.data.repository.AuthRepositoryImpl
import com.marcofidalgo.network.data.repository.NoteRepository
import com.marcofidalgo.network.data.repository.NoteRepositoryImpl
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
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(
        noteRepositoryImpl: NoteRepositoryImpl
    ): NoteRepository
}
