package com.gargpadmakar.tradevani.data.repository

import com.gargpadmakar.tradevani.data.remote.api.TradeVaniApi
import com.gargpadmakar.tradevani.data.remote.ws.OkHttpSessionEventsSocket
import com.gargpadmakar.tradevani.data.remote.ws.SessionEventsSocket
import com.gargpadmakar.tradevani.data.rtc.AgoraRtcDataSource
import com.gargpadmakar.tradevani.data.rtc.RtcDataSource
import javax.inject.Inject
import javax.inject.Singleton

/** The live backend, the Agora engine and the events WebSocket, behind one injectable seam (handy for tests). */
@Singleton
class BackendGateway @Inject constructor(
    private val api: TradeVaniApi,
    private val agora: AgoraRtcDataSource,
    private val socket: OkHttpSessionEventsSocket,
) {
    fun api(): TradeVaniApi = api
    fun rtc(): RtcDataSource = agora
    fun socket(): SessionEventsSocket = socket
}
