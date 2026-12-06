package com.jijiaban.overtime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jijiaban.overtime.ui.theme.Ink
import com.jijiaban.overtime.ui.theme.InkSoft

/**
 * 毛玻璃卡片：半透明白 + 顶部高光描边 + 柔和投影。
 * 圆角尽量大，保持轻盈。
 */
fun Modifier.glass(
    corner: Dp = 26.dp,
    fillAlpha: Float = 0.62f,
    borderAlpha: Float = 0.9f
): Modifier = this
    .shadow(
        elevation = 14.dp,
        shape = RoundedCornerShape(corner),
        ambientColor = Color(0x1F4A5AA8),
        spotColor = Color(0x143C4A8C)
    )
    .clip(RoundedCornerShape(corner))
    .background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (fillAlpha + 0.16f).coerceAtMost(1f)),
                Color.White.copy(alpha = fillAlpha)
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = borderAlpha), Color.White.copy(alpha = borderAlpha * 0.4f))
        ),
        shape = RoundedCornerShape(corner)
    )

/** 背景：极浅的三色渐变加两团柔光，让玻璃卡片有东西可以「透」出来 */
@Composable
fun AuroraBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    Brush.verticalGradient(
                        0f to Color(0xFFE4ECFF),
                        0.42f to Color(0xFFF0E9FF),
                        1f to Color(0xFFE4F8F0)
                    )
                )

                val blueRadius = size.width * 0.95f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66738FFF), Color(0x00738FFF)),
                        center = Offset(size.width * 1.05f, size.height * 0.02f),
                        radius = blueRadius
                    ),
                    radius = blueRadius,
                    center = Offset(size.width * 1.05f, size.height * 0.02f)
                )

                val violetRadius = size.width * 1.0f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x5CBB9BFF), Color(0x00BB9BFF)),
                        center = Offset(size.width * 0.02f, size.height * 0.48f),
                        radius = violetRadius
                    ),
                    radius = violetRadius,
                    center = Offset(size.width * 0.02f, size.height * 0.48f)
                )

                val greenRadius = size.width * 0.85f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x4D6FE0BE), Color(0x006FE0BE)),
                        center = Offset(size.width * 0.92f, size.height * 1.06f),
                        radius = greenRadius
                    ),
                    radius = greenRadius,
                    center = Offset(size.width * 0.92f, size.height * 1.06f)
                )
            }
    )
}

/** 圆形玻璃按钮，用于月份切换 */
@Composable
fun CircleGlassButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.62f))
            .border(1.dp, Color.White.copy(alpha = 0.92f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(20.dp),
            tint = Ink
        )
    }
}

/** 玻璃胶囊按钮，用于文字型操作 */
@Composable
fun GlassPillButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = InkSoft,
            fontWeight = FontWeight.Medium
        )
    }
}
