package com.dinorush.ar

import com.google.android.filament.Engine
import com.google.ar.core.Anchor
import com.google.ar.core.TrackingState
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Height presets. The model itself is 0.836 m tall at scale 1. */
enum class DinoSize(val label: String, val info: String, val heightM: Float, val speed: Float) {
    REAL("Real", "XL · 5 m tall", 5.0f, 3.2f),
    INDOOR("Indoor", "1.6 m tall", 1.6f, 1.3f),
    TOY("Toy", "30 cm tall", 0.3f, 0.35f);

    fun next(): DinoSize = entries[(ordinal + 1) % entries.size]
}

/**
 * Drives the dinosaur procedurally: the GLB has no skeleton or animation clips,
 * so the reveal, idle breathing, hop-run gait and roar are all transform animation.
 *
 * Node layout:  rig (world position + heading + tilt)  →  model (scale)
 * The model faces -Z in its own space and its feet sit at y = 0.
 */
class DinoController(engine: Engine, instance: ModelInstance, private val fx: Feedback) {

    enum class State { HIDDEN, PREVIEW, REVEAL, LIVE }

    val rig = Node(engine)
    private val model = ModelNode(modelInstance = instance, autoAnimate = false)

    var state = State.HIDDEN
        private set
    var size = DinoSize.REAL
    var onRevealDone: (() -> Unit)? = null

    private var anchor: Anchor? = null
    private var bx = 0f; private var by = 0f; private var bz = 0f   // anchor (world)
    private var ox = 0f; private var oz = 0f                         // offset from anchor
    private var heading = 0f
    private var scaleNow = size.heightM / MODEL_HEIGHT
    private var revealT = 0f
    private var roarT = 0f
    private var gait = 0f
    private var moveAmt = 0f
    private var clock = 0f
    private val path = ArrayDeque<Pair<Float, Float>>()

    val queuedPoints: Int get() = path.size

    init {
        rig.addChildNode(model)
        setVisible(false)
        // Real-time shadows: let every renderable in the glTF cast and receive them.
        val rm = engine.renderableManager
        instance.entities.forEach { e ->
            if (rm.hasComponent(e)) {
                val ri = rm.getInstance(e)
                rm.setCastShadows(ri, true)
                rm.setReceiveShadows(ri, true)
            }
        }
    }

    private fun setVisible(v: Boolean) {
        rig.isVisible = v
        model.isVisible = v
    }

    /** Placement preview that follows the screen-centre ground hit. */
    fun showPreview(x: Float, y: Float, z: Float, camX: Float, camZ: Float) {
        state = State.PREVIEW
        bx = x; by = y; bz = z; ox = 0f; oz = 0f
        heading = yawTowards(camX - x, camZ - z)
        setVisible(true)
    }

    fun hidePreview() {
        if (state == State.PREVIEW) { state = State.HIDDEN; setVisible(false) }
    }

    /** Lock the dino to a real-world anchor and start the burst-out reveal. */
    fun place(newAnchor: Anchor, camX: Float, camZ: Float) {
        anchor?.detach()
        anchor = newAnchor
        val p = newAnchor.pose
        bx = p.tx(); by = p.ty(); bz = p.tz(); ox = 0f; oz = 0f
        heading = yawTowards(camX - bx, camZ - bz)
        path.clear()
        revealT = 0f
        state = State.REVEAL
        setVisible(true)
        fx.rumble()
    }

    fun skipReveal() { if (state == State.REVEAL) revealT = REVEAL_TIME }

    fun roar(distance: Float = 2f) {
        if (state != State.LIVE) return
        roarT = ROAR_TIME
        fx.roar(volumeFor(distance))
    }

    /** Adds a ground point (world coordinates) to run to. */
    fun addWaypoint(worldX: Float, worldZ: Float) {
        if (state == State.LIVE) path.addLast((worldX - bx) to (worldZ - bz))
    }

    fun clearPath() = path.clear()

    /** Runs a lap around a circle in front of the dinosaur. */
    fun runLoop() {
        if (state != State.LIVE) return
        path.clear()
        val r = max(1.0f, size.heightM * 1.3f)
        val h = Math.toRadians(heading.toDouble()).toFloat()
        val cx = ox - sin(h) * r
        val cz = oz - cos(h) * r
        val a0 = atan2(ox - cx, oz - cz)
        for (i in 1..12) {
            val a = a0 + i * (2f * PI.toFloat() / 12f)
            path.addLast((cx + r * sin(a)) to (cz + r * cos(a)))
        }
    }

