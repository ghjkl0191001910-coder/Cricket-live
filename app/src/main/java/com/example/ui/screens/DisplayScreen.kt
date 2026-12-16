package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AppRole
import com.example.ui.CricketUiState
import com.example.ui.components.BatsmanCard
import com.example.ui.components.BowlerCard
import com.example.ui.components.RoleTopBar
import com.example.ui.components.ScoreHeaderCard
import com.example.ui.components.ScoringPadButton
import com.example.ui.theme.EmeraldBorderSubtle
import com.example.ui.theme.EmeraldCardSurface
import com.example.ui.theme.MintMuted
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SquadTealBorder
import com.example.ui.theme.SquadTealBottom
import com.example.ui.theme.SquadTealTop
import com.example.ui.theme.StadiumBottom
import com.example.ui.theme.StadiumMid
import com.example.ui.theme.StadiumTop

/**
 * Pure view-only scoreboard screen ("ডিসপ্লে").
 * All manual scoring buttons and editing controls are intentionally omitted;
 * updates arrive solely over Bluetooth from the "কল" (Call/Control) device.
 */
@Composable
fun DisplayScreen(
    uiState: CricketUiState,
    onSwitchMode: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenSquadsViewOnly: (Int) -> Unit
) {
    BackHandler { onSwitchMode() }

    val match = uiState.match

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoleTopBar(
                    role = AppRole.DISPLAY,
                    bluetooth = uiState.bluetooth,
                    onSwitchMode = onSwitchMode,
                    onOpenBluetooth = onOpenBluetooth
                )

                ScoreHeaderCard(
                    match = match,
                    onBattingPillClick = { onOpenSquadsViewOnly(match.battingTeamIndex) }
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
                        onClick = { },
                        interactive = false,
                        testTag = "display_batsman1_card",
                        modifier = Modifier.weight(1f)
                    )
                    BatsmanCard(
                        batsman = match.bat2,
                        imagePath = match.images.bat2Uri,
                        isStriker = match.striker == 2,
                        contentDescription = stringResource(R.string.cd_batsman2_photo),
                        onClick = { },
                        interactive = false,
                        testTag = "display_batsman2_card",
                        modifier = Modifier.weight(1f)
                    )
                }

                BowlerCard(
                    bowler = match.bowler,
                    imagePath = match.images.bowlUri,
                    onClick = { },
                    interactive = false
                )

                ScoringPadButton(
                    label = stringResource(R.string.team_squads_button),
                    icon = Icons.Rounded.Groups,
                    topColor = SquadTealTop,
                    bottomColor = SquadTealBottom,
                    borderColor = SquadTealBorder,
                    horizontalLayout = true,
                    testTag = "display_squads_button",
                    onClick = { onOpenSquadsViewOnly(match.battingTeamIndex) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmeraldCardSurface)
                        .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("display_remote_banner")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BluetoothConnected,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.display_remote_only_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MintMuted
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
