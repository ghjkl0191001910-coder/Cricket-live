package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Outbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsBaseball
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ExtraType
import com.example.ui.AppRole
import com.example.ui.CricketUiState
import com.example.ui.components.BatsmanCard
import com.example.ui.components.BowlerCard
import com.example.ui.components.RoleTopBar
import com.example.ui.components.ScoreHeaderCard
import com.example.ui.components.ScoringPadButton
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCardElevated
import com.example.ui.theme.EmeraldCardSolid
import com.example.ui.theme.ExtraBlueBorder
import com.example.ui.theme.ExtraBlueBottom
import com.example.ui.theme.ExtraBlueTop
import com.example.ui.theme.FourGreenBorder
import com.example.ui.theme.FourGreenBottom
import com.example.ui.theme.FourGreenTop
import com.example.ui.theme.MintMuted
import com.example.ui.theme.MintText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SixGreenBorder
import com.example.ui.theme.SixGreenBottom
import com.example.ui.theme.SixGreenTop
import com.example.ui.theme.SquadTealBorder
import com.example.ui.theme.SquadTealBottom
import com.example.ui.theme.SquadTealTop
import com.example.ui.theme.StadiumBottom
import com.example.ui.theme.StadiumGold
import com.example.ui.theme.StadiumMid
import com.example.ui.theme.StadiumTop
import com.example.ui.theme.SwapAmberBorder
import com.example.ui.theme.SwapAmberBottom
import com.example.ui.theme.SwapAmberTop
import com.example.ui.theme.UndoVioletBorder
import com.example.ui.theme.UndoVioletBottom
import com.example.ui.theme.UndoVioletTop
import com.example.ui.theme.WicketRedBorder
import com.example.ui.theme.WicketRedBottom
import com.example.ui.theme.WicketRedTop

