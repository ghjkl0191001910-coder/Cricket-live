package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CricketScoringEngine
import com.example.model.BatsmanState
import com.example.model.BowlerState
import com.example.model.CricketMatchState
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBorderSubtle
import com.example.ui.theme.EmeraldCardSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintMuted
import com.example.ui.theme.MintText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PadGreenBorder
import com.example.ui.theme.PadGreenBottom
import com.example.ui.theme.PadGreenTop
import com.example.ui.theme.StadiumGold

@Composable
fun StadiumCard(
    modifier: Modifier = Modifier,
    borderColor: Color = EmeraldBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = borderColor.copy(alpha = 0.35f),
                spotColor = borderColor.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(EmeraldCardSurface)
            .border(1.5.dp, borderColor, shape)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun ScoreHeaderCard(
    match: CricketMatchState,
    onBattingPillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oversText = CricketScoringEngine.formatOvers(match.balls)
    val crrText = CricketScoringEngine.calculateRunRate(match.runs, match.balls)

    StadiumCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = match.tourney,
                    style = MaterialTheme.typography.labelMedium,
                    color = MintText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("tourney_name_text")
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.40f))
                    .border(1.dp, EmeraldBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessTime,
                    contentDescription = null,
                    tint = MintMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = match.matchTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MintMuted,
                    maxLines = 1,
                    modifier = Modifier.testTag("match_time_text")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TeamColumn(
                fullName = match.team1.fullName,
                shortName = match.team1.shortName,
                flagUri = match.images.flag1Uri,
                flagCd = stringResource(R.string.cd_team1_flag),
                isBatting = match.battingTeamIndex == 1,
                modifier = Modifier.weight(0.28f)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(0.44f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "${match.runs}/${match.wickets}",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 40.sp,
                    lineHeight = 42.sp,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.testTag("main_score_text")
                )
                Text(
                    text = stringResource(R.string.overs_format, oversText),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MintMuted,
                    modifier = Modifier.testTag("overs_text")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0C5C2D), Color(0xFF17944A))
                            )
                        )
                        .border(1.dp, NeonEmerald, RoundedCornerShape(16.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = onBattingPillClick
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            R.string.batting_suffix,
                            match.activeBattingTeam.shortName
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = StadiumGold,
                        maxLines = 1,
                        modifier = Modifier.testTag("batting_pill_text")
                    )
                }
            }

            TeamColumn(
                fullName = match.team2.fullName,
                shortName = match.team2.shortName,
                flagUri = match.images.flag2Uri,
                flagCd = stringResource(R.string.cd_team2_flag),
                isBatting = match.battingTeamIndex == 2,
                modifier = Modifier.weight(0.28f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(EmeraldBorder.copy(alpha = 0.25f))
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${stringResource(R.string.rr_label)} ",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MintText
            )
            Text(
                text = crrText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = StadiumGold,
                modifier = Modifier.testTag("rr_value_text")
            )
            Text(
                text = "   |   ",
                style = MaterialTheme.typography.bodyMedium,
                color = EmeraldBorder.copy(alpha = 0.6f)
            )
            Text(
                text = "${stringResource(R.string.crr_label)} ",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MintText
            )
            Text(
                text = crrText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = StadiumGold,
                modifier = Modifier.testTag("crr_value_text")
            )
        }
    }
}

@Composable
private fun TeamColumn(
    fullName: String,
    shortName: String,
    flagUri: String?,
    flagCd: String,
    isBatting: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        TeamFlagBadge(
            shortName = shortName,
            customImagePath = flagUri,
            contentDescription = flagCd,
            size = 66.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = fullName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (isBatting) Color.White else MintText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = shortName.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MintMuted,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun BatsmanCard(
    batsman: BatsmanState,
    imagePath: String?,
    isStriker: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    interactive: Boolean = true
) {
    val borderColor by animateColorAsState(
        targetValue = if (isStriker) NeonEmerald else EmeraldBorderSubtle,
        label = "batsmanBorder"
    )
    val shape = RoundedCornerShape(18.dp)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .shadow(
                elevation = if (isStriker) 10.dp else 4.dp,
                shape = shape,
                ambientColor = borderColor.copy(alpha = 0.45f),
                spotColor = borderColor.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(EmeraldCardSurface)
            .border(if (isStriker) 1.8.dp else 1.2.dp, borderColor, shape)
            .then(
                if (interactive) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(10.dp)
            .testTag(testTag)
    ) {
        PlayerAvatar(
            customImagePath = imagePath,
            contentDescription = contentDescription,
            size = 52.dp,
            isCircle = false,
            isHighlighted = isStriker
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = batsman.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MintText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isStriker) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(NeonEmerald)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${batsman.runs}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = StadiumGold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "(${batsman.balls})",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun BowlerCard(
    bowler: BowlerState,
    imagePath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = EmeraldBorder.copy(alpha = 0.35f),
                spotColor = EmeraldBorder.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(EmeraldCardSurface)
            .border(1.5.dp, EmeraldBorder, shape)
            .then(
                if (interactive) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("bowler_card")
    ) {
        PlayerAvatar(
            customImagePath = imagePath,
            contentDescription = stringResource(R.string.cd_bowler_photo),
            size = 48.dp,
            isCircle = true,
            isHighlighted = true
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.Start) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SportsCricket,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = bowler.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("bowler_name_text")
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = CricketScoringEngine.formatBowlerStats(bowler),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = StadiumGold,
                modifier = Modifier.testTag("bowler_stat_text")
            )
        }
    }
}

@Composable
fun ScoringPadButton(
    label: String,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    icon: ImageVector? = null,
    topColor: Color = PadGreenTop,
    bottomColor: Color = PadGreenBottom,
    borderColor: Color = PadGreenBorder,
    enabled: Boolean = true,
    horizontalLayout: Boolean = false,
    testTag: String = "",
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "padScale"
    )

    val shape = RoundedCornerShape(16.dp)
    val effectiveAlpha = if (enabled) 1f else 0.45f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = effectiveAlpha
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
            .shadow(
                elevation = if (isPressed) 2.dp else 6.dp,
                shape = shape,
                ambientColor = borderColor.copy(alpha = 0.45f),
                spotColor = borderColor.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.5.dp, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 10.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (horizontalLayout) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                if (label.isNotEmpty()) {
                    Text(
                        text = label,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = if (subLabel == null) 21.sp else 12.sp,
                        color = Color.White,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
                if (subLabel != null) {
                    Text(
                        text = subLabel,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.95f),
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
