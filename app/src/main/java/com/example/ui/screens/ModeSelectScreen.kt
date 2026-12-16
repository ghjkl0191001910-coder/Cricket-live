package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.AppRole
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCardSurface
import com.example.ui.theme.ExtraBlueBorder
import com.example.ui.theme.ExtraBlueBottom
import com.example.ui.theme.ExtraBlueTop
import com.example.ui.theme.MintMuted
import com.example.ui.theme.MintText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PadGreenBottom
import com.example.ui.theme.PadGreenTop
import com.example.ui.theme.StadiumBottom
import com.example.ui.theme.StadiumGold
import com.example.ui.theme.StadiumMid
import com.example.ui.theme.StadiumTop

@Composable
fun ModeSelectScreen(
    onSelectRole: (AppRole) -> Unit
) {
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
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .shadow(16.dp, CircleShape, ambientColor = NeonEmerald, spotColor = NeonEmerald)
                        .clip(CircleShape)
                        .border(2.dp, NeonEmerald, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cricket_badge_1797407084415),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BluetoothConnected,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_select_title),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            color = Color.White,
                            letterSpacing = 0.8.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.mode_select_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MintMuted,
                        textAlign = TextAlign.Center
                    )
                }

                RoleSelectionCard(
                    title = stringResource(R.string.role_display_title),
                    description = stringResource(R.string.role_display_desc),
                    badgeText = "VIEW ONLY • NO BUTTONS",
                    icon = Icons.Rounded.Cast,
                    accentColor = ExtraBlueBorder,
                    gradientColors = listOf(ExtraBlueTop.copy(alpha = 0.28f), ExtraBlueBottom.copy(alpha = 0.45f)),
                    testTag = "role_display_card",
                    onClick = { onSelectRole(AppRole.DISPLAY) }
                )

                RoleSelectionCard(
                    title = stringResource(R.string.role_call_title),
                    description = stringResource(R.string.role_call_desc),
                    badgeText = "REMOTE CONTROLLER",
                    icon = Icons.Rounded.TouchApp,
                    accentColor = NeonEmerald,
                    gradientColors = listOf(PadGreenTop.copy(alpha = 0.65f), PadGreenBottom.copy(alpha = 0.85f)),
                    testTag = "role_call_card",
                    onClick = { onSelectRole(AppRole.CALL) }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldCardSurface)
                        .border(1.dp, EmeraldBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsCricket,
                        contentDescription = null,
                        tint = StadiumGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "1. Open Display on Phone A  •  2. Connect from Call on Phone B",
                        style = MaterialTheme.typography.labelSmall,
                        color = MintText
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleSelectionCard(
    title: String,
    description: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 112.dp)
            .shadow(12.dp, shape, ambientColor = accentColor.copy(alpha = 0.4f), spotColor = accentColor.copy(alpha = 0.4f))
            .clip(shape)
            .background(Brush.linearGradient(gradientColors))
            .border(1.8.dp, accentColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .border(1.5.dp, accentColor.copy(alpha = 0.8f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                    letterSpacing = 0.5.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MintText.copy(alpha = 0.9f)
            )
        }
    }
}