    /** Call once per AR frame. Returns the camera→dino distance in metres. */
    fun update(dt: Float, camX: Float, camZ: Float): Float {
        if (state == State.HIDDEN) return 0f
        clock += dt

        anchor?.let { if (it.trackingState == TrackingState.TRACKING) { val p = it.pose; bx = p.tx(); by = p.ty(); bz = p.tz() } }

        val targetScale = size.heightM / MODEL_HEIGHT
        scaleNow += (targetScale - scaleNow) * min(1f, dt * 5f)
        val h = size.heightM

        var s = scaleNow
        var pitch = 0f
        var roll = 0f
        var hop = 0f

        val px = bx + ox
        val pz = bz + oz
        val dist = hypot(camX - px, camZ - pz)

        when (state) {
            State.REVEAL -> {
                revealT += dt
                // Underground for a moment (rumble), then bursts up with overshoot + shake.
                val u = ((revealT - 0.45f) / 1.3f).coerceIn(0f, 1f)
                s = scaleNow * max(0.001f, easeOutBack(u))
                roll = sin(revealT * 55f) * 6f * (1f - u)
                pitch = sin(revealT * 41f) * 3f * (1f - u)
                if (revealT >= REVEAL_TIME) {
                    state = State.LIVE
                    roarT = ROAR_TIME
                    fx.roar(volumeFor(dist))
                    onRevealDone?.invoke()
                }
            }
            State.LIVE -> {
                val target = path.firstOrNull()
                var moving = false
                if (target != null) {
                    val dx = target.first - ox
                    val dz = target.second - oz
                    val d = hypot(dx, dz)
                    if (d < 0.06f * h + 0.03f) {
                        path.removeFirst()
                    } else {
                        moving = true
                        val step = min(d, size.speed * dt)
                        ox += dx / d * step
                        oz += dz / d * step
                        heading = lerpAngle(heading, yawTowards(dx, dz), min(1f, dt * 7f))
                        val before = sin(gait)
                        gait += dt * size.speed / (0.45f * h) * PI.toFloat()
                        val after = sin(gait)
                        if (before * after <= 0f) {
                            // A foot lands: thump + haptic, heavier for big sizes.
                            fx.step(volumeFor(dist), pitch = 1.25f - h * 0.1f)
                        }
                    }
                }
                moveAmt += ((if (moving) 1f else 0f) - moveAmt) * min(1f, dt * 6f)
                hop = abs(sin(gait)) * 0.07f * h * moveAmt
                roll += sin(gait) * 7f * moveAmt
                pitch -= 7f * moveAmt                       // lean into the run
            }
            else -> Unit
        }

        if (roarT > 0f) {
            roarT = max(0f, roarT - dt)
            val k = sin(PI.toFloat() * (1f - roarT / ROAR_TIME))
            pitch += 16f * k                                // head up
            s *= 1f + 0.05f * k
        }

        val breathe = 1f + 0.014f * sin(clock * 2.3f)
        rig.position = Position(px, by + hop, pz)
        rig.rotation = Rotation(pitch, heading, roll)
        model.scale = Scale(s, s * breathe, s)
        return dist
    }

    fun destroy() {
        anchor?.detach()
        anchor = null
    }

    private fun volumeFor(dist: Float) = (1.6f * size.heightM / max(dist, 0.3f)).coerceIn(0.12f, 1f)

    companion object {
        const val MODEL_HEIGHT = 0.836f
        const val REVEAL_TIME = 2.2f
        const val ROAR_TIME = 1.3f

        /** Yaw (degrees) that turns the model's -Z front toward direction (dx, dz). */
        fun yawTowards(dx: Float, dz: Float): Float =
            Math.toDegrees(atan2(-dx, -dz).toDouble()).toFloat()

        fun lerpAngle(a: Float, b: Float, t: Float): Float {
            var d = (b - a) % 360f
            if (d > 180f) d -= 360f
            if (d < -180f) d += 360f
            return a + d * t
        }

        fun easeOutBack(u: Float): Float {
            val c1 = 1.70158f
            val c3 = c1 + 1f
            val x = u - 1f
            return 1f + c3 * x * x * x + c1 * x * x
        }
    }
}
