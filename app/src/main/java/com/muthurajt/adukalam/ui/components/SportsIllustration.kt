package com.muthurajt.adukalam.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SportsIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    badgeColor: Color = Color(0xFF15803D)
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        badgeColor.copy(alpha = 0.85f),
                        badgeColor
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(size * 0.65f)
                .padding(4.dp)
        ) {
            val width = this.size.width
            val height = this.size.height

            val centerX = width * 0.5f

            // Trophy Cup Body
            val cupTopY = height * 0.2f
            val cupBottomY = height * 0.55f
            val cupTopWidth = width * 0.55f
            val cupBottomWidth = width * 0.28f

            val cupPath = Path().apply {
                moveTo(centerX - cupTopWidth / 2, cupTopY)
                lineTo(centerX + cupTopWidth / 2, cupTopY)
                lineTo(centerX + cupBottomWidth / 2, cupBottomY)
                arcTo(
                    rect = Rect(
                        left = centerX - cupBottomWidth / 2,
                        top = cupBottomY - cupBottomWidth / 4,
                        right = centerX + cupBottomWidth / 2,
                        bottom = cupBottomY + cupBottomWidth / 4
                    ),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                lineTo(centerX - cupTopWidth / 2, cupTopY)
                close()
            }

            // Draw Handles
            val handlePath = Path().apply {
                // Left handle
                moveTo(centerX - cupTopWidth / 2, cupTopY + height * 0.05f)
                cubicTo(
                    centerX - cupTopWidth * 0.9f, cupTopY + height * 0.05f,
                    centerX - cupTopWidth * 0.9f, cupBottomY,
                    centerX - cupBottomWidth / 2, cupBottomY - height * 0.05f
                )
                // Right handle
                moveTo(centerX + cupTopWidth / 2, cupTopY + height * 0.05f)
                cubicTo(
                    centerX + cupTopWidth * 0.9f, cupTopY + height * 0.05f,
                    centerX + cupTopWidth * 0.9f, cupBottomY,
                    centerX + cupBottomWidth / 2, cupBottomY - height * 0.05f
                )
            }

            drawPath(
                path = handlePath,
                color = Color(0xFFFDE047),
                style = Stroke(width = 8f)
            )

            // Fill Cup with Gold Gradient Accent
            drawPath(
                path = cupPath,
                color = Color(0xFFFACC15)
            )

            // Cup Stem
            val stemTopY = cupBottomY + height * 0.08f
            val stemBottomY = height * 0.72f
            val stemWidth = width * 0.12f

            drawRect(
                color = Color(0xFFEAB308),
                topLeft = Offset(centerX - stemWidth / 2, stemTopY),
                size = Size(stemWidth, stemBottomY - stemTopY)
            )

            // Trophy Base pedestal
            val baseTopY = stemBottomY
            val baseWidth = width * 0.65f
            val baseHeight = height * 0.16f

            drawRoundRect(
                color = Color(0xFFFEF08A),
                topLeft = Offset(centerX - baseWidth / 2, baseTopY),
                size = Size(baseWidth, baseHeight),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // Base Shadow Line
            drawRoundRect(
                color = Color(0xFFCA8A04),
                topLeft = Offset(centerX - baseWidth / 2, baseTopY + baseHeight * 0.6f),
                size = Size(baseWidth, baseHeight * 0.4f),
                cornerRadius = CornerRadius(12f, 12f)
            )

            // Star icon inside trophy cup
            val starY = cupTopY + (cupBottomY - cupTopY) * 0.45f
            val starSize = width * 0.12f
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = starSize,
                center = Offset(centerX, starY)
            )
        }
    }
}

@Preview
@Composable
fun SportsIllustrationPreview() {
    SportsIllustration()
}
