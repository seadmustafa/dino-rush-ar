package com.dinorush.ar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.BitmapFactory

@Composable
fun WelcomeScreen(onStart: (StartMode) -> Unit) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(StartMode.POSTER) }
    val poster = remember {
        context.assets.open("dino_hero.png").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Dino.Ink)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("DINO RUSH", color = Dino.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 1.5.sp)
            Text(
                "AR", color = Dino.Lime, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color1C2618).padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Box(Modifier.fillMaxWidth().height(240.dp), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.size(228.dp).offset(y = (-6).dp).clip(CircleShape).background(Color1C2618))
            Box(Modifier.size(width = 170.dp, height = 20.dp).clip(CircleShape).background(Dino.Ink.copy(alpha = 0.9f)))
            Image(
                bitmap = poster,
                contentDescription = "Cartoon T-Rex in boxing gloves",
                modifier = Modifier.height(228.dp).padding(bottom = 6.dp)
            )
        }

        Text("Bring a T‑Rex into your world.", color = Dino.Text, fontSize = 32.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
        Text(
            "Scan, watch it burst out, then snap it running around you.",
            color = Dino.Muted, fontSize = 15.sp, lineHeight = 21.sp
        )

        Text("HOW DO YOU WANT TO START?", color = Dino.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModeCard(
                Modifier.weight(1f), DinoIcons.Scan, "Scan a poster", "Dino bursts out of the print",
                selected = mode == StartMode.POSTER
            ) { mode = StartMode.POSTER }
            ModeCard(
                Modifier.weight(1f), DinoIcons.Floor, "Place on floor", "No poster needed",
                selected = mode == StartMode.FLOOR
            ) { mode = StartMode.FLOOR }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onStart(mode) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Dino.Lime, contentColor = Dino.Ink)
        ) { Text("Start AR", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        Text(
            "Needs camera access · Best outdoors or in a big room",
            color = Dino.Muted, fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

private val Color1C2618 = androidx.compose.ui.graphics.Color(0xFF1C2618)

@Composable
private fun ModeCard(
    modifier: Modifier, icon: ImageVector, title: String, sub: String,
    selected: Boolean, onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Dino.Panel)
            .border(BorderStroke(2.dp, if (selected) Dino.Lime else Dino.Border), RoundedCornerShape(18.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Dino.Lime else Dino.Text, modifier = Modifier.size(26.dp))
        Text(title, color = Dino.Text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Text(sub, color = Dino.Muted, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.width(140.dp))
    }
}
