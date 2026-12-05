package com.dinorush.ar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Design tokens taken from the mockups. */
object Dino {
    val Ink = Color(0xFF0E1210)
    val Panel = Color(0xFF18201A)
    val PanelHi = Color(0xFF1C231D)
    val Border = Color(0xFF2A3428)
    val Lime = Color(0xFFC6F24E)
    val Coral = Color(0xFFFF5A3C)
    val Text = Color(0xFFF2F4EE)
    val Muted = Color(0xFFA9B2A4)
    val WarnBg = Color(0xFF3A2A12)
    val WarnText = Color(0xFFFFD59A)
    val Glass = Color(0x99_0E1210)
    val GlassStrong = Color(0xD6_0E1210)
    val Sheet = RoundedCornerShape(28.dp)
}

/** Stroke icons built from the same 24×24 SVG paths used in the mockups. */
object DinoIcons {
    private fun stroke(name: String, vararg paths: String): ImageVector {
        val b = ImageVector.Builder(
            name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        )
        paths.forEach { d ->
            b.addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        return b.build()
    }

    val Close = stroke("close", "M6 6l12 12M18 6L6 18")
    val Back = stroke("back", "M15 6l-6 6 6 6")
    val Check = stroke("check", "M5 12l5 5 9-10")
    val Warn = stroke("warn", "M12 3l10 18H2L12 3z", "M12 10v5M12 18v.5")
    val Scan = stroke("scan", "M4 8V5a1 1 0 0 1 1-1h3M16 4h3a1 1 0 0 1 1 1v3M20 16v3a1 1 0 0 1-1 1h-3M8 20H5a1 1 0 0 1-1-1v-3", "M8 8h8v8H8z")
    val Floor = stroke("floor", "M3 16a9 4 0 1 0 18 0a9 4 0 1 0 -18 0", "M12 3v9M9 9l3 3 3-3")
    val Roar = stroke("roar", "M3 10v4h4l5 4V6L7 10H3z", "M16 9a4 4 0 0 1 0 6M19 6a8 8 0 0 1 0 12")
    val Path = stroke("path", "M4 19c4-1 3-7 8-8s4-6 8-7")
    val Size = stroke("size", "M15 3h6v6M9 21H3v-6M21 3l-7 7M3 21l7-7")
    val Run = stroke("run", "M4 12a8 8 0 1 0 2.3-5.7", "M4 4v4h4")
    val Haptic = stroke("haptic", "M8 3h8v18H8z", "M4 8v8M20 8v8")
    val Save = stroke("save", "M12 15V3M7 10l5 5 5-5M5 21h14")
    val Share = stroke("share", "M12 3v12M7 8l5-5 5 5M5 14v6h14v-6")
}

@Composable
fun GlassIcon(icon: ImageVector, desc: String?, size: Dp = 44.dp, bg: Color = Dino.Glass, tint: Color = Dino.Text) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(20.dp))
    }
}
