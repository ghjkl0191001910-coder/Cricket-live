package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldCardElevated
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StadiumGold
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TeamFlagBadge(
    shortName: String,
    customImagePath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    cornerRadius: Dp = 16.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = NeonEmerald,
                spotColor = NeonEmerald
            )
            .clip(shape)
            .background(Color(0xFF062012))
            .border(2.dp, EmeraldBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        if (!customImagePath.isNullOrBlank()) {
            AsyncImage(
                model = File(customImagePath),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            when (shortName.trim().uppercase()) {
                "BAN" -> BangladeshFlagCanvas(modifier = Modifier.fillMaxSize())
                "IND" -> IndiaFlagCanvas(modifier = Modifier.fillMaxSize())
                else -> DefaultTeamCrest(shortName = shortName)
            }
        }
    }
}

@Composable
private fun BangladeshFlagCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(color = Color(0xFF006A4E))
        drawCircle(
            color = Color(0xFFF42A41),
            radius = size.minDimension * 0.26f,
            center = Offset(size.width * 0.45f, size.height * 0.5f)
        )
    }
}

@Composable
private fun IndiaFlagCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val bandH = size.height / 3f
        drawRect(color = Color(0xFFFF9933), topLeft = Offset.Zero, size = Size(size.width, bandH))
        drawRect(color = Color.White, topLeft = Offset(0f, bandH), size = Size(size.width, bandH))
        drawRect(
            color = Color(0xFF138808),
            topLeft = Offset(0f, bandH * 2f),
            size = Size(size.width, size.height - bandH * 2f)
        )
        val center = Offset(size.width / 2f, size.height / 2f)
        val chakraRadius = bandH * 0.36f
        val navy = Color(0xFF000080)
        drawCircle(
            color = navy,
            radius = chakraRadius,
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )
        drawCircle(color = navy, radius = 1.8.dp.toPx(), center = center)
        for (i in 0 until 12) {
            val angle = (i * 30.0) * PI / 180.0
            val end = Offset(
                center.x + (chakraRadius * cos(angle)).toFloat(),
                center.y + (chakraRadius * sin(angle)).toFloat()
            )
            drawLine(
                color = navy,
                start = center,
                end = end,
                strokeWidth = 0.9.dp.toPx()
            )
        }
    }
}

@Composable
private fun DefaultTeamCrest(shortName: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(EmeraldCardElevated, Color(0xFF062012))
                )
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shortName.uppercase().take(4).ifEmpty { "TEAM" },
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            color = StadiumGold,
            maxLines = 1
        )
    }
}

@Composable
fun PlayerAvatar(
    customImagePath: String?,
    contentDescription: String,
    size: Dp = 54.dp,
    isCircle: Boolean = false,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = if (isCircle) CircleShape else RoundedCornerShape(14.dp)
    val borderColor = if (isHighlighted) NeonEmerald else MaterialTheme.colorScheme.outline
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF0A2B18))
            .border(if (isHighlighted) 2.dp else 1.5.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        if (!customImagePath.isNullOrBlank()) {
            AsyncImage(
                model = File(customImagePath),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_default_player_1797407083822),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
