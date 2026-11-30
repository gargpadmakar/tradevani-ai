package com.gargpadmakar.tradevani.data.repository

import com.gargpadmakar.tradevani.data.remote.dto.AuthResponse
import com.gargpadmakar.tradevani.domain.model.UserProfile
import com.gargpadmakar.tradevani.domain.repository.AuthRepository
import com.gargpadmakar.tradevani.data.local.prefs.SecureTokenStore
import com.gargpadmakar.tradevani.data.local.prefs.SettingsDataStore
import com.gargpadmakar.tradevani.data.mapper.toDomain
import com.gargpadmakar.tradevani.data.remote.apiCall
import com.gargpadmakar.tradevani.data.remote.dto.DeviceTokenRequest
import com.gargpadmakar.tradevani.data.remote.dto.GoogleLoginRequest
import com.gargpadmakar.tradevani.domain.model.AccountSummary
import com.gargpadmakar.tradevani.domain.model.AppSettings
import com.gargpadmakar.tradevani.domain.model.ConfirmResult
import com.gargpadmakar.tradevani.domain.model.ConnectionConfig
import com.gargpadmakar.tradevani.domain.model.Instrument
import com.gargpadmakar.tradevani.domain.model.Order
import com.gargpadmakar.tradevani.domain.model.OrderFilter
import com.gargpadmakar.tradevani.domain.model.OrderPreview
import com.gargpadmakar.tradevani.domain.model.Pnl
import com.gargpadmakar.tradevani.domain.model.Position
import com.gargpadmakar.tradevani.domain.repository.MarketRepository
import com.gargpadmakar.tradevani.domain.repository.OrderRepository
import com.gargpadmakar.tradevani.domain.repository.PortfolioRepository
import com.gargpadmakar.tradevani.domain.repository.PushRepository
import com.gargpadmakar.tradevani.domain.repository.SettingsRepository
import com.gargpadmakar.tradevani.domain.repository.WatchlistRepository
import com.gargpadmakar.tradevani.domain.model.WatchRow
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: SettingsDataStore,
    private val store: SecureTokenStore,
    private val gateway: BackendGateway,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.settings
    override val connection: Flow<ConnectionConfig> = store.connection

    override suspend fun update(transform: (AppSettings) -> AppSettings) = dataStore.update(transform)
}

@Singleton
class MarketRepositoryImpl @Inject constructor(private val gateway: BackendGateway) : MarketRepository {
    override suspend fun search(query: String): Result<List<Instrument>> =
        apiCall { gateway.api().search(query).map { it.toDomain() } }
}

@Singleton
class PortfolioRepositoryImpl @Inject constructor(private val gateway: BackendGateway) : PortfolioRepository {
    override suspend fun account(): Result<AccountSummary> = apiCall { gateway.api().account().toDomain() }
    override suspend fun positions(): Result<List<Position>> = apiCall { gateway.api().positions().map { it.toDomain() } }
    override suspend fun pnl(): Result<Pnl> = apiCall { gateway.api().pnl().toDomain() }
}

@Singleton
class OrderRepositoryImpl @Inject constructor(private val gateway: BackendGateway) : OrderRepository {
    override suspend fun orders(filter: OrderFilter): Result<List<Order>> =
        apiCall { gateway.api().orders(filter.apiValue).map { it.toDomain() } }

    override suspend fun previewCancel(orderId: String): Result<OrderPreview> =
        apiCall { gateway.api().previewCancel(orderId).toDomain() }

    override suspend fun previewOrder(conid: Long, side: com.gargpadmakar.tradevani.domain.model.Side, quantity: Int, limitPrice: String?): Result<OrderPreview> =
        apiCall {
            gateway.api().previewOrder(
                com.gargpadmakar.tradevani.data.remote.dto.PreviewOrderRequest(conid, side.name, quantity, if (limitPrice == null) "MKT" else "LMT", limitPrice),
            ).toDomain()
        }

    override suspend fun confirm(previewId: String): Result<ConfirmResult> =
        apiCall { gateway.api().confirmPreview(previewId).let { ConfirmResult(it.orderId, it.status) } }

    override suspend fun reject(previewId: String): Result<Unit> = apiCall { gateway.api().rejectPreview(previewId) }
}

@Singleton
class WatchlistRepositoryImpl @Inject constructor(private val gateway: BackendGateway) : WatchlistRepository {
    override suspend fun list(): Result<List<WatchRow>> = apiCall { gateway.api().watchlist().map { it.toDomain() } }
    override suspend fun add(instrument: Instrument): Result<Unit> = apiCall { gateway.api().watchlistAdd(instrument.conid) }
    override suspend fun remove(conid: Long): Result<Unit> = apiCall { gateway.api().watchlistRemove(conid) }
    override suspend fun move(conid: Long, up: Boolean): Result<Unit> = apiCall { gateway.api().watchlistMove(conid, up) }
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val gateway: BackendGateway,
    private val store: SecureTokenStore,
) : AuthRepository {

    override suspend fun signInWithGoogle(idToken: String): Result<UserProfile> =
        apiCall { gateway.api().googleLogin(GoogleLoginRequest(idToken)) }.map(::accept)

    override suspend fun signInAsGuest(): Result<UserProfile> =
        apiCall { gateway.api().guestLogin(emptyMap()) }.map(::accept)

    override suspend fun signOut() = store.clear()

    private fun accept(r: AuthResponse): UserProfile {
        val p = UserProfile(r.profile.userId, r.profile.email, r.profile.name.ifBlank { r.profile.email ?: "You" }, r.profile.picture)
        store.signIn(r.token, p)
        return p
    }
}

@Singleton
class PushRepositoryImpl @Inject constructor(private val gateway: BackendGateway) : PushRepository {
    override suspend fun registerToken(token: String): Result<Unit> =
        apiCall { gateway.api().registerDevice(DeviceTokenRequest(token)) }
}