/**
 * Remote controller screen ("কল") that controls scoring, squads, and settings
 * and syncs every update over Bluetooth to the Display device.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallControlScreen(
    uiState: CricketUiState,
    onSwitchMode: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onRun: (Int) -> Unit,
    onWicket: () -> Unit,
    onExtra: (ExtraType) -> Unit,
    onUndo: () -> Unit,
    onSwap: () -> Unit,
    onRequestReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onDismissReset: () -> Unit,
    onSelectNextBatsman: (String) -> Unit,
    onDismissNextBatsman: () -> Unit,
    onOpenSquads: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler { onSwitchMode() }

    val match = uiState.match

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenSettings,
                shape = CircleShape,
                containerColor = EmeraldCardSolid,
                contentColor = NeonEmerald,
                modifier = Modifier
                    .border(1.5.dp, EmeraldBorder, CircleShape)
                    .testTag("settings_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.settings_button_cd)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(StadiumTop, StadiumMid, StadiumBottom)
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoleTopBar(
                    role = AppRole.CALL,
                    bluetooth = uiState.bluetooth,
                    onSwitchMode = onSwitchMode,
                    onOpenBluetooth = onOpenBluetooth
                )

                ScoreHeaderCard(
                    match = match,
                    onBattingPillClick = { onOpenSquads(match.battingTeamIndex) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BatsmanCard(
                        batsman = match.bat1,
                        imagePath = match.images.bat1Uri,
                        isStriker = match.striker == 1,
                        contentDescription = stringResource(R.string.cd_batsman1_photo),
                        onClick = { onOpenSquads(match.battingTeamIndex) },
                        testTag = "batsman1_card",
                        modifier = Modifier.weight(1f)
                    )
                    BatsmanCard(
                        batsman = match.bat2,
                        imagePath = match.images.bat2Uri,
                        isStriker = match.striker == 2,
                        contentDescription = stringResource(R.string.cd_batsman2_photo),
                        onClick = { onOpenSquads(match.battingTeamIndex) },
                        testTag = "batsman2_card",
                        modifier = Modifier.weight(1f)
                    )
                }

                val bowlingTeamIndex = if (match.battingTeamIndex == 1) 2 else 1
                BowlerCard(
                    bowler = match.bowler,
                    imagePath = match.images.bowlUri,
                    onClick = { onOpenSquads(bowlingTeamIndex) }
                )

                // Row 1: 0, 1, 2, 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    ScoringPadButton(
                        label = "0",
                        testTag = "btn_run_0",
                        onClick = { onRun(0) },
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "1",
                        testTag = "btn_run_1",
                        onClick = { onRun(1) },
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "2",
                        testTag = "btn_run_2",
                        onClick = { onRun(2) },
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "3",
                        testTag = "btn_run_3",
                        onClick = { onRun(3) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: 4, 6, WICKET, WIDE +1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    ScoringPadButton(
                        label = "4",
                        topColor = FourGreenTop,
                        bottomColor = FourGreenBottom,
                        borderColor = FourGreenBorder,
                        testTag = "btn_run_4",
                        onClick = { onRun(4) },
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "6",
                        topColor = SixGreenTop,
                        bottomColor = SixGreenBottom,
                        borderColor = SixGreenBorder,
                        testTag = "btn_run_6",
                        onClick = { onRun(6) },
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "",
                        subLabel = stringResource(R.string.wicket_label),
                        icon = Icons.Rounded.Outbox,
                        topColor = WicketRedTop,
                        bottomColor = WicketRedBottom,
                        borderColor = WicketRedBorder,
                        testTag = "btn_wicket",
                        onClick = onWicket,
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "",
                        subLabel = stringResource(R.string.wide_label),
                        icon = Icons.Rounded.DirectionsRun,
                        topColor = ExtraBlueTop,
                        bottomColor = ExtraBlueBottom,
                        borderColor = ExtraBlueBorder,
                        testTag = "btn_wide",
                        onClick = { onExtra(ExtraType.WIDE) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 3: NO BALL +1, BYE +1, LEG BYE +1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    ScoringPadButton(
                        label = "",
                        subLabel = stringResource(R.string.noball_label),
                        icon = Icons.Rounded.SportsBaseball,
                        topColor = ExtraBlueTop,
                        bottomColor = ExtraBlueBottom,
                        borderColor = ExtraBlueBorder,
                        testTag = "btn_noball",
                        onClick = { onExtra(ExtraType.NOBALL) },
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "",
                        subLabel = stringResource(R.string.bye_label),
                        icon = Icons.Rounded.Bolt,
                        topColor = ExtraBlueTop,
                        bottomColor = ExtraBlueBottom,
                        borderColor = ExtraBlueBorder,
                        testTag = "btn_bye",
                        onClick = { onExtra(ExtraType.BYE) },
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = "",
                        subLabel = stringResource(R.string.legbye_label),
                        icon = Icons.Rounded.DirectionsRun,
                        topColor = ExtraBlueTop,
                        bottomColor = ExtraBlueBottom,
                        borderColor = ExtraBlueBorder,
                        testTag = "btn_legbye",
                        onClick = { onExtra(ExtraType.LEGBYE) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 4: Undo, Swap, Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    ScoringPadButton(
                        label = stringResource(R.string.undo_label),
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        topColor = UndoVioletTop,
                        bottomColor = UndoVioletBottom,
                        borderColor = UndoVioletBorder,
                        enabled = uiState.canUndo,
                        horizontalLayout = true,
                        testTag = "btn_undo",
                        onClick = onUndo,
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = stringResource(R.string.swap_label),
                        icon = Icons.Rounded.SwapHoriz,
                        topColor = SwapAmberTop,
                        bottomColor = SwapAmberBottom,
                        borderColor = SwapAmberBorder,
                        horizontalLayout = true,
                        testTag = "btn_swap",
                        onClick = onSwap,
                        modifier = Modifier.weight(1f)
                    )
                    ScoringPadButton(
                        label = stringResource(R.string.reset_label),
                        icon = Icons.Rounded.Refresh,
                        topColor = WicketRedTop,
                        bottomColor = WicketRedBottom,
                        borderColor = WicketRedBorder,
                        horizontalLayout = true,
                        testTag = "btn_reset",
                        onClick = onRequestReset,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 5: Team Squads Button
                ScoringPadButton(
                    label = stringResource(R.string.team_squads_button),
                    icon = Icons.Rounded.Groups,
                    topColor = SquadTealTop,
                    bottomColor = SquadTealBottom,
                    borderColor = SquadTealBorder,
                    horizontalLayout = true,
                    testTag = "btn_team_squads",
                    onClick = { onOpenSquads(match.battingTeamIndex) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    if (uiState.showResetDialog) {
        AlertDialog(
            onDismissRequest = onDismissReset,
            containerColor = EmeraldCardSolid,
            titleContentColor = NeonEmerald,
            textContentColor = MintText,
            title = { Text(stringResource(R.string.reset_dialog_title)) },
            text = { Text(stringResource(R.string.reset_dialog_message)) },
            confirmButton = {
                Button(
                    onClick = onConfirmReset,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WicketRedTop,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.confirm_reset))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissReset,
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text(stringResource(R.string.cancel), color = MintMuted)
                }
            }
        )
    }

    if (uiState.dismissedStrikerSlotForReplacement != null) {
        val battingSquad = match.activeBattingTeam.squad.filter {
            it != match.bat1.name && it != match.bat2.name
        }
        ModalBottomSheet(
            onDismissRequest = onDismissNextBatsman,
            containerColor = EmeraldCardSolid,
            contentColor = MintText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.next_batsman_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = StadiumGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                val candidates = battingSquad.ifEmpty { match.activeBattingTeam.squad }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    items(candidates) { player ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldCardElevated)
                                .border(1.dp, EmeraldBorder, RoundedCornerShape(12.dp))
                                .clickable { onSelectNextBatsman(player) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = player,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
