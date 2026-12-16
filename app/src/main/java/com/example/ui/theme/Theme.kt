package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StadiumColorScheme = darkColorScheme(
    primary = NeonEmerald,
    onPrimary = Color(0xFF032111),
    primaryContainer = EmeraldCardElevated,
    onPrimaryContainer = MintText,
    secondary = StadiumGold,
    onSecondary = Color(0xFF211B00),
    secondaryContainer = Color(0xFF154728),
    onSecondaryContainer = StadiumGold,
    tertiary = ExtraBlueTop,
    onTertiary = Color.White,
    background = StadiumBottom,
    onBackground = MintText,
    surface = EmeraldCardSolid,
    onSurface = MintText,
    surfaceVariant = EmeraldCardElevated,
    onSurfaceVariant = MintMuted,
    outline = EmeraldBorder,
    outlineVariant = EmeraldBorderSubtle,
    error = WicketRedTop,
    onError = Color.White
)

private val CricketShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CricketLiveTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StadiumColorScheme,
        typography = CricketTypography,
        shapes = CricketShapes,
        content = content
    )
}
