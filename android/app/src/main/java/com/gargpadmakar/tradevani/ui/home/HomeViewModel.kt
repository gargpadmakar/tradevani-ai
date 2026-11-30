package com.gargpadmakar.tradevani.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gargpadmakar.tradevani.core.common.AppError
import com.gargpadmakar.tradevani.core.common.asAppError
import com.gargpadmakar.tradevani.domain.model.AccountSummary
import com.gargpadmakar.tradevani.domain.model.Pnl
import com.gargpadmakar.tradevani.domain.usecase.GetPortfolioUseCase
import com.gargpadmakar.tradevani.domain.usecase.ObserveNetworkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val account: AccountSummary? = null,
    val pnl: Pnl? = null,
    val market: com.gargpadmakar.tradevani.domain.model.MarketOverview? = null,
    val loaded: Boolean = false,
    val name: String? = null,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val error: AppError? = null,
)

sealed interface HomeEvent {
    data object Refresh : HomeEvent
    /** [prompt] is a suggestion the user tapped; it is sent to Arya as soon as the session connects. */
    data class StartSession(val micGranted: Boolean, val prompt: String? = null) : HomeEvent
}

sealed interface HomeEffect {
    data class NavigateSession(val micGranted: Boolean, val prompt: String?) : HomeEffect
    data class ShowError(val error: AppError) : HomeEffect
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getPortfolio: GetPortfolioUseCase,
    private val research: com.gargpadmakar.tradevani.domain.repository.ResearchRepository,
    observeNetwork: ObserveNetworkUseCase,
    settings: com.gargpadmakar.tradevani.domain.usecase.ObserveSettingsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observeNetwork().onEach { online ->
            val wasOffline = _state.value.isOffline
            _state.update { it.copy(isOffline = !online) }
            if (online && wasOffline) refresh()
        }.launchIn(viewModelScope)
        settings.connection.onEach { c ->
            val raw = c.profile?.name?.takeIf { it.isNotBlank() } ?: "Padmakar Garg"
            val fullName = if (raw == "Padmakar") "Padmakar Garg" else raw
            _state.update { it.copy(name = fullName) }
        }.launchIn(viewModelScope)
        refresh()
    }

    fun onEvent(e: HomeEvent) {
        when (e) {
            HomeEvent.Refresh -> refresh()
            is HomeEvent.StartSession -> viewModelScope.launch {
                if (_state.value.isOffline) _effects.send(HomeEffect.ShowError(AppError.Network()))
                else _effects.send(HomeEffect.NavigateSession(e.micGranted, e.prompt))
            }
        }
    }

    private fun refresh() {
        if (_state.value.isRefreshing) return
        _state.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            // Each part shows the moment it arrives, so a slow one never holds the others back.
            coroutineScope {
                launch {
                    getPortfolio()
                        .onSuccess { snap ->
                            _state.update {
                                it.copy(account = snap.summary, pnl = snap.pnl, error = null)
                            }
                        }
                        .onFailure { err -> _state.update { it.copy(error = err.asAppError()) } }
                }
                launch { research.marketOverview().onSuccess { m -> _state.update { it.copy(market = m) } } }
            }
            _state.update { it.copy(isRefreshing = false, loaded = true) }
        }
    }
}
