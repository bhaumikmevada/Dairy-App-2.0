package com.app.saraldairy.api

import android.util.Log
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_AUTH_TOKEN
import com.app.saraldairy.utils.PreferenceUtils
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent :: class)
object AppModule {

    @Provides
    @Singleton
    fun getOkHttp() : OkHttpClient {
//        val token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJyb2xlIjoiOTQwODc4ODIxNiIsIm5hbWUiOiIxMjM0NTYiLCJuYmYiOjE3NDA1ODMzNDIsImV4cCI6MTc0MzE3NTM0MiwiaWF0IjoxNzQwNTgzMzQyfQ.XAIl7iP4fK3yI_iFJQeUqXjXCj_Pd-ff7m9a49K7D-"
        var httpLoggingInterceptor = HttpLoggingInterceptor()
        httpLoggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        return OkHttpClient.Builder()
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor { chain ->
                val token = PreferenceUtils.getString(PREF_AUTH_TOKEN)
                val request = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
                Log.d("Retrofit", "Bearer Token : $token")
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun initRetrofit() = Retrofit.Builder()
        .baseUrl(AppConstants.BASE_URL)
        .client(getOkHttp())
        .addConverterFactory(GsonConverterFactory.create(GsonBuilder().setLenient().create()))
        .build()

    @Provides
    @Singleton
    fun getApiInterface(retrofit: Retrofit) = retrofit.create(ApiInterface :: class.java)


}