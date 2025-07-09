package com.hashpk.ewallet.api

import android.content.Context
import android.util.Log
import com.google.gson.GsonBuilder
import com.hashpk.ewallet.helpers.AppPreferences
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    var BaseUrl = "https://e-wallet-backend-j1ec.onrender.com/api/"

    var  logging : HttpLoggingInterceptor = HttpLoggingInterceptor()
        .setLevel(HttpLoggingInterceptor.Level.BODY)

    fun getClient(context : Context, isEnableNullEncoding : Boolean = true): ApiInterface {
        return Retrofit.Builder()
            .baseUrl(BaseUrl)
            .addConverterFactory(GsonConverterFactory.create(
                if(isEnableNullEncoding){
                    GsonBuilder().serializeNulls().create()
                }else{
                    GsonBuilder().create()
                }
            ))
            .client( OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .addInterceptor {
                    it.proceed(
                        it.request().newBuilder().addHeader("Accept", "application/json").build()
                    )
                }
                .addInterceptor {
                    it.proceed(
                        it.request().newBuilder().addHeader("auth_token", "${AppPreferences.getAuthToken(context)}")
                            .build()
                    )
                }

                .addInterceptor {
                    it.proceed(
                        it.request().newBuilder().addHeader("wallet_token", "${AppPreferences.getWalletToken(context)}")
                            .build()
                    )
                }
                .build())
            .build().create(ApiInterface::class.java)
    }




}