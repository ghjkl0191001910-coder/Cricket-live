package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CricketUiState
import com.example.ui.PlayerSlot
import com.example.ui.components.StadiumCard
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBorderSubtle
import com.example.ui.theme.EmeraldCardElevated
import com.example.ui.theme.EmeraldCardSolid
import com.example.ui.theme.MintDim
import com.example.ui.theme.MintMuted
import com.example.ui.theme.MintText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.StadiumBottom
import com.example.ui.theme.StadiumGold
import com.example.ui.theme.StadiumMid
import com.example.ui.theme.StadiumTop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquadsScreen(
    uiState: CricketUiState,
    isReadOnly: Boolean,
    onSelectTab: (Int) -> Unit,
    onAssignPlayer: (String, PlayerSlot) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val match = uiState.match
    val selectedTeam = if (uiState.selectedSquadTab == 1) match.team1 else match.team2
    var playerToAssign by remember { mutableStateOf<String?>(null) }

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
                    .padding(12.dp)
            ) {
                StadiumCard(modifier = Modifier.fillMaxSize()) {
                    // Top Back button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onBack)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("squads_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_label),
                            tint = MintMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.back_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MintMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.team_squads_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonEmerald,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Team Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TeamTabButton(
                            label = "${match.team1.fullName} (${match.team1.shortName})",
                            selected = uiState.selectedSquadTab == 1,
                            testTag = "tab_team_1",
                            onClick = { onSelectTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                        TeamTabButton(
                            label = "${match.team2.fullName} (${match.team2.shortName})",
                            selected = uiState.selectedSquadTab == 2,
                            testTag = "tab_team_2",
                            onClick = { onSelectTab(2) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "${selectedTeam.fullName} Squad (${selectedTeam.squad.size} Players)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = StadiumGold
                    )
                    if (!isReadOnly) {
                        Text(
                            text = "Tap any player to assign as Batsman or Bowler",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintDim
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (selectedTeam.squad.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.empty_squad_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MintMuted
                            )
                        }
                    } else {
                        BoxWithConstraints(modifier = Modifier.weight(1f)) {
                            val columns = if (maxWidth >= 500.dp) 3 else 2
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columns),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(selectedTeam.squad) { index, playerName ->
                                    val roleBadge = when {
                                        playerName == match.bat1.name && match.striker == 1 ->
                                            stringResource(R.string.striker_badge)
                                        playerName == match.bat2.name && match.striker == 2 ->
                                            stringResource(R.string.striker_badge)
                                        playerName == match.bat1.name || playerName == match.bat2.name ->
                                            stringResource(R.string.non_striker_badge)
                                        playerName == match.bowler.name ->
                                            stringResource(R.string.bowler_badge)
                                        else -> null
                                    }
                                    val isActive = roleBadge != null
                                    val itemShape = RoundedCornerShape(12.dp)

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(itemShape)
                                            .background(
                                                if (isActive) Color(0xFF14502D)
                                                else Color(0xCC04160D)
                                            )
                                            .border(
                                                width = if (isActive) 1.5.dp else 1.dp,
                                                color = if (isActive) NeonEmerald else EmeraldBorderSubtle,
                                                shape = itemShape
                                            )
                                            .then(
                                                if (!isReadOnly) {
                                                    Modifier.clickable(role = Role.Button) {
                                                        playerToAssign = playerName
                                                    }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 10.dp)
                                            .testTag("squad_player_${index + 1}")
                                    ) {
                                        Text(
                                            text = "${index + 1}.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MintMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = playerName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (isActive) StadiumGold else MintText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (roleBadge != null) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(NeonEmerald.copy(alpha = 0.2f))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = roleBadge,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = NeonEmerald
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    playerToAssign?.let { player ->
        ModalBottomSheet(
            onDismissRequest = { playerToAssign = null },
            containerColor = EmeraldCardSolid,
            contentColor = MintText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SportsCricket,
                        contentDescription = null,
                        tint = NeonEmerald
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${stringResource(R.string.assign_player_title)}: $player",
                        style = MaterialTheme.typography.titleMedium,
                        color = StadiumGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AssignSlotRow(label = stringResource(R.string.assign_as_bat1)) {
                    onAssignPlayer(player, PlayerSlot.BATSMAN_1)
                    playerToAssign = null
                }
                AssignSlotRow(label = stringResource(R.string.assign_as_bat2)) {
                    onAssignPlayer(player, PlayerSlot.BATSMAN_2)
                    playerToAssign = null
                }
                AssignSlotRow(label = stringResource(R.string.assign_as_bowler)) {
                    onAssignPlayer(player, PlayerSlot.BOWLER)
                    playerToAssign = null
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TeamTabButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(Color(0xFF0C5C2D), Color(0xFF17944A)))
                } else {
                    Brush.horizontalGradient(listOf(Color(0xCC03120A), Color(0xCC03120A)))
                }
            )
            .border(
                width = 1.5.dp,
                color = if (selected) NeonEmerald else Color(0xFF2B8F55),
                shape = shape
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else MintDim,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AssignSlotRow(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(EmeraldCardElevated)
            .border(1.dp, EmeraldBorder, RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White
        )
    }
}
