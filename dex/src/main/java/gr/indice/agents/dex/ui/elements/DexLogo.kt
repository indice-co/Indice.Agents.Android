package gr.indice.agents.dex.ui.elements

import androidx.compose.animation.core.AnimationVector3D
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.KeyframesSpec
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** What Dex is doing, shown through its eyes. */
enum class DexLogoState {
    /** Not animated. */
    Still,

    /** Blinks irregularly, and now and then looks around or squints. */
    Idle,

    /** Looks from side to side, as when reading, and keeps blinking. */
    Thinking,
}

@Immutable
data class DexLogoColors(val badge: Color, val eyes: Color) {
    companion object {
        private val Black = Color(0xFF17171C)

        val Lime = DexLogoColors(badge = Color(0xFFC8F031), eyes = Black)
        val Sun = DexLogoColors(badge = Color(0xFFFFD23F), eyes = Black)
        val Coral = DexLogoColors(badge = Color(0xFFFF6B4A), eyes = Black)
        val Mint = DexLogoColors(badge = Color(0xFF2DD4A7), eyes = Black)
        val Iris = DexLogoColors(badge = Color(0xFF6D4AFF), eyes = Color.White)
        val Ink = DexLogoColors(badge = Black, eyes = Color.White)
        val Chalk = DexLogoColors(badge = Color.White, eyes = Black)
    }
}

/**
 * The Dex logo, 48.dp unless [modifier] sets a size.
 *
 * It stays still while the user has system animations turned off.
 *
 * @param contentDescription read by screen readers; pass null where the logo is decorative.
 */
@Composable
fun DexLogo(
    modifier: Modifier = Modifier,
    state: DexLogoState = DexLogoState.Still,
    colors: DexLogoColors = DexLogoColors.Lime,
    contentDescription: String? = "Dex",
) {
    val pose = when (if (areAnimationsEnabled()) state else DexLogoState.Still) {
        DexLogoState.Still -> StillPose
        DexLogoState.Idle -> rememberIdlePose()
        DexLogoState.Thinking -> rememberThinkingPose()
    }
    val semantics = if (contentDescription == null) {
        Modifier
    } else {
        Modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    }
    Spacer(modifier.then(semantics).size(48.dp).dexMark(colors, pose))
}

// region Drawing

/** Draws the mark centred in the available space. [pose] is only read while drawing, so animating never recomposes. */
private fun Modifier.dexMark(colors: DexLogoColors, pose: () -> EyePose): Modifier = drawWithCache {
    val eyes = Path().apply {
        addSlash(left = 125.3f)
        addSlash(left = 250.1f)
    }
    val unit = size.minDimension / ViewportSize

    onDrawBehind {
        drawCircle(colors.badge)

        val (gaze, openness) = pose()
        withTransform({
            translate(center.x + gaze.x * unit, center.y + gaze.y * unit)
            scale(unit * gaze.width, unit * openness, pivot = Offset.Zero)
            translate(-ViewportSize / 2, -ViewportSize / 2)
        }) {
            drawPath(eyes, colors.eyes)
        }
    }
}

/** One slash of the INDICE favicon, with its top left corner at [left]. */
private fun Path.addSlash(left: Float) {
    moveTo(left, 149.2f)
    relativeLineTo(61.4f, 201.7f)
    relativeLineTo(63.2f, 0f)
    relativeLineTo(-61.7f, -201.7f)
    close()
}

/** Width and height of the original SVG. Shapes and gaze offsets are in its units. */
private const val ViewportSize = 500f

// endregion

// region Animation

/** @property openness height of the eyes, from 0 (closed) to 1 (open). */
private data class EyePose(val gaze: Gaze = Gaze.Ahead, val openness: Float = 1f)

/** How far the eyes are moved from the centre, and how much the pair narrows, as if on a ball. */
private data class Gaze(val x: Float, val y: Float = 0f, val width: Float = 1f) {
    companion object {
        val Ahead = Gaze(x = 0f)

        val VectorConverter = TwoWayConverter<Gaze, AnimationVector3D>(
            convertToVector = { AnimationVector3D(it.x, it.y, it.width) },
            convertFromVector = { Gaze(it.v1, it.v2, it.v3) },
        )
    }
}

private val StillPose: () -> EyePose = { EyePose() }

