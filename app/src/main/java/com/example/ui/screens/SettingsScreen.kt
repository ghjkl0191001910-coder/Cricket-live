package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CricketMatchState
import com.example.ui.ImageSlot
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TeamFlagBadge
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBorderSubtle
import com.example.ui.theme.EmeraldCardElevated
import com.example.ui.theme.EmeraldCardSolid
import com.example.ui.theme.EmeraldCardSurface
import com.example.ui.theme.MintDim
import com.example.ui.theme.MintMuted
import com.example.ui.theme.MintText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StadiumBottom
import com.example.ui.theme.StadiumGold
import com.example.ui.theme.StadiumMid
import com.example.ui.theme.StadiumTop
import kotlinx.coroutines.launch

private enum class SettingsTab {
    MATCH,
    TEAMS,
    PLAYERS
}

@Composable
fun SettingsScreen(
    match: CricketMatchState,
    onImportImage: suspend (Uri, ImageSlot) -> String?,
    onSaveAndBack: (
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
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(SettingsTab.MATCH) }
    var activeTeamEditor by remember { mutableIntStateOf(1) }

    var tourney by remember(match.tourney) { mutableStateOf(match.tourney) }
    var matchTime by remember(match.matchTime) { mutableStateOf(match.matchTime) }
    var battingTeamIndex by remember(match.battingTeamIndex) { mutableIntStateOf(match.battingTeamIndex) }

    var team1Name by remember(match.team1.fullName) { mutableStateOf(match.team1.fullName) }
    var team1Short by remember(match.team1.shortName) { mutableStateOf(match.team1.shortName) }
    var team1Squad by remember(match.team1.squad) {
        mutableStateOf(match.team1.squad.joinToString("\n"))
    }
    var flag1Uri by remember(match.images.flag1Uri) { mutableStateOf(match.images.flag1Uri) }

    var team2Name by remember(match.team2.fullName) { mutableStateOf(match.team2.fullName) }
    var team2Short by remember(match.team2.shortName) { mutableStateOf(match.team2.shortName) }
    var team2Squad by remember(match.team2.squad) {
        mutableStateOf(match.team2.squad.joinToString("\n"))
    }
    var flag2Uri by remember(match.images.flag2Uri) { mutableStateOf(match.images.flag2Uri) }

    var bat1Name by remember(match.bat1.name) { mutableStateOf(match.bat1.name) }
    var bat1Uri by remember(match.images.bat1Uri) { mutableStateOf(match.images.bat1Uri) }

    var bat2Name by remember(match.bat2.name) { mutableStateOf(match.bat2.name) }
    var bat2Uri by remember(match.images.bat2Uri) { mutableStateOf(match.images.bat2Uri) }

    var bowlName by remember(match.bowler.name) { mutableStateOf(match.bowler.name) }
    var bowlUri by remember(match.images.bowlUri) { mutableStateOf(match.images.bowlUri) }

    var activePickerSlot by remember { mutableStateOf<ImageSlot?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            val slot = activePickerSlot
            if (uri != null && slot != null) {
                scope.launch {
                    val savedPath = onImportImage(uri, slot)
                    if (savedPath != null) {
                        when (slot) {
                            ImageSlot.FLAG_1 -> flag1Uri = savedPath
                            ImageSlot.FLAG_2 -> flag2Uri = savedPath
                            ImageSlot.BAT_1 -> bat1Uri = savedPath
                            ImageSlot.BAT_2 -> bat2Uri = savedPath
                            ImageSlot.BOWL -> bowlUri = savedPath
                        }
                    }
                }
            }
        }
    )

    fun launchPicker(slot: ImageSlot) {
        activePickerSlot = slot
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val battingSquadOptions = remember(battingTeamIndex, team1Squad, team2Squad) {
        val raw = if (battingTeamIndex == 1) team1Squad else team2Squad
        raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }
    val bowlingSquadOptions = remember(battingTeamIndex, team1Squad, team2Squad) {
        val raw = if (battingTeamIndex == 1) team2Squad else team1Squad
        raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Surface(
                color = StadiumBottom.copy(alpha = 0.96f),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = EmeraldBorder.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            onSaveAndBack(
                                tourney,
                                matchTime,
                                battingTeamIndex,
                                team1Name,
                                team1Short,
                                team1Squad,
                                team2Name,
                                team2Short,
                                team2Squad,
                                bat1Name,
                                bat2Name,
                                bowlName,
                                flag1Uri,
                                flag2Uri,
                                bat1Uri,
                                bat2Uri,
                                bowlUri
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonEmerald,
                            contentColor = Color(0xFF032111)
                        ),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("save_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.save_and_apply),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            letterSpacing = 0.4.sp
                        )
                    }
                }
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
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                // Header Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldCardSolid)
                            .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button, onClick = onBack)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("settings_back_button")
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
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            color = NeonEmerald,
                            letterSpacing = 0.4.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.settings_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MintDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3-Tab Segmented Navigation
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(EmeraldCardSolid)
                        .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SettingsCategoryTab(
                        label = stringResource(R.string.tab_match),
                        icon = Icons.Rounded.EmojiEvents,
                        selected = activeTab == SettingsTab.MATCH,
                        testTag = "settings_tab_match",
                        onClick = { activeTab = SettingsTab.MATCH },
                        modifier = Modifier.weight(1f)
                    )
                    SettingsCategoryTab(
                        label = stringResource(R.string.tab_teams),
                        icon = Icons.Rounded.Shield,
                        selected = activeTab == SettingsTab.TEAMS,
                        testTag = "settings_tab_teams",
                        onClick = { activeTab = SettingsTab.TEAMS },
                        modifier = Modifier.weight(1f)
                    )
                    SettingsCategoryTab(
                        label = stringResource(R.string.tab_players),
                        icon = Icons.Rounded.SportsCricket,
                        selected = activeTab == SettingsTab.PLAYERS,
                        testTag = "settings_tab_players",
                        onClick = { activeTab = SettingsTab.PLAYERS },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tab Content
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "settingsTabTransition",
                    modifier = Modifier.weight(1f)
                ) { tab ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (tab) {
                            SettingsTab.MATCH -> {
                                SettingsSectionCard(
                                    title = stringResource(R.string.section_match_info),
                                    icon = Icons.Rounded.EmojiEvents
                                ) {
                                    CricketTextField(
                                        value = tourney,
                                        onValueChange = { tourney = it },
                                        label = stringResource(R.string.label_tournament_name),
                                        leadingIcon = Icons.Rounded.EmojiEvents,
                                        testTag = "input_tourney"
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    CricketTextField(
                                        value = matchTime,
                                        onValueChange = { matchTime = it },
                                        label = stringResource(R.string.label_match_time),
                                        leadingIcon = Icons.Rounded.AccessTime,
                                        testTag = "input_match_time"
                                    )
                                }

                                SettingsSectionCard(
                                    title = stringResource(R.string.label_batting_team),
                                    icon = Icons.Rounded.SportsCricket
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        BattingTeamSelectorCard(
                                            fullName = team1Name.ifEmpty { "Team 1" },
                                            shortName = team1Short.ifEmpty { "T1" },
                                            flagUri = flag1Uri,
                                            selected = battingTeamIndex == 1,
                                            onClick = { battingTeamIndex = 1 },
                                            testTag = "batting_select_team1",
                                            modifier = Modifier.weight(1f)
                                        )
                                        BattingTeamSelectorCard(
                                            fullName = team2Name.ifEmpty { "Team 2" },
                                            shortName = team2Short.ifEmpty { "T2" },
                                            flagUri = flag2Uri,
                                            selected = battingTeamIndex == 2,
                                            onClick = { battingTeamIndex = 2 },
                                            testTag = "batting_select_team2",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            SettingsTab.TEAMS -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TeamSwitchPill(
                                        label = "${team1Short.uppercase().ifEmpty { "T1" }} • ${stringResource(R.string.section_team_1)}",
                                        selected = activeTeamEditor == 1,
                                        onClick = { activeTeamEditor = 1 },
                                        testTag = "settings_team1_pill",
                                        modifier = Modifier.weight(1f)
                                    )
                                    TeamSwitchPill(
                                        label = "${team2Short.uppercase().ifEmpty { "T2" }} • ${stringResource(R.string.section_team_2)}",
                                        selected = activeTeamEditor == 2,
                                        onClick = { activeTeamEditor = 2 },
                                        testTag = "settings_team2_pill",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (activeTeamEditor == 1) {
                                    TeamEditorSection(
                                        sectionTitle = stringResource(R.string.section_team_1),
                                        fullName = team1Name,
                                        onFullNameChange = { team1Name = it },
                                        shortName = team1Short,
                                        onShortNameChange = { if (it.length <= 4) team1Short = it.uppercase() },
                                        flagUri = flag1Uri,
                                        flagCd = stringResource(R.string.cd_team1_flag),
                                        onPickFlag = { launchPicker(ImageSlot.FLAG_1) },
                                        onResetFlag = { flag1Uri = null },
                                        squadText = team1Squad,
                                        onSquadTextChange = { team1Squad = it },
                                        nameTag = "input_team1_name",
                                        shortTag = "input_team1_short",
                                        pickFlagTag = "pick_flag1_button",
                                        squadTag = "input_team1_squad"
                                    )
                                } else {
                                    TeamEditorSection(
                                        sectionTitle = stringResource(R.string.section_team_2),
                                        fullName = team2Name,
                                        onFullNameChange = { team2Name = it },
                                        shortName = team2Short,
                                        onShortNameChange = { if (it.length <= 4) team2Short = it.uppercase() },
                                        flagUri = flag2Uri,
                                        flagCd = stringResource(R.string.cd_team2_flag),
                                        onPickFlag = { launchPicker(ImageSlot.FLAG_2) },
                                        onResetFlag = { flag2Uri = null },
                                        squadText = team2Squad,
                                        onSquadTextChange = { team2Squad = it },
                                        nameTag = "input_team2_name",
                                        shortTag = "input_team2_short",
                                        pickFlagTag = "pick_flag2_button",
                                        squadTag = "input_team2_squad"
                                    )
                                }
                            }

                            SettingsTab.PLAYERS -> {
                                PlayerEditorCard(
                                    title = stringResource(R.string.section_batsman_1),
                                    badge = if (match.striker == 1) stringResource(R.string.striker_badge) else null,
                                    name = bat1Name,
                                    onNameChange = { bat1Name = it },
                                    imagePath = bat1Uri,
                                    contentDescription = stringResource(R.string.cd_batsman1_photo),
                                    onPickPhoto = { launchPicker(ImageSlot.BAT_1) },
                                    onResetPhoto = { bat1Uri = null },
                                    squadSuggestions = battingSquadOptions,
                                    nameTag = "input_bat1_name",
                                    pickTag = "pick_bat1_button"
                                )

                                PlayerEditorCard(
                                    title = stringResource(R.string.section_batsman_2),
                                    badge = if (match.striker == 2) stringResource(R.string.striker_badge) else null,
                                    name = bat2Name,
                                    onNameChange = { bat2Name = it },
                                    imagePath = bat2Uri,
                                    contentDescription = stringResource(R.string.cd_batsman2_photo),
                                    onPickPhoto = { launchPicker(ImageSlot.BAT_2) },
                                    onResetPhoto = { bat2Uri = null },
                                    squadSuggestions = battingSquadOptions,
                                    nameTag = "input_bat2_name",
                                    pickTag = "pick_bat2_button"
                                )

                                PlayerEditorCard(
                                    title = stringResource(R.string.section_bowler),
                                    badge = stringResource(R.string.bowler_badge),
                                    name = bowlName,
                                    onNameChange = { bowlName = it },
                                    imagePath = bowlUri,
                                    contentDescription = stringResource(R.string.cd_bowler_photo),
                                    onPickPhoto = { launchPicker(ImageSlot.BOWL) },
                                    onResetPhoto = { bowlUri = null },
                                    squadSuggestions = bowlingSquadOptions,
                                    nameTag = "input_bowl_name",
                                    pickTag = "pick_bowl_button"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(
                if (selected) Brush.horizontalGradient(listOf(Color(0xFF0E6833), Color(0xFF199D50)))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) NeonEmerald else Color.Transparent,
                shape = shape
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) StadiumGold else MintDim,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = if (selected) Color.White else MintDim,
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    trailingBadge: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, ambientColor = EmeraldBorder.copy(alpha = 0.25f))
            .clip(shape)
            .background(EmeraldCardSurface)
            .border(1.2.dp, EmeraldBorder.copy(alpha = 0.65f), shape)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title.uppercase(),
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = NeonEmerald,
                    letterSpacing = 0.5.sp
                )
            }
            if (trailingBadge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldCardElevated)
                        .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = StadiumGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun BattingTeamSelectorCard(
    fullName: String,
    shortName: String,
    flagUri: String?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .defaultMinSize(minHeight = 110.dp)
            .clip(shape)
            .background(if (selected) Color(0xFF12492A) else Color(0xAA04160D))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NeonEmerald else EmeraldBorderSubtle,
                shape = shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(12.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            TeamFlagBadge(
                shortName = shortName,
                customImagePath = flagUri,
                contentDescription = fullName,
                size = 52.dp,
                cornerRadius = 12.dp
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(EmeraldCardSolid)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = fullName,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) Color.White else MintText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (selected) "BATTING NOW" else shortName.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            color = if (selected) StadiumGold else MintDim,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun TeamSwitchPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(if (selected) Color(0xFF145931) else EmeraldCardSolid)
            .border(
                width = 1.5.dp,
                color = if (selected) NeonEmerald else EmeraldBorderSubtle,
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
            color = if (selected) StadiumGold else MintDim,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TeamEditorSection(
    sectionTitle: String,
    fullName: String,
    onFullNameChange: (String) -> Unit,
    shortName: String,
    onShortNameChange: (String) -> Unit,
    flagUri: String?,
    flagCd: String,
    onPickFlag: () -> Unit,
    onResetFlag: () -> Unit,
    squadText: String,
    onSquadTextChange: (String) -> Unit,
    nameTag: String,
    shortTag: String,
    pickFlagTag: String,
    squadTag: String
) {
    val playerCount = remember(squadText) {
        squadText.lines().count { it.trim().isNotEmpty() }
    }

    SettingsSectionCard(
        title = sectionTitle,
        icon = Icons.Rounded.Shield
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.25f))
                .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(14.dp))
                .padding(10.dp)
        ) {
            TeamFlagBadge(
                shortName = shortName,
                customImagePath = flagUri,
                contentDescription = flagCd,
                size = 56.dp,
                cornerRadius = 14.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.label_team_flag),
                    style = MaterialTheme.typography.labelMedium,
                    color = MintText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PhotoPickerButton(onClick = onPickFlag, testTag = pickFlagTag)
                    if (flagUri != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        ResetPhotoButton(onClick = onResetFlag)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CricketTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                label = stringResource(R.string.label_full_name),
                testTag = nameTag,
                modifier = Modifier.weight(1.6f)
            )
            CricketTextField(
                value = shortName,
                onValueChange = onShortNameChange,
                label = stringResource(R.string.label_short_name),
                testTag = shortTag,
                modifier = Modifier.weight(1f)
            )
        }
    }

    SettingsSectionCard(
        title = stringResource(R.string.team_squads_title),
        icon = Icons.Rounded.Groups,
        trailingBadge = stringResource(R.string.players_count_badge, playerCount)
    ) {
        CricketTextField(
            value = squadText,
            onValueChange = onSquadTextChange,
            label = stringResource(R.string.label_team_players_hint),
            singleLine = false,
            minLines = 6,
            maxLines = 12,
            testTag = squadTag
        )
    }
}

@Composable
private fun PlayerEditorCard(
    title: String,
    badge: String?,
    name: String,
    onNameChange: (String) -> Unit,
    imagePath: String?,
    contentDescription: String,
    onPickPhoto: () -> Unit,
    onResetPhoto: () -> Unit,
    squadSuggestions: List<String>,
    nameTag: String,
    pickTag: String
) {
    SettingsSectionCard(
        title = title,
        icon = Icons.Rounded.Person,
        trailingBadge = badge
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            PlayerAvatar(
                customImagePath = imagePath,
                contentDescription = contentDescription,
                size = 56.dp,
                isCircle = false,
                isHighlighted = imagePath != null
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                CricketTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.label_name),
                    testTag = nameTag
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            PhotoPickerButton(onClick = onPickPhoto, testTag = pickTag)
            if (imagePath != null) {
                Spacer(modifier = Modifier.width(6.dp))
                ResetPhotoButton(onClick = onResetPhoto)
            }
        }

        if (squadSuggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.pick_from_squad),
                style = MaterialTheme.typography.labelSmall,
                color = MintDim
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                squadSuggestions.forEach { candidate ->
                    val isCurrent = candidate == name
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isCurrent) Color(0xFF145931) else EmeraldCardElevated)
                            .border(
                                width = 1.dp,
                                color = if (isCurrent) NeonEmerald else EmeraldBorderSubtle,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(role = Role.Button) { onNameChange(candidate) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = candidate,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCurrent) StadiumGold else MintText,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CricketTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            null
        },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonEmerald,
            unfocusedBorderColor = Color(0xFF2B8F55),
            focusedContainerColor = Color(0xD903120A),
            unfocusedContainerColor = Color(0xD903120A),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = NeonEmerald,
            unfocusedLabelColor = MintDim,
            cursorColor = NeonEmerald
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun PhotoPickerButton(
    onClick: () -> Unit,
    testTag: String
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            tint = NeonEmerald,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.choose_photo),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun ResetPhotoButton(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.RestartAlt,
            contentDescription = null,
            tint = MintMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(stringResource(R.string.reset_photo), color = MintMuted)
    }
}
