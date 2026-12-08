package com.marcofidalgo.network.di

import com.marcofidalgo.network.data.remote.RetrofitClient
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = RetrofitClient.moshi

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = RetrofitClient.okHttpClient

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = RetrofitClient.retrofit
}
