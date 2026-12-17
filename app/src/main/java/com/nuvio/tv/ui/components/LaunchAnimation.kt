package com.nuvio.tv.ui.components

import android.graphics.PixelFormat
import android.view.SurfaceView
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.LottieDrawable
import com.nuvio.tv.R
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.theme.accentBrush
import kotlin.math.roundToInt
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private val IconSize = 288.dp
private val OpeningSize = 220.dp
private val WordmarkSize = 352.dp
private val SpinnerOffset = 96.dp
private const val OPENING_HOLD_MS = 350L
private const val WORDMARK_REVEAL = 0.42f

internal class LaunchAnimationState(
    @param:RawRes val resource: Int,
    @param:DrawableRes val icon: Int,
    val smoothAnimation: Boolean = false
) {
    val windowEntered = CompletableDeferred<Unit>()
    var playing by mutableStateOf(true)
}

/**
 * The launch splash. Once its surface shows the first frame, [LaunchAnimationPlayer] draws everything,
 * including the loading spinner and the fade-out when [fadingOut] turns true. The Compose icon and
 * spinner below are only visible before that, or if the animation fails to load.
 */
@Composable
internal fun LaunchAnimation(state: LaunchAnimationState, modifier: Modifier = Modifier) {
    val resources = LocalContext.current.resources
    val result = rememberLottieComposition(cache = null) {
        val json = if (state.smoothAnimation) {
            withContext(Dispatchers.IO) {
                resources.openRawResource(state.resource).bufferedReader().use { it.readText() }
            }
        } else {
            resources.openRawResource(state.resource).bufferedReader().use { it.readText() }
        }
        LottieCompositionSpec.JsonString(json)
    }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(player, spinnerBrush) {
        player.setSpinnerBrush(spinnerBrush, with(density) { spinnerSize.toPx() })
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(state, lifecycle) {
        lifecycle.currentStateFlow.first { it == Lifecycle.State.RESUMED }
        val opening = launch {
            withFrameNanos { }
            delay(OPENING_HOLD_MS)
        }
        withTimeoutOrNull(500) { state.windowEntered.await() }
        snapshotFlow { result.isComplete }.first { it }
        if (state.smoothAnimation) {
            // Allow one composed frame with the pre-mounted Lottie painter so vector paths
            // and gradient shaders warm up during the opening hold before frame 1 ticks.
            withFrameNanos { }
        }
        opening.join()
        if (duration != null) {
            val finished = CompletableDeferred<Unit>()
            player.play(duration) { finished.complete(Unit) }
            finished.await()
        } else {
            surfaceFailed = true
        }
        state.playing = false
    }
    LaunchedEffect(fadingOut) {
        if (fadingOut) player.fadeOut()
    }

    val logoDescription = stringResource(R.string.cd_nuvio_logo)
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (composeSplash) Modifier.background(background) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (state.smoothAnimation) {
            if (result.value != null) {
                Image(
                    painter = painter,
                    contentDescription = if (started) logoDescription else null,
                    modifier = Modifier.size(WordmarkSize).graphicsLayer {
                        val p = progress.value
                        val reveal = (p / WORDMARK_REVEAL).coerceIn(0f, 1f)
                        val scale = lerp(OpeningSize / WordmarkSize, 1f, EaseInOut.transform(reveal))
                        scaleX = scale
                        scaleY = scale
                        alpha = if (p > 0f) 1f else 0.001f
                    }
                )
            }
            Image(
                painter = painterResource(state.icon),
                contentDescription = if (!started) logoDescription else null,
                modifier = Modifier.size(IconSize).graphicsLayer {
                    alpha = if (progress.value > 0f) 0f else 1f
                }
            )
        } else if (!started) {
            Image(
                painter = painterResource(state.icon),
                contentDescription = logoDescription,
                modifier = Modifier.size(IconSize)
            )
        } else {
            Image(
                painter = painter,
                contentDescription = logoDescription,
                modifier = Modifier.size(WordmarkSize).graphicsLayer {
                    val reveal = (progress.value / WORDMARK_REVEAL).coerceIn(0f, 1f)
                    val scale = lerp(OpeningSize / WordmarkSize, 1f, EaseInOut.transform(reveal))
                    scaleX = scale
                    scaleY = scale
                }
            )
        }
        AnimatedVisibility(
            visible = surfaceFailed && !state.playing,
            modifier = Modifier.offset(y = SpinnerOffset),
            enter = fadeIn(tween(delayMillis = 400))
        ) {
            LoadingIndicator(modifier = Modifier.size(spinnerSize))
        }
    }
}

@Composable
private fun WindowLaunchAnimation(state: LaunchAnimationState, modifier: Modifier) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val sizePx = with(density) { WordmarkSize.roundToPx() }
    val loaded = remember(state) { CompletableDeferred<LottieComposition?>() }
    var composition by remember(state) { mutableStateOf<LottieComposition?>(null) }
    LaunchedEffect(state) {
        val result = withContext(Dispatchers.IO) {
            runCatching { LottieCompositionFactory.fromRawResSync(context.applicationContext, state.resource, null).value }
                .getOrNull()
        }
        composition = result
        loaded.complete(result)
    }
    val drawable = remember(composition, sizePx) {
        composition?.let { loadedComposition ->
            LottieDrawable().apply {
                setComposition(loadedComposition)
                setBounds(0, 0, sizePx, sizePx)
            }
        }
    }
    val progress = remember(state) { Animatable(0f) }
    val started by remember(state) { derivedStateOf { progress.value > 0f } }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(state, lifecycle) {
        lifecycle.currentStateFlow.first { it == Lifecycle.State.RESUMED }
        val opening = launch {
            withFrameNanos { }
            delay(OPENING_HOLD_MS)
        }
        withTimeoutOrNull(500) { state.windowEntered.await() }
        val loadedComposition = loaded.await()
        opening.join()
        if (loadedComposition != null) {
            progress.animateTo(1f, tween(loadedComposition.duration.roundToInt(), easing = LinearEasing))
        }
        state.playing = false
    }

    Box(
        modifier = modifier.fillMaxSize().background(colorResource(R.color.splash_background)),
        contentAlignment = Alignment.Center
    ) {
        val lottie = drawable
        if (lottie == null || !started) {
            Image(
                painter = painterResource(state.icon),
                contentDescription = stringResource(R.string.cd_nuvio_logo),
                modifier = Modifier.size(IconSize)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(WordmarkSize)
                    .graphicsLayer {
                        val reveal = (progress.value / WORDMARK_REVEAL).coerceIn(0f, 1f)
                        val scale = lerp(OpeningSize / WordmarkSize, 1f, EaseInOut.transform(reveal))
                        scaleX = scale
                        scaleY = scale
                    }
                    .drawBehind {
                        drawIntoCanvas { canvas ->
                            lottie.progress = progress.value
                            lottie.draw(canvas.nativeCanvas)
                        }
                    }
            )
        }
        AnimatedVisibility(
            visible = !state.playing,
            modifier = Modifier.offset(y = SpinnerOffset),
            enter = fadeIn(tween(delayMillis = 400))
        ) {
            LoadingIndicator(modifier = Modifier.size(NuvioTheme.spacing.xxxl))
        }
    }
}

private fun LaunchAnimationPlayer.setSpinnerBrush(brush: Brush, sizePx: Float) = when (brush) {
    is ShaderBrush -> setSpinnerPaint(brush.createShader(Size(sizePx, sizePx)), 0)
    is SolidColor -> setSpinnerPaint(null, brush.value.toArgb())
    else -> setSpinnerPaint(null, Color.White.toArgb())
}
