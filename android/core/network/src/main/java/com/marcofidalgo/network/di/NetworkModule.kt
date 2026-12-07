package com.marcofidalgo.network.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // TODO Retrofit, Moshi, and OkHttpClient providers will be declared here
}
