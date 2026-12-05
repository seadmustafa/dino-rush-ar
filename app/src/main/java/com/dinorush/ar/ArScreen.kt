package com.dinorush.ar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.ar.core.Anchor
import com.google.ar.core.AugmentedImage
import com.google.ar.core.AugmentedImageDatabase
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.core.Pose
import com.google.ar.core.Session
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.rememberView
import kotlin.math.abs

enum class Phase { SCAN, PLACE, REVEAL, LIVE }

enum class Tool(val label: String, val icon: ImageVector) {
    ROAR("Roar", DinoIcons.Roar),
    PATH("Path", DinoIcons.Path),
    SIZE("Size", DinoIcons.Size),
    RUN("Run", DinoIcons.Run)
}

/** Mutable per-frame data that must not trigger recomposition. */
private class FrameState {
    var phase = Phase.SCAN
    var tool = Tool.PATH
    var sceneView: ARSceneView? = null
    var session: Session? = null
    var frame: Frame? = null
    var lastHit: HitResult? = null
    var lastTs = 0L
    var viewW = 0
    var viewH = 0
    var occlusionSet = false
}

@Composable
fun ArScreen(startMode: StartMode, onClose: () -> Unit, onPhoto: (Uri) -> Unit) {
    val context = LocalContext.current

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val cameraNode = rememberARCameraNode(engine)
    val childNodes = rememberNodes()
    val view = rememberView(engine)
    val collisionSystem = rememberCollisionSystem(view)

    val fx = remember { Feedback(context) }
    val dino = remember {
        DinoController(engine, modelLoader.createModelInstance(assetFileLocation = "models/dino.glb"), fx)
    }
    val fs = remember { FrameState() }
    val posterBitmap: Bitmap? = remember {
        if (startMode == StartMode.POSTER) context.assets.open("poster.jpg").use { BitmapFactory.decodeStream(it) } else null
    }

    var phase by remember { mutableStateOf(if (startMode == StartMode.POSTER) Phase.SCAN else Phase.PLACE) }
    var tool by remember { mutableStateOf(Tool.PATH) }
    var size by remember { mutableStateOf(if (startMode == StartMode.POSTER) DinoSize.INDOOR else DinoSize.REAL) }
    var groundFound by remember { mutableStateOf(false) }
    var trackingIssue by remember { mutableStateOf<String?>(null) }
    var distance by remember { mutableFloatStateOf(0f) }
    var queued by remember { mutableIntStateOf(0) }
    var haptics by remember { mutableStateOf(true) }
    var flash by remember { mutableStateOf(false) }

    SideEffect {
        fs.phase = phase
        fs.tool = tool
        dino.size = size
        fx.hapticsEnabled = haptics
    }
    LaunchedEffect(Unit) {
        childNodes += dino.rig
        dino.onRevealDone = { phase = Phase.LIVE }
    }
    LaunchedEffect(phase) {
        // Show ARCore's plane dots only while choosing a spot; shadows stay on.
        fs.sceneView?.planeRenderer?.isVisible = phase == Phase.PLACE
        if (phase != Phase.PLACE) groundFound = false
    }
    DisposableEffect(Unit) {
        onDispose {
            dino.destroy()
            fx.release()
        }
    }

    fun placeAtHit(hit: HitResult, f: Frame) {
        val cam = f.camera.pose
        dino.place(hit.createAnchor(), cam.tx(), cam.tz())
        phase = Phase.REVEAL
    }

    /** Poster found: spawn on the poster if it lies flat, otherwise on the floor in front of it. */
    fun spawnFromPoster(session: Session, img: AugmentedImage, f: Frame) {
        val pose = img.centerPose
        val up = pose.yAxis
        val cam = f.camera.pose
        val anchor: Anchor = if (up[1] > 0.7f) {
            img.createAnchor(pose)
        } else {
            val nLen = kotlin.math.hypot(up[0], up[2]).coerceAtLeast(0.001f)
            val nx = up[0] / nLen
            val nz = up[2] / nLen
            val floorY = session.getAllTrackables(Plane::class.java)
                .filter { it.trackingState == TrackingState.TRACKING && it.type == Plane.Type.HORIZONTAL_UPWARD_FACING && it.centerPose.ty() < pose.ty() }
                .minOfOrNull { it.centerPose.ty() } ?: (pose.ty() - 1.0f)
            val ahead = maxOf(0.8f, size.heightM * 0.5f)
            session.createAnchor(Pose.makeTranslation(pose.tx() + nx * ahead, floorY, pose.tz() + nz * ahead))
        }
        dino.place(anchor, cam.tx(), cam.tz())
        phase = Phase.REVEAL
    }

    fun groundHit(f: Frame, x: Float, y: Float): HitResult? =
        f.hitTest(x, y).firstOrNull { hit ->
            val plane = hit.trackable as? Plane
            plane != null && plane.type == Plane.Type.HORIZONTAL_UPWARD_FACING && plane.isPoseInPolygon(hit.hitPose)
        }

    fun takePhoto() {
        flash = true
        PhotoCapture.capture(fs.sceneView, context) { uri ->
            flash = false
            if (uri != null) onPhoto(uri)
            else Toast.makeText(context, "Couldn't save the photo", Toast.LENGTH_SHORT).show()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        ARScene(
            modifier = Modifier.fillMaxSize().onSizeChanged { fs.viewW = it.width; fs.viewH = it.height },
            engine = engine,
            modelLoader = modelLoader,
            view = view,
            cameraNode = cameraNode,
            childNodes = childNodes,
            collisionSystem = collisionSystem,
            planeRenderer = true,
            sessionConfiguration = { session, config ->
                config.depthMode =
                    if (session.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) Config.DepthMode.AUTOMATIC
                    else Config.DepthMode.DISABLED
                config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
                config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL
                config.focusMode = Config.FocusMode.AUTO
                config.updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
                posterBitmap?.let { bmp ->
                    config.augmentedImageDatabase = AugmentedImageDatabase(session).apply {
                        addImage("dino_poster", bmp, 0.21f) // printed on A4: 21 cm wide
                    }
                }
            },
            onViewCreated = {
                fs.sceneView = this
                planeRenderer.isVisible = fs.phase == Phase.PLACE
            },
            onTrackingFailureChanged = { reason -> trackingIssue = reason?.let(::describe) },
            onSessionUpdated = { session, f ->
                fs.session = session
                fs.frame = f
                val dt = if (fs.lastTs == 0L) 0f else ((f.timestamp - fs.lastTs) / 1e9f).coerceIn(0f, 0.1f)
                fs.lastTs = f.timestamp

                if (!fs.occlusionSet && session.config.depthMode != Config.DepthMode.DISABLED) {
                    // Real-world objects (and people) hide the dino when they are in front of it.
                    fs.sceneView?.cameraStream?.isDepthOcclusionEnabled = true
                    fs.occlusionSet = true
                }

                val tracking = f.camera.trackingState == TrackingState.TRACKING
                val cam = f.camera.pose
                when (fs.phase) {
                    Phase.SCAN -> if (tracking) {
                        f.getUpdatedTrackables(AugmentedImage::class.java).firstOrNull {
                            it.trackingState == TrackingState.TRACKING &&
                                it.trackingMethod == AugmentedImage.TrackingMethod.FULL_TRACKING
                        }?.let { spawnFromPoster(session, it, f) }
                    }
                    Phase.PLACE -> {
                        val hit = if (tracking && fs.viewW > 0) groundHit(f, fs.viewW / 2f, fs.viewH / 2f) else null
                        fs.lastHit = hit
                        if (hit != null) {
                            val p = hit.hitPose
                            dino.showPreview(p.tx(), p.ty(), p.tz(), cam.tx(), cam.tz())
                        } else dino.hidePreview()
                        if (groundFound != (hit != null)) groundFound = hit != null
                    }
                    else -> Unit
                }

                val d = dino.update(dt, cam.tx(), cam.tz())
                if (abs(d - distance) > 0.1f) distance = d
                if (queued != dino.queuedPoints) queued = dino.queuedPoints
            },
            onGestureListener = rememberOnGestureListener(
                onSingleTapConfirmed = { e, _ ->
                    val f = fs.frame
                    if (f != null) when (fs.phase) {
                        Phase.PLACE -> fs.lastHit?.let { placeAtHit(it, f) }
                        Phase.LIVE -> when (fs.tool) {
                            Tool.ROAR -> dino.roar(distance)
                            else -> groundHit(f, e.x, e.y)?.let { dino.addWaypoint(it.hitPose.tx(), it.hitPose.tz()) }
                        }
                        else -> Unit
                    }
                }
            )
        )

        // ---------- Overlay UI (matches the mockups) ----------
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            TopBar(
                phase = phase, groundFound = groundFound, distance = distance, size = size,
                trackingIssue = trackingIssue, onClose = onClose
            )
            Spacer(Modifier.weight(1f))
            when (phase) {
                Phase.SCAN -> ScanSheet(onFloor = { phase = Phase.PLACE })
                Phase.PLACE -> PlaceSheet(
                    size = size, onSize = { size = it }, enabled = groundFound,
                    onPlace = { val f = fs.frame; val h = fs.lastHit; if (f != null && h != null) placeAtHit(h, f) }
                )
                Phase.REVEAL -> RevealBanner(onSkip = { dino.skipReveal() })
                Phase.LIVE -> LiveControls(
                    tool = tool, size = size, queued = queued, haptics = haptics,
                    onTool = { t ->
                        when (t) {
                            Tool.ROAR -> { tool = t; dino.roar(distance) }
                            Tool.PATH -> tool = t
                            Tool.SIZE -> size = size.next()
                            Tool.RUN -> { tool = Tool.PATH; dino.runLoop() }
                        }
                    },
                    onClearPath = { dino.clearPath() },
                    onHaptics = { haptics = !haptics },
                    onShutter = ::takePhoto
                )
            }
        }

        if (phase == Phase.SCAN) ScanFrame(Modifier.align(Alignment.Center))
        if (phase == Phase.PLACE) Reticle(groundFound, Modifier.align(Alignment.Center))

        AnimatedVisibility(visible = flash, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.6f)))
        }
    }
}

