package dev.cadence.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import android.net.Uri
import android.widget.VideoView
import androidx.compose.ui.viewinterop.AndroidView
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp

private const val CADENCE_MNEMONIC_URL =
    "https://res.cloudinary.com/bjjgeohk/video/upload/v1797394517/cadence_brand_mnemonic_djwol7.mp4"

@Composable
fun CadenceSplash(onFinished: () -> Unit) {
    var videoReady by remember { mutableStateOf(false) }
    var useFallback by remember { mutableStateOf(false) }
    var soundEnabled by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var currentPlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }

    val finish = {
        if (!finished) {
            finished = true
            onFinished()
        }
    }

    // Do not make launch depend on a network stream: show the local branded splash if the
    // mnemonic is unavailable or has not started within a short window.
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(6_000)
        if (!videoReady && !finished) useFallback = true
    }
    LaunchedEffect(useFallback) {
        if (useFallback) {
            kotlinx.coroutines.delay(1_650)
            finish()
        }
    }

    Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) {
        if (useFallback) {
            CadenceSplashAnimation()
        } else {
            if (!videoReady) CadenceSplashAnimation()
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { viewContext ->
                    VideoView(viewContext).apply {
                        alpha = 0f
                        contentDescription = "Cadence brand mnemonic video"
                        setOnPreparedListener { player ->
                            if (!useFallback && !finished) {
                                player.isLooping = false
                                player.setVolume(if (soundEnabled) 1f else 0f, if (soundEnabled) 1f else 0f)
                                currentPlayer = player
                                start()
                                videoReady = true
                            }
                        }
                        setOnCompletionListener { finish() }
                        setOnErrorListener { _, _, _ ->
                            currentPlayer = null
                            if (!finished) useFallback = true
                            true
                        }
                        setVideoURI(Uri.parse(CADENCE_MNEMONIC_URL))
                    }
                },
                update = { view -> view.alpha = if (videoReady) 1f else 0f },
                onRelease = { view ->
                    currentPlayer = null
                    view.stopPlayback()
                }
            )
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (videoReady) {
                    Surface(
                        onClick = {
                            soundEnabled = !soundEnabled
                            currentPlayer?.setVolume(if (soundEnabled) 1f else 0f, if (soundEnabled) 1f else 0f)
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    ) {
                        Text(
                            if (soundEnabled) "Mute" else "Sound on",
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = finish,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f)
                ) {
                    Text(
                        "Skip",
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun CadenceSplashAnimation() {
    val transition = rememberInfiniteTransition(label = "splash-bars")
    val scales = (0..4).map { index ->
        transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 550, delayMillis = index * 140),
                repeatMode = RepeatMode.Reverse
            ),
            label = "voice-bar-$index"
        )
    }
    val dotAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "brand-dot"
    )
    var wordmarkVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { wordmarkVisible = true }
    val rise by animateFloatAsState(targetValue = if (wordmarkVisible) 1f else 0.82f, animationSpec = tween(420), label = "wordmark-rise")
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Row(Modifier.height(56.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                scales.forEach { scale ->
                    Box(Modifier.width(7.dp).height(42.dp).scale(scale.value, 1f).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)))
                }
            }
            Spacer(Modifier.height(28.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.scale(1f, rise)) {
                Text("CADENCE", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.width(5.dp))
                Box(Modifier.padding(top = 8.dp).size(9.dp).alpha(dotAlpha).background(MaterialTheme.colorScheme.primary, CircleShape))
            }
            Spacer(Modifier.height(16.dp))
            Text("VOICE COMPANION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text("Daily accountability, without the noise.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CadenceTopBar() {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CADENCE", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Box(Modifier.padding(start = 3.dp, top = 2.dp).size(6.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
            }
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape) {
                Text("LOCAL", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private data class Destination(val route: String, val label: String, val symbol: String)
private val destinations = listOf(
    Destination("dashboard", "Today", "◷"),
    Destination("browse", "Loop", "↻"),
    Destination("wrap", "Reflect", "◌"),
    Destination("setup", "Setup", "⚙")
)

@Composable
fun CadenceBottomNavigation(page: String, onNavigate: (String) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 4.dp
    ) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { destination ->
                val selected = page == destination.route || (destination.route == "wrap" && page == "reports")
                Surface(
                    onClick = { onNavigate(destination.route) },
                    modifier = Modifier.weight(1f),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(destination.symbol, style = MaterialTheme.typography.titleMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(destination.label, style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
