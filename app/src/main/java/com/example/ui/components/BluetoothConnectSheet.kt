package com.example.ui.components

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsBluetooth
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.bluetooth.BluetoothDeviceUi
import com.example.bluetooth.BluetoothMatchManager
import com.example.bluetooth.BluetoothState
import com.example.bluetooth.BtConnectionStatus
import com.example.ui.AppRole
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBorderSubtle
import com.example.ui.theme.EmeraldCardElevated
import com.example.ui.theme.EmeraldCardSolid
import com.example.ui.theme.ExtraBlueBorder
import com.example.ui.theme.ExtraBlueTop
import com.example.ui.theme.MintDim
import com.example.ui.theme.MintMuted
import com.example.ui.theme.MintText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StadiumGold
import com.example.ui.theme.WicketRedTop

@Composable
fun RoleTopBar(
    role: AppRole,
    bluetooth: BluetoothState,
    onSwitchMode: () -> Unit,
    onOpenBluetooth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDisplay = role == AppRole.DISPLAY
    val roleLabel = stringResource(
        if (isDisplay) R.string.role_badge_display else R.string.role_badge_call
    )
    val btLabel = when (bluetooth.status) {
        BtConnectionStatus.CONNECTED -> stringResource(
            R.string.bt_status_connected,
            bluetooth.connectedDeviceName ?: "Device"
        )
        BtConnectionStatus.LISTENING -> stringResource(R.string.bt_status_listening)
        BtConnectionStatus.CONNECTING -> stringResource(R.string.bt_status_connecting)
        BtConnectionStatus.DISCONNECTED -> if (isDisplay) {
            stringResource(R.string.bt_host_display)
        } else {
            stringResource(R.string.bt_connect_display)
        }
    }
    val statusColor = when (bluetooth.status) {
        BtConnectionStatus.CONNECTED -> NeonEmerald
        BtConnectionStatus.LISTENING, BtConnectionStatus.CONNECTING -> StadiumGold
        BtConnectionStatus.DISCONNECTED -> ExtraBlueBorder
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Role badge + Switch mode pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(EmeraldCardSolid)
                .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onSwitchMode)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("switch_mode_button")
        ) {
            Icon(
                imageVector = if (isDisplay) Icons.Rounded.Cast else Icons.Rounded.TouchApp,
                contentDescription = null,
                tint = if (isDisplay) ExtraBlueBorder else NeonEmerald,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = roleLabel,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = stringResource(R.string.switch_mode),
                tint = MintMuted,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Bluetooth connection chip
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f, fill = false)
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(EmeraldCardSolid)
                .border(1.5.dp, statusColor, RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onOpenBluetooth)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("bt_status_chip")
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = when (bluetooth.status) {
                    BtConnectionStatus.CONNECTED -> Icons.Rounded.BluetoothConnected
                    BtConnectionStatus.LISTENING, BtConnectionStatus.CONNECTING -> Icons.Rounded.BluetoothSearching
                    BtConnectionStatus.DISCONNECTED -> Icons.Rounded.Bluetooth
                },
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = btLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothConnectSheet(
    role: AppRole,
    bluetooth: BluetoothState,
    onDismiss: () -> Unit,
    onPermissionsResult: () -> Unit,
    onStartHost: () -> Unit,
    onConnectDevice: (String) -> Unit,
    onScanNearby: () -> Unit,
    onDisconnect: () -> Unit,
    onSyncNow: () -> Unit
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onPermissionsResult()
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onPermissionsResult()
    }

    val discoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onStartHost()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = EmeraldCardSolid,
        contentColor = MintText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.BluetoothConnected,
                    contentDescription = null,
                    tint = NeonEmerald
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (role == AppRole.DISPLAY) R.string.bt_sheet_title_display
                        else R.string.bt_sheet_title_call
                    ),
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            }

            if (!bluetooth.isSupported) {
                Text(
                    text = stringResource(R.string.bt_unsupported),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WicketRedTop
                )
            } else if (!bluetooth.hasPermissions) {
                Text(
                    text = stringResource(R.string.bt_permission_needed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MintMuted
                )
                Button(
                    onClick = {
                        permissionLauncher.launch(BluetoothMatchManager.requiredPermissions())
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonEmerald,
                        contentColor = Color(0xFF032111)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bt_grant_permission),
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (!bluetooth.isEnabled) {
                Text(
                    text = stringResource(R.string.bt_enable_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MintMuted
                )
                Button(
                    onClick = {
                        enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExtraBlueTop,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bt_turn_on),
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Active status banner
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldCardElevated)
                        .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (bluetooth.status) {
                                BtConnectionStatus.CONNECTED -> stringResource(
                                    R.string.bt_status_connected,
                                    bluetooth.connectedDeviceName ?: "Device"
                                )
                                BtConnectionStatus.LISTENING -> stringResource(R.string.bt_status_listening)
                                BtConnectionStatus.CONNECTING -> stringResource(R.string.bt_status_connecting)
                                BtConnectionStatus.DISCONNECTED -> stringResource(R.string.bt_status_disconnected)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = StadiumGold
                        )
                        bluetooth.errorMessage?.let { err ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelSmall,
                                color = WicketRedTop
                            )
                        }
                    }

                    if (bluetooth.status == BtConnectionStatus.CONNECTED) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (role == AppRole.CALL) {
                                OutlinedButton(
                                    onClick = onSyncNow,
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = stringResource(R.string.bt_sync_now),
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onDisconnect,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = stringResource(R.string.bt_disconnect),
                                    tint = WicketRedTop,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (role == AppRole.DISPLAY) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onStartHost,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonEmerald,
                                contentColor = Color(0xFF032111)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.bt_start_listening),
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                                    putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300)
                                }
                                discoverableLauncher.launch(intent)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.bt_make_discoverable),
                                color = MintText,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    // CALL mode: scan & select Display device
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onScanNearby,
                            enabled = !bluetooth.isScanning,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ExtraBlueTop,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            if (bluetooth.isScanning) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.bt_scanning))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.BluetoothSearching,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.bt_scan_nearby))
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SettingsBluetooth,
                                contentDescription = null,
                                tint = MintMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.bt_open_system_settings),
                                color = MintText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        if (bluetooth.pairedDevices.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.bt_paired_devices),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonEmerald
                                )
                            }
                            items(bluetooth.pairedDevices, key = { "p_${it.address}" }) { dev ->
                                DevicePickerRow(
                                    device = dev,
                                    isConnected = dev.address == bluetooth.connectedDeviceAddress,
                                    onClick = { onConnectDevice(dev.address) }
                                )
                            }
                        }
                        if (bluetooth.discoveredDevices.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.bt_discovered_devices),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StadiumGold
                                )
                            }
                            items(bluetooth.discoveredDevices, key = { "d_${it.address}" }) { dev ->
                                DevicePickerRow(
                                    device = dev,
                                    isConnected = dev.address == bluetooth.connectedDeviceAddress,
                                    onClick = { onConnectDevice(dev.address) }
                                )
                            }
                        }
                        if (bluetooth.pairedDevices.isEmpty() && bluetooth.discoveredDevices.isEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.bt_no_paired_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MintDim,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DevicePickerRow(
    device: BluetoothDeviceUi,
    isConnected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(shape)
            .background(if (isConnected) Color(0xFF14502D) else EmeraldCardElevated)
            .border(1.dp, if (isConnected) NeonEmerald else EmeraldBorder, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = device.address,
                style = MaterialTheme.typography.labelSmall,
                color = MintDim
            )
        }
        Text(
            text = if (isConnected) "CONNECTED" else "CONNECT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = if (isConnected) NeonEmerald else StadiumGold
        )
    }
}