private fun describe(r: TrackingFailureReason): String? = when (r) {
    TrackingFailureReason.NONE -> null
    TrackingFailureReason.INSUFFICIENT_LIGHT -> "Too dark — find more light"
    TrackingFailureReason.EXCESSIVE_MOTION -> "Move your phone more slowly"
    TrackingFailureReason.INSUFFICIENT_FEATURES -> "Point at a textured surface"
    TrackingFailureReason.CAMERA_UNAVAILABLE -> "Camera unavailable"
    else -> "Move your phone slowly"
}

// ---------------- Pieces ----------------

@Composable
private fun Pill(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, bg: Color = Dino.Glass, fg: Color = Dino.Text, iconTint: Color = Dino.Lime) {
    Row(
        modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (icon != null) Icon(icon, null, tint = iconTint, modifier = Modifier.size(16.dp))
        Text(text, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TopBar(phase: Phase, groundFound: Boolean, distance: Float, size: DinoSize, trackingIssue: String?, onClose: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onClose)) { GlassIcon(DinoIcons.Close, "Close AR") }
            Spacer(Modifier.weight(1f))
            when {
                trackingIssue != null -> Pill(trackingIssue, icon = DinoIcons.Warn, iconTint = Dino.WarnText)
                phase == Phase.SCAN -> Pill("Scan poster")
                phase == Phase.PLACE -> if (groundFound) Pill("Ground found", icon = DinoIcons.Check) else Pill("Move your phone slowly…")
                phase == Phase.REVEAL -> Pill("Something's coming…")
                else -> Pill("%.1f m away · %s".format(distance, size.label))
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(44.dp))
        }
        if (phase == Phase.LIVE) {
            Pill("Watch your surroundings", icon = DinoIcons.Warn, bg = Dino.WarnBg.copy(alpha = 0.9f), fg = Dino.WarnText, iconTint = Dino.WarnText)
        }
    }
}

