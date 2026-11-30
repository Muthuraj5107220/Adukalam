package com.muthurajt.adukalam.data.p2p

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class P2PNetworkState(
    val isOnline: Boolean = false,
    val nodeId: String = "",
    val activeRoomCode: String? = null,
    val peerCount: Int = 0,
    val statusMessage: String = "Offline"
)

class P2PNetworkManager(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    val dhtNode = OpenDhtNode(scope)

    private val _networkState = MutableStateFlow(P2PNetworkState())
    val networkState: StateFlow<P2PNetworkState> = _networkState.asStateFlow()

    init {
        scope.launch {
            dhtNode.isNodeRunning.collect { running ->
                _networkState.value = _networkState.value.copy(
                    isOnline = running,
                    nodeId = if (running) dhtNode.nodeId else "",
                    statusMessage = if (running) "Node Running" else "Offline"
                )
            }
        }
        scope.launch {
            dhtNode.connectedPeers.collect { peers ->
                if (_networkState.value.isOnline) {
                    _networkState.value = _networkState.value.copy(
                        peerCount = peers,
                        statusMessage = if (_networkState.value.activeRoomCode != null) {
                            "Connected to Room ${_networkState.value.activeRoomCode} ($peers peers)"
                        } else {
                            "Online ($peers peers connected)"
                        }
                    )
                }
            }
        }
    }

    fun startNode(port: Int = 42222) {
        dhtNode.start(port)
    }

    fun stopNode() {
        dhtNode.stop()
        _networkState.value = P2PNetworkState()
    }

    fun createOrJoinRoom(roomCode: String, onMessageReceived: (P2PEnvelope) -> Unit) {
        if (!_networkState.value.isOnline) {
            startNode()
        }

        val cleanCode = roomCode.trim().uppercase()
        _networkState.value = _networkState.value.copy(
            activeRoomCode = cleanCode,
            statusMessage = "Joined Room $cleanCode"
        )

        dhtNode.listenTopic(cleanCode) { jsonStr ->
            val envelope = P2PSerializer.decode(jsonStr)
            if (envelope != null && envelope.senderId != dhtNode.nodeId) {
                onMessageReceived(envelope)
            }
        }
    }

    fun broadcastMessage(envelope: P2PEnvelope) {
        val roomCode = _networkState.value.activeRoomCode ?: return
        val envelopeWithSender = envelope.copy(senderId = dhtNode.nodeId)
        val jsonStr = P2PSerializer.encode(envelopeWithSender)
        dhtNode.putValue(roomCode, jsonStr)
    }

    fun leaveRoom() {
        val currentRoom = _networkState.value.activeRoomCode ?: return
        dhtNode.unlistenTopic(currentRoom)
        _networkState.value = _networkState.value.copy(
            activeRoomCode = null,
            statusMessage = "Left Room $currentRoom"
        )
    }
}
