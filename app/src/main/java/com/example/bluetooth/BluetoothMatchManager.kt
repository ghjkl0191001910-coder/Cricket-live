package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.UUID

enum class BtConnectionStatus {
    DISCONNECTED,
    LISTENING,
    CONNECTING,
    CONNECTED
}

data class BluetoothDeviceUi(
    val name: String,
    val address: String,
    val isPaired: Boolean
)

data class BluetoothState(
    val isSupported: Boolean = true,
    val isEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val status: BtConnectionStatus = BtConnectionStatus.DISCONNECTED,
    val connectedDeviceName: String? = null,
    val connectedDeviceAddress: String? = null,
    val pairedDevices: List<BluetoothDeviceUi> = emptyList(),
    val discoveredDevices: List<BluetoothDeviceUi> = emptyList(),
    val isScanning: Boolean = false,
    val errorMessage: String? = null
)

@SuppressLint("MissingPermission")
class BluetoothMatchManager(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val bluetoothManager: BluetoothManager? =
        appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _state = MutableStateFlow(
        BluetoothState(
            isSupported = adapter != null,
            isEnabled = adapter?.isEnabled == true,
            hasPermissions = hasRequiredPermissions(appContext)
        )
    )
    val state: StateFlow<BluetoothState> = _state.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<String>(extraBufferCapacity = 32)
    val incomingMessages: SharedFlow<String> = _incomingMessages.asSharedFlow()

    private val _connectedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    val connectedEvents: SharedFlow<Unit> = _connectedEvents.asSharedFlow()

    private var serverSocket: BluetoothServerSocket? = null
    private var activeSocket: BluetoothSocket? = null
    private var writer: BufferedWriter? = null
    private var acceptJob: Job? = null
    private var connectJob: Job? = null
    private var readJob: Job? = null
    private var isReceiverRegistered = false

    private val btReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val btState = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    val enabled = btState == BluetoothAdapter.STATE_ON
                    _state.update { it.copy(isEnabled = enabled) }
                    if (enabled && hasRequiredPermissions(appContext)) {
                        refreshPairedDevices()
                    } else if (!enabled) {
                        disconnectInternal()
                    }
                }
                BluetoothDevice.ACTION_FOUND -> {
                    if (!hasScanPermission(appContext) || !hasConnectPermission(appContext)) return
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    device?.let { found ->
                        val addr = found.address ?: return
                        val name = runCatching { found.name }.getOrNull()?.takeIf { it.isNotBlank() } ?: addr
                        val paired = runCatching { found.bondState == BluetoothDevice.BOND_BONDED }.getOrDefault(false)
                        _state.update { current ->
                            if (current.discoveredDevices.any { it.address == addr } ||
                                current.pairedDevices.any { it.address == addr }
                            ) {
                                current
                            } else {
                                current.copy(
                                    discoveredDevices = current.discoveredDevices + BluetoothDeviceUi(
                                        name = name,
                                        address = addr,
                                        isPaired = paired
                                    )
                                )
                            }
                        }
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _state.update { it.copy(isScanning = false) }
                }
            }
        }
    }

    init {
        registerReceiverIfNeeded()
        refreshEnvironment()
    }

    fun refreshEnvironment() {
        val hasPerms = hasRequiredPermissions(appContext)
        val enabled = adapter?.isEnabled == true
        _state.update {
            it.copy(
                isSupported = adapter != null,
                isEnabled = enabled,
                hasPermissions = hasPerms
            )
        }
        if (hasPerms && enabled) {
            refreshPairedDevices()
        }
    }

    fun refreshPairedDevices() {
        val btAdapter = adapter ?: return
        if (!hasConnectPermission(appContext)) return
        val paired = runCatching {
            btAdapter.bondedDevices.orEmpty().map { dev ->
                BluetoothDeviceUi(
                    name = dev.name?.takeIf { it.isNotBlank() } ?: dev.address,
                    address = dev.address,
                    isPaired = true
                )
            }.sortedBy { it.name.lowercase() }
        }.getOrDefault(emptyList())
        _state.update { it.copy(pairedDevices = paired) }
    }

    fun startDiscovery() {
        val btAdapter = adapter ?: return
        if (!hasScanPermission(appContext) || !btAdapter.isEnabled) return
        _state.update { it.copy(discoveredDevices = emptyList(), isScanning = true, errorMessage = null) }
        runCatching {
            if (btAdapter.isDiscovering) btAdapter.cancelDiscovery()
            val started = btAdapter.startDiscovery()
            if (!started) {
                _state.update { it.copy(isScanning = false, errorMessage = "Unable to start scan.") }
            }
        }.onFailure { err ->
            _state.update { it.copy(isScanning = false, errorMessage = err.message) }
        }
    }

    fun stopDiscovery() {
        val btAdapter = adapter ?: return
        if (!hasScanPermission(appContext)) return
        runCatching {
            if (btAdapter.isDiscovering) btAdapter.cancelDiscovery()
        }
        _state.update { it.copy(isScanning = false) }
    }

    fun startDisplayHost() {
        val btAdapter = adapter
        if (btAdapter == null) {
            _state.update { it.copy(isSupported = false, errorMessage = "Bluetooth not supported") }
            return
        }
        if (!hasConnectPermission(appContext) || !btAdapter.isEnabled) {
            refreshEnvironment()
            return
        }
        if (acceptJob?.isActive == true || _state.value.status == BtConnectionStatus.CONNECTED) return

        acceptJob = scope.launch {
            while (isActive) {
                try {
                    _state.update {
                        it.copy(
                            status = BtConnectionStatus.LISTENING,
                            connectedDeviceName = null,
                            connectedDeviceAddress = null,
                            errorMessage = null
                        )
                    }
                    serverSocket?.closeQuietly()
                    val srv = btAdapter.listenUsingRfcommWithServiceRecord(SERVICE_NAME, SYNC_UUID)
                    serverSocket = srv
                    val socket = srv.accept()
                    srv.closeQuietly()
                    serverSocket = null

                    handleConnectedSocket(socket)
                    // Wait until read loop finishes before re-listening
                    readJob?.join()
                } catch (e: IOException) {
                    if (!isActive) break
                    Log.w(TAG, "Display host accept error: ${e.message}")
                    _state.update {
                        it.copy(
                            status = BtConnectionStatus.DISCONNECTED,
                            errorMessage = null
                        )
                    }
                    break
                }
            }
        }
    }

    fun connectToDisplay(address: String) {
        val btAdapter = adapter ?: return
        if (!hasConnectPermission(appContext) || !btAdapter.isEnabled) {
            refreshEnvironment()
            return
        }

        connectJob?.cancel()
        acceptJob?.cancel()
        disconnectInternal()

        connectJob = scope.launch {
            _state.update {
                it.copy(
                    status = BtConnectionStatus.CONNECTING,
                    errorMessage = null
                )
            }
            stopDiscovery()

            val device = runCatching { btAdapter.getRemoteDevice(address) }.getOrNull()
            if (device == null) {
                _state.update {
                    it.copy(
                        status = BtConnectionStatus.DISCONNECTED,
                        errorMessage = "Device not found"
                    )
                }
                return@launch
            }

            val socket = tryConnectSocket(device)
            if (socket == null) {
                _state.update {
                    it.copy(
                        status = BtConnectionStatus.DISCONNECTED,
                        errorMessage = "Could not connect to ${device.name ?: address}. Ensure Display mode is open on the other phone."
                    )
                }
                return@launch
            }

            handleConnectedSocket(socket)
        }
    }

    private fun tryConnectSocket(device: BluetoothDevice): BluetoothSocket? {
        runCatching {
            val secure = device.createRfcommSocketToServiceRecord(SYNC_UUID)
            secure.connect()
            return secure
        }
        return runCatching {
            val insecure = device.createInsecureRfcommSocketToServiceRecord(SYNC_UUID)
            insecure.connect()
            insecure
        }.getOrNull()
    }

    private fun handleConnectedSocket(socket: BluetoothSocket) {
        activeSocket = socket
        writer = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
        val remoteName = runCatching { socket.remoteDevice?.name }.getOrNull()
            ?.takeIf { it.isNotBlank() } ?: socket.remoteDevice?.address ?: "Display"
        val remoteAddr = socket.remoteDevice?.address

        _state.update {
            it.copy(
                status = BtConnectionStatus.CONNECTED,
                connectedDeviceName = remoteName,
                connectedDeviceAddress = remoteAddr,
                errorMessage = null
            )
        }
        _connectedEvents.tryEmit(Unit)

        readJob = scope.launch {
            try {
                val reader = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))
                while (isActive) {
                    val line = reader.readLine() ?: break
                    if (line.isNotBlank()) {
                        _incomingMessages.emit(line)
                    }
                }
            } catch (e: IOException) {
                Log.d(TAG, "Socket closed: ${e.message}")
            } finally {
                disconnectInternal()
            }
        }
    }

    fun sendPacket(line: String) {
        if (_state.value.status != BtConnectionStatus.CONNECTED) return
        scope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val w = writer ?: return@withContext
                    w.write(line)
                    w.newLine()
                    w.flush()
                } catch (e: IOException) {
                    Log.w(TAG, "Failed to send packet: ${e.message}")
                    disconnectInternal()
                }
            }
        }
    }

    fun disconnect() {
        acceptJob?.cancel()
        connectJob?.cancel()
        disconnectInternal()
    }

    private fun disconnectInternal() {
        readJob?.cancel()
        writer = null
        activeSocket?.closeQuietly()
        activeSocket = null
        serverSocket?.closeQuietly()
        serverSocket = null
        _state.update {
            it.copy(
                status = BtConnectionStatus.DISCONNECTED,
                connectedDeviceName = null,
                connectedDeviceAddress = null
            )
        }
    }

    fun release() {
        disconnect()
        if (isReceiverRegistered) {
            runCatching { appContext.unregisterReceiver(btReceiver) }
            isReceiverRegistered = false
        }
        scope.cancel()
    }

    private fun registerReceiverIfNeeded() {
        if (isReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        ContextCompat.registerReceiver(
            appContext,
            btReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        isReceiverRegistered = true
    }

    private fun BluetoothServerSocket.closeQuietly() {
        runCatching { close() }
    }

    private fun BluetoothSocket.closeQuietly() {
        runCatching { close() }
    }

    companion object {
        private const val TAG = "BluetoothMatchManager"
        private const val SERVICE_NAME = "CricketLiveSync"
        val SYNC_UUID: UUID = UUID.fromString("8d2f4c10-9a3b-4e7d-b5c2-11aabbccdd01")

        fun requiredPermissions(): Array<String> {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_ADVERTISE
                )
            } else {
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        fun hasConnectPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        fun hasScanPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_SCAN
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            }
        }

        fun hasRequiredPermissions(context: Context): Boolean {
            return hasConnectPermission(context) && hasScanPermission(context)
        }
    }
}