@Composable
private fun Sheet(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(12.dp).clip(Dino.Sheet).background(Dino.GlassStrong).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) { content() }
}

@Composable
private fun ScanSheet(onFloor: () -> Unit) = Sheet {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(Dino.Lime))
        Text("Looking for the poster…", color = Dino.Lime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
    Text("Fit the Dino Rush poster inside the frame", color = Dino.Text, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
    Text("Hold steady about 1 m away. Good light helps.", color = Dino.Muted, fontSize = 14.sp)
    OutlinedButton(
        onClick = onFloor, modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp), border = BorderStroke(1.5.dp, Dino.Border),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Dino.Text)
    ) { Text("No poster? Place on the floor", fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun PlaceSheet(size: DinoSize, onSize: (DinoSize) -> Unit, enabled: Boolean, onPlace: () -> Unit) = Sheet {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Text("Choose a size", color = Dino.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text(size.info, color = Dino.Muted, fontSize = 13.sp)
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Dino.PanelHi).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DinoSize.entries.forEach { s ->
            val on = s == size
            Box(
                Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(10.dp))
                    .background(if (on) Dino.Lime else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSize(s) },
                contentAlignment = Alignment.Center
            ) { Text(s.label, color = if (on) Dino.Ink else Dino.Text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
        }
    }
    if (size == DinoSize.REAL) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Dino.WarnBg).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(DinoIcons.Warn, null, tint = Dino.WarnText, modifier = Modifier.size(18.dp))
            Text("XL needs open space — step back about 10 m to see all of it.", color = Dino.WarnText, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
    Button(
        onClick = onPlace, enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Dino.Lime, contentColor = Dino.Ink,
            disabledContainerColor = Dino.Border, disabledContentColor = Dino.Muted
        )
    ) { Text(if (enabled) "Place T‑Rex here" else "Find the ground first", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun RevealBanner(onSkip: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Pill("Feel the rumble…", icon = DinoIcons.Haptic)
        Text("Here it comes!", color = Dino.Text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text(
            "Skip", color = Dino.Muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable(role = Role.Button, onClick = onSkip).padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun LiveControls(
    tool: Tool, size: DinoSize, queued: Int, haptics: Boolean,
    onTool: (Tool) -> Unit, onClearPath: () -> Unit, onHaptics: () -> Unit, onShutter: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        // Right rail
        Column(
            Modifier.align(Alignment.End).padding(end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Tool.entries.forEach { t ->
                val on = t == tool && (t == Tool.ROAR || t == Tool.PATH)
                Column(
                    Modifier.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button) { onTool(t) }.padding(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GlassIcon(t.icon, null, size = 48.dp, bg = if (on) Dino.Lime else Dino.Glass, tint = if (on) Dino.Ink else Dino.Text)
                    Text(if (t == Tool.SIZE) size.label else t.label, color = Dino.Text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        val hint = when (tool) {
            Tool.ROAR -> "Tap anywhere to roar"
            else -> if (queued > 0) "Running to $queued spot${if (queued == 1) "" else "s"} · tap to add more" else "Tap the ground — it runs to each spot"
        }
        Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Pill(hint)
            if (queued > 0) {
                Text(
                    "Stop", color = Dino.Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Dino.Text).clickable(role = Role.Button, onClick = onClearPath)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        // Bottom bar
        Column(
            Modifier.fillMaxWidth().background(Dino.Ink.copy(alpha = 0.55f)).padding(top = 14.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("PHOTO", color = Dino.Lime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.size(48.dp))
                Box(
                    Modifier.size(80.dp).clip(CircleShape).border(4.dp, Dino.Text, CircleShape)
                        .clickable(role = Role.Button, onClickLabel = "Take photo", onClick = onShutter),
                    contentAlignment = Alignment.Center
                ) { Box(Modifier.size(62.dp).clip(CircleShape).background(Dino.Coral)) }
                Box(Modifier.clip(CircleShape).clickable(role = Role.Switch, onClick = onHaptics)) {
                    GlassIcon(
                        DinoIcons.Haptic, if (haptics) "Haptics on" else "Haptics off", size = 48.dp,
                        bg = if (haptics) Dino.Text.copy(alpha = 0.18f) else Color.Transparent,
                        tint = if (haptics) Dino.Text else Dino.Muted
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanFrame(modifier: Modifier) {
    Canvas(modifier.size(width = 230.dp, height = 300.dp)) {
        val c = Dino.Lime
        val len = 34.dp.toPx()
        val sw = 4.dp.toPx()
        val w = size.width
        val h = size.height
        // four corner brackets
        drawLine(c, Offset(0f, 0f), Offset(len, 0f), sw); drawLine(c, Offset(0f, 0f), Offset(0f, len), sw)
        drawLine(c, Offset(w, 0f), Offset(w - len, 0f), sw); drawLine(c, Offset(w, 0f), Offset(w, len), sw)
        drawLine(c, Offset(0f, h), Offset(len, h), sw); drawLine(c, Offset(0f, h), Offset(0f, h - len), sw)
        drawLine(c, Offset(w, h), Offset(w - len, h), sw); drawLine(c, Offset(w, h), Offset(w, h - len), sw)
        drawRoundRect(c, topLeft = Offset(12.dp.toPx(), h * 0.45f), size = Size(w - 24.dp.toPx(), 3.dp.toPx()), cornerRadius = CornerRadius(2f))
    }
}

@Composable
private fun Reticle(found: Boolean, modifier: Modifier) {
    Canvas(modifier.size(width = 200.dp, height = 70.dp)) {
        val c = if (found) Dino.Lime else Dino.Text.copy(alpha = 0.7f)
        drawOval(
            c, style = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))
        )
        if (found) drawOval(Dino.Lime.copy(alpha = 0.3f), topLeft = Offset(size.width * 0.25f, size.height * 0.3f), size = Size(size.width * 0.5f, size.height * 0.4f))
    }
}
