package com.hybrid.app.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

val http: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
}