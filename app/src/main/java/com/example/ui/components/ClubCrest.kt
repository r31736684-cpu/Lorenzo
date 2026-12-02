package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CrestIcon
import com.example.data.model.CrestShape
import com.example.data.model.PlayerPosition

@Composable
fun ClubCrest(
    primaryHex: Long,
    secondaryHex: Long,
    shape: CrestShape,
    icon: CrestIcon,
    shortName: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val primary = Color(primaryHex)
    val secondary = Color(secondaryHex)
    val emblemTint = if (primary.luminance() > 0.65f) Color(0xFF0F172A) else Color.White

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val pad = w * 0.06f

            when (shape) {
                CrestShape.SHIELD -> {
                    val path = Path().apply {
                        moveTo(pad, h * 0.14f)
                        lineTo(w * 0.5f, pad)
                        lineTo(w - pad, h * 0.14f)
                        lineTo(w - pad, h * 0.54f)
                        quadraticTo(w - pad, h * 0.84f, w * 0.5f, h - pad)
                        quadraticTo(pad, h * 0.84f, pad, h * 0.54f)
                        close()
                    }
                    drawPath(path, primary)
                    drawPath(
                        path,
                        secondary,
                        style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                CrestShape.CIRCLE -> {
                    val r = (minOf(w, h) / 2f) - pad
                    drawCircle(primary, radius = r)
                    drawCircle(secondary, radius = r, style = Stroke(width = w * 0.075f))
                }
                CrestShape.DIAMOND -> {
                    val path = Path().apply {
                        moveTo(w * 0.5f, pad)
                        lineTo(w - pad, h * 0.5f)
                        lineTo(w * 0.5f, h - pad)
                        lineTo(pad, h * 0.5f)
                        close()
                    }
                    drawPath(path, primary)
                    drawPath(
                        path,
                        secondary,
                        style = Stroke(width = w * 0.07f, join = StrokeJoin.Round)
                    )
                }
                CrestShape.CROWN -> {
                    val path = Path().apply {
                        moveTo(pad, h * 0.25f)
                        lineTo(w * 0.28f, h * 0.42f)
                        lineTo(w * 0.5f, pad)
                        lineTo(w * 0.72f, h * 0.42f)
                        lineTo(w - pad, h * 0.25f)
                        lineTo(w * 0.88f, h * 0.85f)
                        lineTo(w * 0.12f, h * 0.85f)
                        close()
                    }
                    drawPath(path, primary)
                    drawPath(
                        path,
                        secondary,
                        style = Stroke(width = w * 0.07f, join = StrokeJoin.Round)
                    )
                }
            }

            // Diagonal subtle accent stripe
            drawLine(
                color = secondary.copy(alpha = 0.22f),
                start = Offset(w * 0.22f, h * 0.8f),
                end = Offset(w * 0.78f, h * 0.2f),
                strokeWidth = w * 0.12f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = crestIconVector(icon),
                contentDescription = null,
                tint = emblemTint,
                modifier = Modifier.size(size * 0.36f)
            )
            if (size >= 44.dp && shortName.isNotBlank()) {
                Text(
                    text = shortName.take(3),
                    style = MaterialTheme.typography.labelSmall,
                    color = emblemTint,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

private fun crestIconVector(icon: CrestIcon): ImageVector = when (icon) {
    CrestIcon.STAR -> Icons.Default.Star
    CrestIcon.LION -> Icons.Default.Pets
    CrestIcon.EAGLE -> Icons.Default.WorkspacePremium
    CrestIcon.BOLT -> Icons.Default.Bolt
    CrestIcon.BALL -> Icons.Default.SportsSoccer
    CrestIcon.TOWER -> Icons.Default.Castle
}

@Composable
fun PositionBadge(position: PlayerPosition, modifier: Modifier = Modifier) {
    val bg = when (position) {
        PlayerPosition.GK -> Color(0xFFEAB308).copy(alpha = 0.20f)
        PlayerPosition.DEF -> Color(0xFF38BDF8).copy(alpha = 0.20f)
        PlayerPosition.MID -> Color(0xFF10E878).copy(alpha = 0.20f)
        PlayerPosition.FWD -> Color(0xFFFF3B5C).copy(alpha = 0.20f)
    }
    val fg = when (position) {
        PlayerPosition.GK -> Color(0xFFFACC15)
        PlayerPosition.DEF -> Color(0xFF38BDF8)
        PlayerPosition.MID -> Color(0xFF10E878)
        PlayerPosition.FWD -> Color(0xFFFF5C77)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = position.code,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MetricBarRow(
    label: String,
    value: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$value%",
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = accentColor.copy(alpha = 0.16f)
        )
    }
}

@Composable
fun RivalMiniBadge(
    primaryHex: Long,
    secondaryHex: Long,
    shortName: String,
    size: Dp = 28.dp
) {
    val bg = Color(primaryHex)
    val border = Color(secondaryHex)
    val textColor = if (bg.luminance() > 0.65f) Color(0xFF0F172A) else Color.White
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, border),
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = shortName.take(3),
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                maxLines = 1
            )
        }
    }
}
