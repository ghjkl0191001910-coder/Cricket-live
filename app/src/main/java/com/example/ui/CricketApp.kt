package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.BluetoothConnectSheet
import com.example.ui.screens.CallControlScreen
import com.example.ui.screens.DisplayScreen
import com.example.ui.screens.ModeSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SquadsScreen

object CricketRoutes {
    const val MODE_SELECT = "mode_select"
    const val DISPLAY = "display"
    const val CALL = "call"
    const val SQUADS = "squads"
    const val SETTINGS = "settings"
}

@Composable
fun CricketApp(
    viewModel: CricketViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    fun switchMode() {
        viewModel.selectRole(AppRole.NONE)
        navController.navigate(CricketRoutes.MODE_SELECT) {
            popUpTo(CricketRoutes.MODE_SELECT) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = CricketRoutes.MODE_SELECT
    ) {
        composable(CricketRoutes.MODE_SELECT) {
            ModeSelectScreen(
                onSelectRole = { selectedRole ->
                    viewModel.selectRole(selectedRole)
                    val targetRoute = if (selectedRole == AppRole.DISPLAY) {
                        CricketRoutes.DISPLAY
                    } else {
                        CricketRoutes.CALL
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(CricketRoutes.MODE_SELECT) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(CricketRoutes.DISPLAY) {
            DisplayScreen(
                uiState = uiState,
                onSwitchMode = ::switchMode,
                onOpenBluetooth = viewModel::openBluetoothSheet,
                onOpenSquadsViewOnly = { initialTab ->
                    viewModel.selectSquadTab(initialTab)
                    navController.navigate(CricketRoutes.SQUADS) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(CricketRoutes.CALL) {
            CallControlScreen(
                uiState = uiState,
                onSwitchMode = ::switchMode,
                onOpenBluetooth = viewModel::openBluetoothSheet,
                onRun = viewModel::onRun,
                onWicket = viewModel::onWicket,
                onExtra = viewModel::onExtra,
                onUndo = viewModel::onUndo,
                onSwap = viewModel::onSwapStriker,
                onRequestReset = viewModel::requestResetDialog,
                onConfirmReset = viewModel::confirmResetScore,
                onDismissReset = viewModel::dismissResetDialog,
                onSelectNextBatsman = viewModel::selectNextBatsman,
                onDismissNextBatsman = viewModel::dismissNextBatsmanSheet,
                onOpenSquads = { initialTab ->
                    viewModel.selectSquadTab(initialTab)
                    navController.navigate(CricketRoutes.SQUADS) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = {
                    navController.navigate(CricketRoutes.SETTINGS) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(CricketRoutes.SQUADS) {
            SquadsScreen(
                uiState = uiState,
                isReadOnly = uiState.role == AppRole.DISPLAY,
                onSelectTab = viewModel::selectSquadTab,
                onAssignPlayer = viewModel::assignPlayerFromSquad,
                onBack = { navController.popBackStack() }
            )
        }

        composable(CricketRoutes.SETTINGS) {
            SettingsScreen(
                match = uiState.match,
                onImportImage = viewModel::importPickedImage,
                onSaveAndBack = { tourney,
                                  matchTime,
                                  battingTeamIndex,
                                  team1Name,
                                  team1Short,
                                  team1SquadText,
                                  team2Name,
                                  team2Short,
                                  team2SquadText,
                                  bat1Name,
                                  bat2Name,
                                  bowlerName,
                                  flag1Uri,
                                  flag2Uri,
                                  bat1Uri,
                                  bat2Uri,
                                  bowlUri ->
                    viewModel.saveSettings(
                        tourney = tourney,
                        matchTime = matchTime,
                        battingTeamIndex = battingTeamIndex,
                        team1Name = team1Name,
                        team1Short = team1Short,
                        team1SquadText = team1SquadText,
                        team2Name = team2Name,
                        team2Short = team2Short,
                        team2SquadText = team2SquadText,
                        bat1Name = bat1Name,
                        bat2Name = bat2Name,
                        bowlerName = bowlerName,
                        flag1Uri = flag1Uri,
                        flag2Uri = flag2Uri,
                        bat1Uri = bat1Uri,
                        bat2Uri = bat2Uri,
                        bowlUri = bowlUri
                    )
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }

    if (uiState.showBluetoothSheet) {
        BluetoothConnectSheet(
            role = uiState.role,
            bluetooth = uiState.bluetooth,
            onDismiss = viewModel::dismissBluetoothSheet,
            onPermissionsResult = viewModel::onBluetoothPermissionsResult,
            onStartHost = viewModel::startDisplayHost,
            onConnectDevice = viewModel::connectToDisplayDevice,
            onScanNearby = viewModel::startNearbyScan,
            onDisconnect = viewModel::disconnectBluetooth,
            onSyncNow = viewModel::syncNow
        )
    }
}
