package com.smarthelmet.companion.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.smarthelmet.companion.data.remote.api.HelmetApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt module that provides network-related dependencies.
 * 
 * This module sets up Retrofit for API communication. Currently, the API
 * is not actually used (we're using mock data), but the infrastructure
 * is in place for future cloud integration.
 * 
 * **To Connect to a Real Backend:**
 * 1. Deploy your backend server
 * 2. Update BASE_URL to point to your server (e.g., "https://api.smarthelmet.com/")
 * 3. Implement authentication (add interceptors for auth tokens)
 * 4. Update repository implementations to actually call the API methods
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    /**
     * Base URL for the API.
     * 
     * This is a placeholder URL. Replace with your actual backend URL.
     * Make sure it ends with a forward slash.
     */
    private const val BASE_URL = "https://api.smarthelmet.example.com/"
    
    /**
     * Provides Gson instance for JSON serialization/deserialization.
     * 
     * Configured with:
     * - Lenient parsing (more forgiving of malformed JSON)
     * - Pretty printing for debugging
     */
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .setPrettyPrinting()
            .create()
    }
    
    /**
     * Provides OkHttpClient for making HTTP requests.
     * 
     * Configured with:
     * - Logging interceptor (logs all requests/responses for debugging)
     * - Timeouts (30 seconds for connect, read, write)
     * 
     * **For Production:**
     * - Remove or disable logging interceptor (security risk)
     * - Add authentication interceptor to inject auth tokens
     * - Add retry logic for failed requests
     * - Consider adding a cache interceptor for offline support
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    /**
     * Provides Retrofit instance.
     * 
     * Retrofit is a type-safe HTTP client that converts API interfaces
     * into actual HTTP calls. It uses OkHttp under the hood.
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
    
    /**
     * Provides the HelmetApiService.
     * 
     * Retrofit will generate an implementation of this interface at runtime.
     */
    @Provides
    @Singleton
    fun provideHelmetApiService(retrofit: Retrofit): HelmetApiService {
        return retrofit.create(HelmetApiService::class.java)
    }
}
