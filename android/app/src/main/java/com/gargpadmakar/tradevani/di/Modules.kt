package com.gargpadmakar.tradevani.di

import android.content.Context
import androidx.room.Room
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.gargpadmakar.tradevani.BuildConfig
import com.gargpadmakar.tradevani.core.common.ApplicationScope
import com.gargpadmakar.tradevani.core.common.IoDispatcher
import com.gargpadmakar.tradevani.data.local.db.AppDatabase
import com.gargpadmakar.tradevani.data.local.db.SessionDao
import com.gargpadmakar.tradevani.data.local.prefs.SecureTokenStore
import com.gargpadmakar.tradevani.data.remote.AppJson
import com.gargpadmakar.tradevani.data.remote.api.TradeVaniApi
import com.gargpadmakar.tradevani.data.repository.AuthRepositoryImpl
import com.gargpadmakar.tradevani.data.repository.HistoryRepositoryImpl
import com.gargpadmakar.tradevani.data.repository.MarketRepositoryImpl
import com.gargpadmakar.tradevani.data.repository.OrderRepositoryImpl
import com.gargpadmakar.tradevani.data.repository.PortfolioRepositoryImpl
import com.gargpadmakar.tradevani.data.repository.SettingsRepositoryImpl
import com.gargpadmakar.tradevani.data.repository.VoiceSessionRepositoryImpl
import com.gargpadmakar.tradevani.data.repository.WatchlistRepositoryImpl
import com.gargpadmakar.tradevani.domain.repository.AuthRepository
import com.gargpadmakar.tradevani.domain.repository.HistoryRepository
import com.gargpadmakar.tradevani.domain.repository.MarketRepository
import com.gargpadmakar.tradevani.domain.repository.OrderRepository
import com.gargpadmakar.tradevani.domain.repository.PortfolioRepository
import com.gargpadmakar.tradevani.domain.repository.SessionServiceController
import com.gargpadmakar.tradevani.domain.repository.SettingsRepository
import com.gargpadmakar.tradevani.domain.repository.VoiceSessionRepository
import com.gargpadmakar.tradevani.domain.repository.WatchlistRepository
import com.gargpadmakar.tradevani.service.AndroidSessionServiceController
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.time.Clock
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/** Placeholder host in the Retrofit base URL; [BackendInterceptor] swaps in the real one from BuildConfig. */
private const val PLACEHOLDER_HOST = "tradevani.invalid"

class BackendInterceptor(private val store: SecureTokenStore) : Interceptor {
    private val base = BuildConfig.BACKEND_URL.toHttpUrlOrNull()

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        if (base != null && request.url.host == PLACEHOLDER_HOST) {
            val url = request.url.newBuilder()
                .scheme(base.scheme)
                .host(base.host)
                .port(base.port)
                .encodedPath(base.encodedPath.trimEnd('/') + request.url.encodedPath)
                .build()
            request = request.newBuilder().url(url).build()
        }
        val token = store.accessToken
        if (token != null && base != null && request.url.host == base.host) {
            request = request.newBuilder().header("Authorization", "Bearer $token").build()
        }
        val response = chain.proceed(request)
        // The server no longer knows this device token: sign out so the app returns to the sign-in screen.
        if (response.code == 401 && token != null && !request.url.encodedPath.contains("/auth/")) store.clear()
        return response
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun clock(): Clock = Clock.systemUTC()

    @Provides @IoDispatcher
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides @Singleton @ApplicationScope
    fun applicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun okHttp(store: SecureTokenStore): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(BackendInterceptor(store))
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        // Routers drop idle connections without telling anyone; a reused dead one costs ~13 s. Don't keep them around.
        .connectionPool(okhttp3.ConnectionPool(4, 15, TimeUnit.SECONDS))
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                    redactHeader("Authorization")
                })
            }
        }
        .build()

    @Provides @Singleton
    fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://$PLACEHOLDER_HOST/")
        .client(client)
        .addConverterFactory(AppJson.instance.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides @Singleton
    fun api(retrofit: Retrofit): TradeVaniApi = retrofit.create(TradeVaniApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "tradevani.db")
            .fallbackToDestructiveMigration() // history is a local convenience copy; not worth a migration yet
            .build()

    @Provides fun sessionDao(db: AppDatabase): SessionDao = db.sessionDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun settings(impl: SettingsRepositoryImpl): SettingsRepository
    @Binds abstract fun auth(impl: AuthRepositoryImpl): AuthRepository
    @Binds abstract fun market(impl: MarketRepositoryImpl): MarketRepository
    @Binds abstract fun portfolio(impl: PortfolioRepositoryImpl): PortfolioRepository
    @Binds abstract fun orders(impl: OrderRepositoryImpl): OrderRepository
    @Binds abstract fun watchlist(impl: WatchlistRepositoryImpl): WatchlistRepository
    @Binds abstract fun history(impl: HistoryRepositoryImpl): HistoryRepository
    @Binds abstract fun alerts(impl: com.gargpadmakar.tradevani.data.repository.AlertsRepositoryImpl): com.gargpadmakar.tradevani.domain.repository.AlertsRepository
    @Binds abstract fun research(impl: com.gargpadmakar.tradevani.data.repository.ResearchRepositoryImpl): com.gargpadmakar.tradevani.domain.repository.ResearchRepository
    @Binds abstract fun voiceSession(impl: VoiceSessionRepositoryImpl): VoiceSessionRepository
    @Binds abstract fun serviceController(impl: AndroidSessionServiceController): SessionServiceController
    @Binds abstract fun push(impl: com.gargpadmakar.tradevani.data.repository.PushRepositoryImpl): com.gargpadmakar.tradevani.domain.repository.PushRepository
}
