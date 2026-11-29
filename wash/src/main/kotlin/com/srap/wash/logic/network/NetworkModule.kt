package com.srap.wash.logic.network

import com.google.gson.GsonBuilder
import com.srap.wash.logic.state.Code
import com.srap.wash.logic.state.CodeAdapter
import com.srap.wash.utils.SigningInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
    private const val USER_BASE_URL = "https://userapi.qiekj.com"
    fun provideUserService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
    fun provideUserServiceRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val gson = GsonBuilder()
            .registerTypeAdapter(Code::class.java, CodeAdapter()) // 注册自定义 TypeAdapter
            .create()

        return Retrofit.Builder()
            .baseUrl(USER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(okHttpClient)
            .build()
    }
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(SigningInterceptor()) // 添加请求签名拦截器
            .build()
    }
}