package com.maximaozh.gymapp

import android.content.Context
import com.maximaozh.gymapp.core.ServerConfig
import com.maximaozh.gymapp.core.SessionStore
import com.maximaozh.gymapp.data.remote.AuthInterceptor
import com.maximaozh.gymapp.data.remote.BaseUrlInterceptor
import com.maximaozh.gymapp.data.remote.ErrorParser
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import com.maximaozh.gymapp.data.remote.GymApi
import com.maximaozh.gymapp.data.local.GymDatabase
import com.maximaozh.gymapp.data.repository.AuthRepository
import com.maximaozh.gymapp.data.repository.DictionaryRepository
import com.maximaozh.gymapp.data.repository.MembershipRepository
import com.maximaozh.gymapp.data.repository.PasswordRepository
import com.maximaozh.gymapp.data.repository.UserRepository
import com.maximaozh.gymapp.data.repository.VisitRepository

class AppDependencies(context: Context) {

    private val appContext = context.applicationContext

    val serverConfig: ServerConfig by lazy { ServerConfig(appContext) }
    val sessionStore: SessionStore by lazy { SessionStore(appContext) }

    val database: GymDatabase by lazy { GymDatabase.build(appContext) }

    val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    val errorParser: ErrorParser by lazy { ErrorParser(moshi) }

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(BaseUrlInterceptor(serverConfig))
            .addInterceptor(AuthInterceptor(sessionStore))
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                    else HttpLoggingInterceptor.Level.NONE
                }
            )
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(PLACEHOLDER_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    val api: GymApi by lazy { retrofit.create(GymApi::class.java) }

    val authRepository: AuthRepository by lazy {
        AuthRepository(api, serverConfig, sessionStore, database, errorParser)
    }

    val passwordRepository: PasswordRepository by lazy {
        PasswordRepository(api, database.resetRequestDao(), errorParser)
    }

    val userRepository: UserRepository by lazy {
        UserRepository(api, database.userDao(), errorParser)
    }

    val membershipRepository: MembershipRepository by lazy {
        MembershipRepository(api, database.membershipDao(), errorParser)
    }

    val visitRepository: VisitRepository by lazy {
        VisitRepository(api, database.visitDao(), errorParser)
    }

    val dictionaryRepository: DictionaryRepository by lazy {
        DictionaryRepository(api, database.dictionaryDao(), errorParser)
    }

    private companion object {
        const val PLACEHOLDER_BASE_URL = "http://localhost/"
    }
}