@Composable
private fun rememberIdlePose(): () -> EyePose {
    val transition = rememberInfiniteTransition(label = "DexIdle")
    val blink by transition.animateFloat(1f, 1f, BlinkSpec, label = "blink")
    val squint by transition.animateFloat(1f, 1f, SquintSpec, label = "squint")
    val gaze by transition.animateValue(Gaze.Ahead, Gaze.Ahead, Gaze.VectorConverter, GlanceSpec, label = "glance")
    return { EyePose(gaze, openness = blink * squint) }
}

@Composable
private fun rememberThinkingPose(): () -> EyePose {
    val transition = rememberInfiniteTransition(label = "DexThinking")
    val blink by transition.animateFloat(1f, 1f, BlinkSpec, label = "blink")
    val scan by transition.animateFloat(-43f, -43f, ScanSpec, label = "scan")
    return { EyePose(Gaze(scan), openness = blink) }
}

/** Follows the system animator duration scale, including changes made while the logo is on screen. */
@Composable
private fun areAnimationsEnabled(): Boolean {
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]
    return motionScale?.scaleFactor != 0f
}

// The idle loops have different lengths, so together they do not visibly repeat.
// Times are percentages of the loop, as in the CSS keyframes of the original SVG.

/** About 19 blinks a minute, one of them double. */
private val BlinkSpec = loop<Float>(durationMillis = 19_000) {
    blink(13.7f, 14.2f, 15.3f)
    blink(32.1f, 32.6f, 33.7f)
    blink(34.2f, 34.7f, 35.8f)
    blink(59.5f, 60f, 61f)
    blink(74.7f, 75.3f, 76.3f)
    blink(94.2f, 94.7f, 95.8f)
}

private val SquintSpec = loop<Float>(durationMillis = 31_000) {
    hold(1f, 0f, 25.8f)
    hold(0.5f, 26.8f, 31.3f)
    hold(1f, 32.4f, 71f)
    hold(0.6f, 71.8f, 74.2f)
    hold(1f, 75.2f, 100f)
}

private val GlanceSpec = loop<Gaze>(durationMillis = 23_000) {
    hold(Gaze.Ahead, 0f, 13f)
    hold(Gaze(x = -20.4f, width = 0.95f), 14.3f, 18.3f)
    hold(Gaze(x = 20.4f, width = 0.95f), 20f, 23.9f)
    hold(Gaze.Ahead, 25.4f, 47.8f)
    hold(Gaze(x = 0f, y = -17f), 49.1f, 52.2f)
    hold(Gaze(x = 34f, width = 0.92f), 53.7f, 57.8f)
    hold(Gaze(x = 27.2f, y = -15.3f, width = 0.94f), 59.1f, 62.2f)
    hold(Gaze.Ahead, 63.9f, 82.6f)
    hold(Gaze(x = -27.2f, y = -15.3f, width = 0.94f), 83.9f, 86.5f)
    hold(Gaze(x = 0f, y = 13.6f), 88f, 90.4f)
    hold(Gaze(x = 27.2f, y = -15.3f, width = 0.94f), 92f, 94.4f)
    hold(Gaze.Ahead, 95.9f, 100f)
}

private val ScanSpec = loop<Float>(durationMillis = 2_800) {
    hold(-43f, 0f, 40f)
    hold(43f, 50f, 90f)
}

private fun <T> loop(
    durationMillis: Int,
    frames: KeyframesSpec.KeyframesSpecConfig<T>.() -> Unit,
): InfiniteRepeatableSpec<T> = infiniteRepeatable(
    keyframes {
        this.durationMillis = durationMillis
        frames()
    },
)

/** Stays at [value] between two percentages, and eases to the next value after that. */
private fun <T> KeyframesSpec.KeyframesSpecConfig<T>.hold(value: T, from: Float, to: Float) {
    value atFraction from / 100 using EaseInOut
    value atFraction to / 100 using EaseInOut
}

private fun KeyframesSpec.KeyframesSpecConfig<Float>.blink(start: Float, closed: Float, end: Float) {
    1f atFraction start / 100 using EaseInOut
    0.08f atFraction closed / 100 using EaseInOut
    1f atFraction end / 100 using EaseInOut
}

// endregion

@Preview(showBackground = true)
@Composable
private fun DexLogoPreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DexLogo(Modifier.size(64.dp))
        DexLogo(Modifier.size(64.dp), DexLogoState.Idle, DexLogoColors.Iris)
        DexLogo(Modifier.size(64.dp), DexLogoState.Thinking, DexLogoColors.Coral)
    }
}