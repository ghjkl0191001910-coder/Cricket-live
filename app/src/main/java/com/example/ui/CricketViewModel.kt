package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BluetoothMatchManager
import com.example.bluetooth.BluetoothState
import com.example.bluetooth.BluetoothSyncCodec
import com.example.bluetooth.BtConnectionStatus
import com.example.data.CricketDatabase
import com.example.data.MatchRepository
import com.example.domain.CricketScoringEngine
import com.example.model.BatsmanState
import com.example.model.BowlerState
import com.example.model.CricketMatchState
import com.example.model.ExtraType
import com.example.model.TeamInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppRole {
    NONE,
    DISPLAY,
    CALL
}

enum class PlayerSlot {
    BATSMAN_1,
    BATSMAN_2,
    BOWLER
}

enum class ImageSlot(val key: String) {
    FLAG_1("flag1"),
    FLAG_2("flag2"),
    BAT_1("bat1"),
    BAT_2("bat2"),
    BOWL("bowl")
}

data class CricketUiState(
    val role: AppRole = AppRole.NONE,
    val match: CricketMatchState = CricketMatchState(),
    val canUndo: Boolean = false,
    val selectedSquadTab: Int = 1,
    val showResetDialog: Boolean = false,
    val dismissedStrikerSlotForReplacement: Int? = null,
    val showBluetoothSheet: Boolean = false,
    val bluetooth: BluetoothState = BluetoothState()
)

class CricketViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MatchRepository by lazy {
        val db = CricketDatabase.getInstance(application)
        MatchRepository(db.matchDao(), application.applicationContext)
    }

    private val bluetoothManager = BluetoothMatchManager(application.applicationContext)

    private val undoStack = ArrayDeque<CricketMatchState>()
    private val _uiState = MutableStateFlow(CricketUiState())
    val uiState: StateFlow<CricketUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.matchStateFlow.collect { savedMatch ->
                _uiState.update { it.copy(match = savedMatch) }
            }
        }
        viewModelScope.launch {
            bluetoothManager.state.collect { btState ->
                _uiState.update { it.copy(bluetooth = btState) }
            }
        }
        viewModelScope.launch {
            bluetoothManager.connectedEvents.collect {
                if (_uiState.value.role == AppRole.CALL) {
                    syncStateToDisplay(includeImages = true)
                }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            bluetoothManager.incomingMessages.collect { packet ->
                if (_uiState.value.role == AppRole.DISPLAY) {
                    val decoded = BluetoothSyncCodec.decodeStatePacket(
                        jsonLine = packet,
                        currentState = _uiState.value.match,
                        saveDecodedImage = { slot, bytes ->
                            repository.saveRemoteImageBytes(slot, bytes)
                        }
                    )
                    if (decoded != null) {
                        _uiState.update { it.copy(match = decoded) }
                        repository.saveMatch(decoded)
                    }
                }
            }
        }
    }

    fun selectRole(role: AppRole) {
        if (_uiState.value.role == role) return
        bluetoothManager.disconnect()
        bluetoothManager.refreshEnvironment()
        _uiState.update {
            it.copy(
                role = role,
                showResetDialog = false,
                dismissedStrikerSlotForReplacement = null,
                showBluetoothSheet = false
            )
        }
        if (role == AppRole.DISPLAY) {
            bluetoothManager.startDisplayHost()
        }
    }

    fun openBluetoothSheet() {
        bluetoothManager.refreshEnvironment()
        _uiState.update { it.copy(showBluetoothSheet = true) }
    }

    fun dismissBluetoothSheet() {
        bluetoothManager.stopDiscovery()
        _uiState.update { it.copy(showBluetoothSheet = false) }
    }

    fun onBluetoothPermissionsResult() {
        bluetoothManager.refreshEnvironment()
        if (_uiState.value.role == AppRole.DISPLAY) {
            bluetoothManager.startDisplayHost()
        }
    }

    fun startDisplayHost() {
        bluetoothManager.refreshEnvironment()
        bluetoothManager.startDisplayHost()
    }

    fun connectToDisplayDevice(address: String) {
        bluetoothManager.connectToDisplay(address)
    }

    fun startNearbyScan() {
        bluetoothManager.startDiscovery()
    }

    fun disconnectBluetooth() {
        bluetoothManager.disconnect()
        if (_uiState.value.role == AppRole.DISPLAY) {
            bluetoothManager.startDisplayHost()
        }
    }

    fun syncNow() {
        if (_uiState.value.role == AppRole.CALL) {
            syncStateToDisplay(includeImages = true)
        }
    }

    fun onRun(runs: Int) {
        if (_uiState.value.role != AppRole.CALL) return
        applyMatchMutation { state ->
            CricketScoringEngine.applyRun(state, runs)
        }
    }

    fun onWicket() {
        if (_uiState.value.role != AppRole.CALL) return
        val current = _uiState.value.match
        if (current.wickets >= 10) return
        val dismissedSlot = current.striker
        applyMatchMutation { state ->
            CricketScoringEngine.applyWicket(state)
        }
        _uiState.update { it.copy(dismissedStrikerSlotForReplacement = dismissedSlot) }
    }

    fun onExtra(extraType: ExtraType) {
        if (_uiState.value.role != AppRole.CALL) return
        applyMatchMutation { state ->
            CricketScoringEngine.applyExtra(state, extraType)
        }
    }

    fun onSwapStriker() {
        if (_uiState.value.role != AppRole.CALL) return
        applyMatchMutation { state ->
            CricketScoringEngine.swapStriker(state)
        }
    }

    fun onUndo() {
        if (_uiState.value.role != AppRole.CALL || undoStack.isEmpty()) return
        val previous = undoStack.removeLast()
        _uiState.update {
            it.copy(
                match = previous,
                canUndo = undoStack.isNotEmpty(),
                dismissedStrikerSlotForReplacement = null
            )
        }
        persistAndBroadcast(previous, includeImages = false)
    }

    fun requestResetDialog() {
        if (_uiState.value.role != AppRole.CALL) return
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun confirmResetScore() {
        if (_uiState.value.role != AppRole.CALL) return
        _uiState.update { it.copy(showResetDialog = false, dismissedStrikerSlotForReplacement = null) }
        applyMatchMutation { state ->
            CricketScoringEngine.resetScore(state)
        }
    }

    fun dismissNextBatsmanSheet() {
        _uiState.update { it.copy(dismissedStrikerSlotForReplacement = null) }
    }

    fun selectNextBatsman(playerName: String) {
        if (_uiState.value.role != AppRole.CALL) return
        val slot = _uiState.value.dismissedStrikerSlotForReplacement ?: return
        _uiState.update { it.copy(dismissedStrikerSlotForReplacement = null) }
        applyMatchMutation { state ->
            if (slot == 1) {
                state.copy(bat1 = BatsmanState(name = playerName, runs = 0, balls = 0))
            } else {
                state.copy(bat2 = BatsmanState(name = playerName, runs = 0, balls = 0))
            }
        }
    }

    fun selectSquadTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedSquadTab = tabIndex) }
    }

    fun assignPlayerFromSquad(playerName: String, slot: PlayerSlot) {
        if (_uiState.value.role != AppRole.CALL) return
        applyMatchMutation { state ->
            when (slot) {
                PlayerSlot.BATSMAN_1 -> {
                    val resetStats = state.bat1.name != playerName
                    state.copy(
                        bat1 = if (resetStats) BatsmanState(name = playerName) else state.bat1
                    )
                }
                PlayerSlot.BATSMAN_2 -> {
                    val resetStats = state.bat2.name != playerName
                    state.copy(
                        bat2 = if (resetStats) BatsmanState(name = playerName) else state.bat2
                    )
                }
                PlayerSlot.BOWLER -> {
                    val resetStats = state.bowler.name != playerName
                    state.copy(
                        bowler = if (resetStats) BowlerState(name = playerName) else state.bowler
                    )
                }
            }
        }
    }

    fun saveSettings(
        tourney: String,
        matchTime: String,
        battingTeamIndex: Int,
        team1Name: String,
        team1Short: String,
        team1SquadText: String,
        team2Name: String,
        team2Short: String,
        team2SquadText: String,
        bat1Name: String,
        bat2Name: String,
        bowlerName: String,
        flag1Uri: String?,
        flag2Uri: String?,
        bat1Uri: String?,
        bat2Uri: String?,
        bowlUri: String?
    ) {
        if (_uiState.value.role != AppRole.CALL) return
        val current = _uiState.value.match
        val parsedSquad1 = parseSquadLines(team1SquadText, current.team1.squad)
        val parsedSquad2 = parseSquadLines(team2SquadText, current.team2.squad)

        val updated = current.copy(
            tourney = tourney.trim().ifEmpty { current.tourney },
            matchTime = matchTime.trim().ifEmpty { current.matchTime },
            battingTeamIndex = battingTeamIndex,
            team1 = TeamInfo(
                fullName = team1Name.trim().ifEmpty { current.team1.fullName },
                shortName = team1Short.trim().uppercase().take(4).ifEmpty { current.team1.shortName },
                squad = parsedSquad1
            ),
            team2 = TeamInfo(
                fullName = team2Name.trim().ifEmpty { current.team2.fullName },
                shortName = team2Short.trim().uppercase().take(4).ifEmpty { current.team2.shortName },
                squad = parsedSquad2
            ),
            bat1 = current.bat1.copy(name = bat1Name.trim().ifEmpty { current.bat1.name }),
            bat2 = current.bat2.copy(name = bat2Name.trim().ifEmpty { current.bat2.name }),
            bowler = current.bowler.copy(name = bowlerName.trim().ifEmpty { current.bowler.name }),
            images = current.images.copy(
                flag1Uri = flag1Uri,
                flag2Uri = flag2Uri,
                bat1Uri = bat1Uri,
                bat2Uri = bat2Uri,
                bowlUri = bowlUri
            )
        )
        _uiState.update { it.copy(match = updated) }
        persistAndBroadcast(updated, includeImages = true)
    }

    suspend fun importPickedImage(uri: Uri, slot: ImageSlot): String? {
        return repository.persistPickedImage(uri, slot.key)
    }

    private fun parseSquadLines(raw: String, fallback: List<String>): List<String> {
        val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return lines.ifEmpty { fallback }
    }

    private fun applyMatchMutation(transform: (CricketMatchState) -> CricketMatchState) {
        val current = _uiState.value.match
        if (undoStack.size >= MAX_UNDO_HISTORY) {
            undoStack.removeFirst()
        }
        undoStack.addLast(current)
        val next = transform(current)
        _uiState.update {
            it.copy(
                match = next,
                canUndo = undoStack.isNotEmpty()
            )
        }
        persistAndBroadcast(next, includeImages = false)
    }

    private fun persistAndBroadcast(state: CricketMatchState, includeImages: Boolean) {
        viewModelScope.launch {
            repository.saveMatch(state)
        }
        if (_uiState.value.role == AppRole.CALL &&
            _uiState.value.bluetooth.status == BtConnectionStatus.CONNECTED
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                val packet = BluetoothSyncCodec.encodeStatePacket(state, includeImages = includeImages)
                bluetoothManager.sendPacket(packet)
            }
        }
    }

    private fun syncStateToDisplay(includeImages: Boolean) {
        val state = _uiState.value.match
        viewModelScope.launch(Dispatchers.IO) {
            val packet = BluetoothSyncCodec.encodeStatePacket(state, includeImages = includeImages)
            bluetoothManager.sendPacket(packet)
        }
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothManager.release()
    }

    companion object {
        private const val MAX_UNDO_HISTORY = 60
    }
}
