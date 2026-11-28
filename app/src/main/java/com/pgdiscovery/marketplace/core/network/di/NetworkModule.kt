package com.pgdiscovery.marketplace.core.network.di

import com.pgdiscovery.marketplace.BuildConfig
import com.pgdiscovery.marketplace.core.common.utils.Constants
import com.pgdiscovery.marketplace.core.logging.HttpFileLoggingInterceptor
import com.pgdiscovery.marketplace.core.network.ApiConfig
import com.pgdiscovery.marketplace.core.network.ForbiddenInterceptor
import com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/**
 * Network dependency injection providing OkHttpClient, Retrofit, and serialization.
 *
 * Auth header order:
 * 1. Debug/static token (DEBUG builds only, when prefs token is empty)
 * 2. Otherwise [Constants.AUTH_TOKEN] from [SharedPrefsManager]
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Optional debug-only bearer token used when prefs have no [Constants.AUTH_TOKEN].
     * Leave empty in committed code; set locally when bypassing login is required.
     */
    object Token {
        const val DEBUG_TOKEN_WITHOUT_LOGIN = ""
    }

    @Provides
    @Singleton
    fun provideApiConfig(): ApiConfig = ApiConfig(
        baseUrl = BuildConfig.API_BASE_URL,
        enableHttpLogging = BuildConfig.DEBUG,
    )

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(config: ApiConfig): HttpLoggingInterceptor =
        // Logcat-only (not Timber) so BODY never lands in diagnostic log files.
        HttpLoggingInterceptor().apply {
            level = if (config.enableHttpLogging) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
            redactHeader("Cookie")
            redactHeader("Set-Cookie")
        }

    @Provides
    @Singleton
    @Named("authInterceptor")
    fun provideAuthInterceptor(): Interceptor = Interceptor { chain ->
        val request = chain.request()
        val host = request.url.host.lowercase()

        // Direct S3 uploads must NOT carry Authorization Bearer header
        if (host.contains("amazonaws.com") || host.contains("s3.")) {
            return@Interceptor chain.proceed(request)
        }

        val prefsToken = SharedPrefsManager.getStr(Constants.AUTH_TOKEN)
        val requestBuilder = request.newBuilder()

        when {
            !prefsToken.isNullOrEmpty() -> {
                requestBuilder.header("Authorization", "Bearer $prefsToken")
            }
            BuildConfig.DEBUG && Token.DEBUG_TOKEN_WITHOUT_LOGIN.isNotEmpty() -> {
                SharedPrefsManager.setStr(Constants.AUTH_TOKEN, Token.DEBUG_TOKEN_WITHOUT_LOGIN)
                SharedPrefsManager.setBool(Constants.IS_LOGGED_IN, true)
                requestBuilder.header(
                    "Authorization",
                    "Bearer ${Token.DEBUG_TOKEN_WITHOUT_LOGIN}",
                )
            }
        }

        chain.proceed(requestBuilder.build())
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        config: ApiConfig,
        @Named("authInterceptor") authInterceptor: Interceptor,
        forbiddenInterceptor: ForbiddenInterceptor,
        httpFileLoggingInterceptor: HttpFileLoggingInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .connectTimeout(config.connectTimeoutSeconds, TimeUnit.SECONDS)
        .readTimeout(config.readTimeoutSeconds, TimeUnit.SECONDS)
        .writeTimeout(config.writeTimeoutSeconds, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(forbiddenInterceptor)
        .addInterceptor(httpFileLoggingInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    @Provides
    @Singleton
    @UnauthenticatedOkHttpClient
    fun provideUnauthenticatedOkHttpClient(
        config: ApiConfig,
        httpFileLoggingInterceptor: HttpFileLoggingInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .connectTimeout(config.connectTimeoutSeconds, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(httpFileLoggingInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        apiConfig: ApiConfig,
    ): Retrofit = Retrofit.Builder()
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(apiConfig.baseUrl)
        .build()
}
