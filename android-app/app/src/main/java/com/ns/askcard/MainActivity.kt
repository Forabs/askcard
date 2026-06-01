package com.ns.askcard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private const val CardCount = 50
private val Midnight = Color(0xFF09090B)
private val IndigoDeep = Color(0xFF121016)
private val IndigoCard = Color(0xFF201A13)
private val Starlight = Color(0xFFE2E8F0)
private val TarotGold = Color(0xFFE7C16A)
private val TarotGoldSoft = Color(0xFFC99A45)
private val Glow = TarotGold
private const val PrivacyPolicyUrl = "https://forabs.github.io/askcard-legal/privacy.html"
private const val TermsOfUseUrl = "https://forabs.github.io/askcard-legal/terms.html"

data class CardModel(
    val index: Int,
    val angleDegrees: Float,
    val rotationDegrees: Float,
    val icon: String
)

enum class RitualPhase {
    Idle,
    Revealing,
    Result
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        setContent {
            MaterialTheme {
                Surface(color = Midnight) {
                    OracleCardsApp()
                }
            }
        }
    }
}

@Composable
fun OracleCardsApp() {
    val context = LocalContext.current
    val haptics = rememberOracleHaptics()
    val scope = rememberCoroutineScope()
    val cinzel = remember { FontFamily(Font(R.font.cinzel_regular)) }
    val cards = remember { createCards() }
    val copy = remember { OracleData.forSystemLocale() }

    var selectedCard by remember { mutableIntStateOf(-1) }
    var touchCard by remember { mutableIntStateOf(-1) }
    var phase by remember { mutableStateOf(RitualPhase.Idle) }
    var result by remember { mutableStateOf("") }
    var isFlipped by remember { mutableStateOf(false) }
    var showFlash by remember { mutableStateOf(false) }
    var lastSlideBuzz by remember { mutableLongStateOf(0L) }
    var resetVersion by remember { mutableIntStateOf(0) }
    var showHome by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }
    var showAbout by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(260)
        showHome = true
        delay(2_150)
        resetVersion++
        showSplash = false
    }

    BackHandler(enabled = phase == RitualPhase.Result || phase == RitualPhase.Revealing) {
        phase = RitualPhase.Idle
        selectedCard = -1
        touchCard = -1
        isFlipped = false
        showFlash = false
        resetVersion++
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
    ) {
        CosmicBackground()

        if (showHome) {
            Header(cinzel = cinzel, copy = copy)
            AboutButton(text = copy.about, onClick = { showAbout = true })

            if (phase == RitualPhase.Revealing) {
                DimmingOverlay()
                EnergyVortex()
            }

            CardHand(
                cards = cards,
                selectedCard = selectedCard,
                touchCard = touchCard,
                phase = phase,
                resetVersion = resetVersion,
                haptics = haptics,
                dealHapticsEnabled = !showSplash,
                onTapCard = { index ->
                    if (phase == RitualPhase.Idle) {
                        selectedCard = index
                        haptics.medium()
                    }
                },
                onSlideCard = { index ->
                    if (phase != RitualPhase.Idle || index == touchCard) return@CardHand
                    touchCard = index
                    if (index != -1) {
                        selectedCard = index
                        val now = System.currentTimeMillis()
                        if (now - lastSlideBuzz > 50) {
                            lastSlideBuzz = now
                            haptics.light()
                        }
                    }
                },
                onSlideEnd = {
                    touchCard = -1
                }
            )

            AnimatedVisibility(
                visible = selectedCard != -1 && phase == RitualPhase.Idle,
                enter = fadeIn(tween(250)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 78.dp)
            ) {
                RevealButton(
                    text = copy.reveal,
                    onClick = {
                        if (selectedCard == -1 || phase != RitualPhase.Idle) return@RevealButton
                        phase = RitualPhase.Revealing
                        haptics.medium()
                        scope.launch {
                            delay(300)
                            listOf(350L, 250L, 180L, 150L).forEach {
                                haptics.light()
                                delay(it)
                            }
                        }
                        scope.launch {
                            delay(2_000)
                            showFlash = true
                            delay(380)
                            result = copy.answers.random()
                            phase = RitualPhase.Result
                            isFlipped = false
                            delay(320)
                            isFlipped = true
                            showFlash = false
                            haptics.heavy()
                        }
                    }
                )
            }

            if (selectedCard == -1 && phase == RitualPhase.Idle) {
                BottomHint(text = copy.bottomHint)
            }

            ResultOverlay(
                visible = phase == RitualPhase.Result,
                result = result,
                isFlipped = isFlipped,
                cinzel = cinzel,
                answerLabel = copy.answerLabel,
                onClose = {
                    phase = RitualPhase.Idle
                    selectedCard = -1
                    touchCard = -1
                    isFlipped = false
                    showFlash = false
                    resetVersion++
                }
            )

            if (showFlash) {
                ScreenFlash()
            }
        }

        if (showSplash) {
            SplashScreen(title = copy.title, cinzel = cinzel)
        }

        if (showAbout) {
            AboutDialog(
                copy = copy,
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                onDismiss = { showAbout = false },
                onLegalClick = { entry ->
                    val url = when (entry) {
                        LegalEntry.Privacy -> PrivacyPolicyUrl
                        LegalEntry.Terms -> TermsOfUseUrl
                    }
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            )
        }
    }
}

private enum class LegalEntry {
    Privacy,
    Terms
}

@Composable
private fun SplashScreen(title: String, cinzel: FontFamily) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF17152B), Midnight),
                    center = Offset.Unspecified,
                    radius = 900f,
                    tileMode = TileMode.Clamp
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(86.dp)
                    .border(1.dp, TarotGold.copy(alpha = 0.55f), CircleShape)
                    .drawBehind {
                        drawCircle(TarotGold.copy(alpha = 0.1f), radius = size.minDimension * 0.72f)
                    }
            ) {
                Text(
                    text = "☾",
                    color = TarotGold,
                    fontSize = 38.sp,
                    style = TextStyle(shadow = Shadow(TarotGold.copy(alpha = 0.75f), blurRadius = 18f))
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = title,
                color = Color(0xFFFFE8B2),
                fontFamily = cinzel,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (title.length <= 2) 34.sp else 30.sp,
                letterSpacing = if (title.length <= 2) 10.sp else 1.8.sp,
                modifier = if (title.length <= 2) Modifier.padding(start = 10.dp) else Modifier
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (title == "问牌") "静心一问" else "Ask before you draw",
                color = Starlight.copy(alpha = 0.58f),
                fontSize = 13.sp,
                letterSpacing = if (title == "问牌") 4.sp else 1.4.sp,
                modifier = if (title == "问牌") Modifier.padding(start = 4.dp) else Modifier
            )
        }
    }
}

private fun createCards(): List<CardModel> {
    val icons = listOf("✶", "☾", "✦", "☀", "∞")
    return List(CardCount) { index ->
        val angle = 135f + (270f / (CardCount - 1)) * index
        CardModel(
            index = index,
            angleDegrees = angle,
            rotationDegrees = angle + 90f,
            icon = icons[index % icons.size]
        )
    }
}

@Composable
private fun CosmicBackground() {
    val infinite = rememberInfiniteTransition(label = "cosmic")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(22_000, easing = LinearEasing)),
        label = "drift"
    )
    val mist by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(7_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "deepMist"
    )

    Canvas(Modifier.fillMaxSize()) {
        drawRect(
            Brush.verticalGradient(
                colors = listOf(Color(0xFF05060A), Color(0xFF0A0B18), Midnight),
                startY = 0f,
                endY = size.height
            )
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x242D2110), Color(0x101D1710), Color.Transparent),
                center = Offset(size.width * 0.22f, size.height * 0.72f),
                radius = size.minDimension * 0.88f * mist
            ),
            topLeft = Offset(-size.width * 0.42f, size.height * 0.38f),
            size = Size(size.width * 1.18f, size.height * 0.62f)
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(TarotGold.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.16f),
                radius = size.minDimension * 0.54f
            ),
            topLeft = Offset(size.width * 0.52f, -size.height * 0.08f),
            size = Size(size.width * 0.7f, size.height * 0.42f)
        )
        repeat(36) { i ->
            val x = ((i * 73) % 100) / 100f * size.width
            val baseY = ((i * 137) % 100) / 100f * size.height
            val y = (baseY - drift * size.height * (0.12f + (i % 4) * 0.03f)).floorWrap(size.height)
            val alpha = 0.05f + (i % 5) * 0.025f
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = 0.7f + (i % 3) * 0.55f,
                center = Offset(x, y)
            )
        }
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.56f)),
                center = Offset(size.width / 2f, size.height * 0.5f),
                radius = size.maxDimension * 0.64f
            )
        )
        repeat(1) { i ->
            val progress = ((drift * 1.08f + i * 0.52f) % 1f)
            if (progress < 0.12f) {
                val local = progress / 0.12f
                val alpha = sin(local * PI.toFloat()).coerceAtLeast(0f)
                val start = Offset(size.width * 0.96f, size.height * 0.13f)
                val head = start + Offset(-size.width * 0.42f * local, size.height * 0.18f * local)
                val tail = head + Offset(46f, -18f)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.0f), Color.White.copy(alpha = 0.28f * alpha)),
                        start = tail,
                        end = head
                    ),
                    start = tail,
                    end = head,
                    strokeWidth = 0.8f
                )
                drawCircle(Color.White.copy(alpha = 0.32f * alpha), 1.3f, head)
            }
        }
    }
}

@Composable
private fun Header(cinzel: FontFamily, copy: OracleData.Copy) {
    val infinite = rememberInfiniteTransition(label = "header")
    val float by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "headerFloat"
    )
    var question by remember { mutableStateOf(copy.questions.random()) }
    var fading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(8_000)
            fading = true
            delay(600)
            question = copy.questions.random()
            fading = false
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 58.dp)
            .graphicsLayer { translationY = float }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(1.dp, TarotGold.copy(alpha = 0.42f), CircleShape)
                .background(TarotGold.copy(alpha = 0.05f))
        ) {
            Text("☾", color = TarotGold, fontSize = 24.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = copy.title,
            color = Color(0xFFFFE8B2),
            fontFamily = cinzel,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            letterSpacing = 6.sp,
            style = TextStyle(shadow = Shadow(TarotGold.copy(alpha = 0.48f), blurRadius = 14f))
        )
        Spacer(Modifier.height(18.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(292.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xCC17120D),
                            Color(0xCC17120D),
                            Color.Transparent
                        )
                    )
                )
                .border(0.6.dp, TarotGoldSoft.copy(alpha = 0.32f), RoundedCornerShape(50))
                .blur(if (fading) 1.6.dp else 0.dp)
                .alpha(if (fading) 0.35f else 1f)
        ) {
            Text(
                text = if (copy.promptPrefix == "Ask:") "${copy.promptPrefix} \"$question\"" else "${copy.promptPrefix}“$question”",
                color = Starlight,
                fontSize = if (copy.promptPrefix == "Ask:") 12.sp else 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AboutButton(text: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.TopEnd,
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 52.dp, end = 18.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0x6617120D))
                .border(1.dp, TarotGold.copy(alpha = 0.42f), CircleShape)
                .clickable(onClick = onClick)
        ) {
            Text(
                text = "i",
                color = Color(0xFFFFE8B2),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AboutDialog(
    copy: OracleData.Copy,
    versionName: String,
    versionCode: Int,
    onDismiss: () -> Unit,
    onLegalClick: (LegalEntry) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF15110C),
        titleContentColor = Color(0xFFFFE8B2),
        textContentColor = Starlight,
        title = { Text(copy.aboutTitle) },
        text = {
            Column {
                Text(copy.aboutDescription, lineHeight = 20.sp)
                Spacer(Modifier.height(14.dp))
                Text("${copy.versionLabel} $versionName ($versionCode)", color = TarotGold.copy(alpha = 0.88f))
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { onLegalClick(LegalEntry.Privacy) }) {
                    Text(copy.privacyPolicy, color = Color(0xFFFFE8B2))
                }
                TextButton(onClick = { onLegalClick(LegalEntry.Terms) }) {
                    Text(copy.userAgreement, color = Color(0xFFFFE8B2))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(copy.ok, color = Color(0xFFFFE8B2))
            }
        }
    )
}

@Composable
private fun CardHand(
    cards: List<CardModel>,
    selectedCard: Int,
    touchCard: Int,
    phase: RitualPhase,
    resetVersion: Int,
    haptics: OracleHaptics,
    dealHapticsEnabled: Boolean,
    onTapCard: (Int) -> Unit,
    onSlideCard: (Int) -> Unit,
    onSlideEnd: () -> Unit
) {
    val density = LocalDensity.current
    val dealProgress = remember(resetVersion) { Animatable(0f) }

    LaunchedEffect(resetVersion, dealHapticsEnabled) {
        dealProgress.snapTo(0f)
        val dealBeats = launch {
            delay(90)
            if (dealHapticsEnabled) {
                repeat(21) {
                    haptics.deal()
                    delay(70)
                }
            }
        }
        dealProgress.animateTo(1f, tween(1_850, easing = LinearEasing))
        dealBeats.cancel()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(if (phase == RitualPhase.Result) 0f else 1f)
            .pointerInput(phase) {
                if (phase != RitualPhase.Idle) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startPosition = down.position
                    val slideThreshold = 12.dp.toPx()
                    val minCardWidth = 64.dp.toPx()
                    val maxCardWidth = 88.dp.toPx()
                    var moved = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (change.changedToUp()) {
                            if (!moved) {
                                val hit = hitTestCard(
                                    position = change.position,
                                    width = size.width.toFloat(),
                                    height = size.height.toFloat(),
                                    minCardWidth = minCardWidth,
                                    maxCardWidth = maxCardWidth
                                )
                                if (hit != -1) onTapCard(hit)
                            }
                            onSlideEnd()
                            break
                        }
                        val dx = change.position.x - startPosition.x
                        val dy = change.position.y - startPosition.y
                        val distance = kotlin.math.sqrt(dx * dx + dy * dy)
                        if (!moved && distance < slideThreshold) continue
                        moved = true
                        val hit = hitTestCard(
                            position = change.position,
                            width = size.width.toFloat(),
                            height = size.height.toFloat(),
                            minCardWidth = minCardWidth,
                            maxCardWidth = maxCardWidth
                        )
                        onSlideCard(hit)
                    }
                }
            }
    ) {
        cards.forEach { card ->
            OracleCard(
                card = card,
                selected = selectedCard == card.index,
                touched = touchCard == card.index,
                phase = phase,
                dealProgress = dealProgress.value,
                modifier = Modifier.align(Alignment.TopStart),
                density = density
            )
        }
    }
}

@Composable
private fun OracleCard(
    card: CardModel,
    selected: Boolean,
    touched: Boolean,
    phase: RitualPhase,
    dealProgress: Float,
    modifier: Modifier,
    density: androidx.compose.ui.unit.Density
) {
    val revealingSelected = phase == RitualPhase.Revealing && selected
    val highlighted = selected || revealingSelected
    val glowScale = if (highlighted) {
        val glowPulse = rememberInfiniteTransition(label = "cardGlow${card.index}").animateFloat(
            initialValue = 0.7f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "cardGlowPulse${card.index}"
        )
        glowPulse.value
    } else {
        1f
    }

    BoxWithScreenMetrics { screenWidth, screenHeight ->
        val minSide = min(screenWidth, screenHeight)
        val cardWidthDp = with(density) { (minSide * 0.205f).toDp().coerceIn(64.dp, 88.dp) }
        val cardWidthPx = with(density) { cardWidthDp.toPx() }
        val cardHeightPx = cardWidthPx * 2f
        val radius = minSide * 0.34f
        val center = Offset(screenWidth / 2f, screenHeight * 0.52f)
        val radians = card.angleDegrees * PI.toFloat() / 180f
        val target = Offset(radius * cos(radians), radius * sin(radians))
        val revealingOther = phase == RitualPhase.Revealing && !selected
        val p = cardDealProgress(dealProgress, card.index)
        val x = if (revealingSelected) center.x - cardWidthPx / 2f else center.x + target.x * p - cardWidthPx / 2f
        val y = if (revealingSelected) center.y - cardHeightPx / 2f else center.y + target.y * p - cardHeightPx / 2f
        val scale = when {
            revealingSelected -> 1.64f + (glowScale - 1f) * 0.018f
            revealingOther -> 0.3f
            else -> 0.72f + 0.28f * p
        }
        val alpha = when {
            phase == RitualPhase.Result -> 0f
            revealingOther -> 0f
            else -> p
        }
        val rotation = if (revealingSelected) 0f else card.rotationDegrees

        Box(
            modifier = modifier
                .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                .size(cardWidthDp, cardWidthDp * 2f)
                .graphicsLayer {
                    rotationZ = rotation
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                    shadowElevation = if (selected || revealingSelected) 24f else 6f
                }
        ) {
            CardBack(
                icon = card.icon,
                highlighted = highlighted,
                glowScale = glowScale
            )
        }
    }
}

private fun cardDealProgress(dealProgress: Float, index: Int): Float {
    val elapsed = dealProgress * 1_850f
    val local = ((elapsed - index * 18f) / 950f).coerceIn(0f, 1f)
    return FastOutSlowInEasing.transform(local)
}

@Composable
private fun CardBack(icon: String, highlighted: Boolean, glowScale: Float) {
    val border = if (highlighted) Color(0xFFFFE6A8) else TarotGold.copy(alpha = 0.72f)
    val shadowAlpha = if (highlighted) 0.48f * glowScale.coerceIn(0.8f, 1.18f) else 0.13f
    val faceBrush = Brush.radialGradient(
        listOf(Color(0xFF202027), Color(0xFF111217), Color(0xFF07080B)),
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(9.dp))
            .background(faceBrush)
            .border(if (highlighted) 2.dp else 1.4.dp, border, RoundedCornerShape(9.dp))
            .drawBehind {
                drawCircle(TarotGold.copy(alpha = shadowAlpha), radius = size.maxDimension * 0.52f)
                drawTarotBackOrnaments(icon = icon, highlighted = highlighted)
            }
    ) {
        Text(
            text = when (icon) {
                "☀" -> "☀"
                "☾" -> "☾"
                else -> "✦"
            },
            color = TarotGold,
            fontSize = 31.sp,
            style = TextStyle(shadow = Shadow(TarotGold.copy(alpha = 0.92f), blurRadius = 16f))
        )
    }
}

private fun DrawScope.drawTarotBackOrnaments(icon: String, highlighted: Boolean) {
    val gold = TarotGold.copy(alpha = if (highlighted) 0.92f else 0.72f)
    val muted = TarotGoldSoft.copy(alpha = if (highlighted) 0.58f else 0.42f)
    val hairline = 0.62.dp.toPx()
    val fine = 0.42.dp.toPx()
    val inset = size.width * 0.085f
    val innerInset = size.width * 0.15f
    val corner = size.width * 0.07f

    drawRoundRect(
        color = gold,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2f, size.height - inset * 2f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(1.dp.toPx())
    )
    drawRoundRect(
        color = muted,
        topLeft = Offset(innerInset, innerInset),
        size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
        cornerRadius = CornerRadius(corner * 0.72f, corner * 0.72f),
        style = Stroke(fine)
    )

    val c = center
    val ring = size.width * 0.36f
    drawCircle(muted, radius = ring, center = c, style = Stroke(hairline))
    drawCircle(gold.copy(alpha = 0.5f), radius = ring * 0.76f, center = c, style = Stroke(fine))

    repeat(32) { i ->
        val angle = i * 360f / 32f
        val longRay = i % 4 == 0
        val start = ring * if (longRay) 0.86f else 0.93f
        val end = ring * if (longRay) 1.18f else 1.08f
        val radians = angle * PI.toFloat() / 180f
        drawLine(
            color = muted.copy(alpha = if (longRay) muted.alpha else muted.alpha * 0.55f),
            start = Offset(c.x + cos(radians) * start, c.y + sin(radians) * start),
            end = Offset(c.x + cos(radians) * end, c.y + sin(radians) * end),
            strokeWidth = if (longRay) fine else fine * 0.72f
        )
    }

    drawCircle(TarotGold.copy(alpha = 0.1f), radius = ring * 0.58f, center = c)
    drawCircle(gold.copy(alpha = 0.62f), radius = ring * 0.16f, center = c, style = Stroke(hairline))

    val ornamentYTop = size.height * 0.19f
    val ornamentYBottom = size.height * 0.81f
    drawLine(gold.copy(alpha = 0.48f), Offset(size.width * 0.32f, ornamentYTop), Offset(size.width * 0.68f, ornamentYTop), hairline)
    drawLine(gold.copy(alpha = 0.48f), Offset(size.width * 0.32f, ornamentYBottom), Offset(size.width * 0.68f, ornamentYBottom), hairline)
    drawStar(c.copy(y = ornamentYTop), size.width * 0.035f, gold)
    drawStar(c.copy(y = ornamentYBottom), size.width * 0.035f, gold)

    listOf(
        Offset(size.width * 0.19f, size.height * 0.12f),
        Offset(size.width * 0.81f, size.height * 0.12f),
        Offset(size.width * 0.19f, size.height * 0.88f),
        Offset(size.width * 0.81f, size.height * 0.88f)
    ).forEachIndexed { index, point ->
        val flip = if (index % 2 == 0) -1f else 1f
        drawMoon(point, size.width * 0.045f, gold, flip)
        drawStar(point + Offset(flip * size.width * 0.085f, 0f), size.width * 0.024f, muted)
    }

    drawCornerFlourish(Offset(innerInset, innerInset), 0f, muted)
    drawCornerFlourish(Offset(size.width - innerInset, innerInset), 90f, muted)
    drawCornerFlourish(Offset(size.width - innerInset, size.height - innerInset), 180f, muted)
    drawCornerFlourish(Offset(innerInset, size.height - innerInset), 270f, muted)

    if (icon == "☀") {
        repeat(16) { i ->
            val radians = i * 2f * PI.toFloat() / 16f
            drawLine(
                color = gold.copy(alpha = 0.55f),
                start = Offset(c.x + cos(radians) * ring * 0.22f, c.y + sin(radians) * ring * 0.22f),
                end = Offset(c.x + cos(radians) * ring * 0.43f, c.y + sin(radians) * ring * 0.43f),
                strokeWidth = hairline
            )
        }
    } else {
        drawArc(
            color = gold.copy(alpha = 0.56f),
            startAngle = 88f,
            sweepAngle = 205f,
            useCenter = false,
            topLeft = Offset(c.x - ring * 0.34f, c.y - ring * 0.34f),
            size = Size(ring * 0.68f, ring * 0.68f),
            style = Stroke(1.1.dp.toPx())
        )
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    drawLine(color, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 0.65.dp.toPx())
    drawLine(color, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 0.65.dp.toPx())
    drawLine(color.copy(alpha = color.alpha * 0.65f), Offset(center.x - radius * 0.58f, center.y - radius * 0.58f), Offset(center.x + radius * 0.58f, center.y + radius * 0.58f), 0.45.dp.toPx())
    drawLine(color.copy(alpha = color.alpha * 0.65f), Offset(center.x + radius * 0.58f, center.y - radius * 0.58f), Offset(center.x - radius * 0.58f, center.y + radius * 0.58f), 0.45.dp.toPx())
}

private fun DrawScope.drawMoon(center: Offset, radius: Float, color: Color, direction: Float) {
    drawCircle(color.copy(alpha = color.alpha * 0.72f), radius = radius, center = center)
    drawCircle(Color(0xFF111217), radius = radius * 0.86f, center = center + Offset(radius * 0.42f * direction, -radius * 0.04f))
}

private fun DrawScope.drawCornerFlourish(origin: Offset, rotation: Float, color: Color) {
    rotate(rotation, pivot = origin) {
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 82f,
            useCenter = false,
            topLeft = origin + Offset(4.dp.toPx(), 4.dp.toPx()),
            size = Size(30.dp.toPx(), 30.dp.toPx()),
            style = Stroke(0.55.dp.toPx())
        )
        drawArc(
            color = color.copy(alpha = color.alpha * 0.74f),
            startAngle = 10f,
            sweepAngle = 68f,
            useCenter = false,
            topLeft = origin + Offset(11.dp.toPx(), 11.dp.toPx()),
            size = Size(20.dp.toPx(), 20.dp.toPx()),
            style = Stroke(0.42.dp.toPx())
        )
    }
}

@Composable
private fun RevealButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xAA17120D)),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .width(160.dp)
            .height(52.dp)
            .border(1.dp, TarotGold.copy(alpha = 0.55f), RoundedCornerShape(50))
    ) {
        Text(
            text = text,
            color = Color(0xFFFFE8B2),
            fontSize = 17.sp,
            letterSpacing = if (text.length <= 2) 8.sp else 1.5.sp,
            modifier = if (text.length <= 2) Modifier.padding(start = 8.dp) else Modifier
        )
    }
}

@Composable
private fun BottomHint(text: String) {
    val infinite = rememberInfiniteTransition(label = "hint")
    val alpha by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.68f,
        animationSpec = infiniteRepeatable(tween(2_000), RepeatMode.Reverse),
        label = "hintAlpha"
    )
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = text,
            color = Glow.copy(alpha = alpha),
            fontSize = 11.sp,
            letterSpacing = 5.sp
        )
    }
}

@Composable
private fun DimmingOverlay() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color.Transparent, Color(0xB3000000), Color(0xE6000000)),
                center = Offset(size.width / 2f, size.height * 0.52f),
                radius = size.minDimension * 0.62f,
                tileMode = TileMode.Clamp
            )
        )
    }
}

@Composable
private fun EnergyVortex() {
    val infinite = rememberInfiniteTransition(label = "vortex")
    val outerSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6_400, easing = LinearEasing)),
        label = "vortexOuter"
    )
    val middleSpin by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(4_800, easing = LinearEasing)),
        label = "vortexMiddle"
    )
    val innerSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3_100, easing = LinearEasing)),
        label = "vortexInner"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "vortexPulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.52f)
        val base = size.minDimension * 0.22f

        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FFE8B2), TarotGold.copy(alpha = 0.12f), Color.Transparent),
                center = center,
                radius = base * 1.02f * pulse
            ),
            topLeft = Offset(center.x - base * 0.72f, center.y - base * 1.02f),
            size = Size(base * 1.44f, base * 2.04f)
        )
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(center.x - base * 0.42f, center.y + base * 0.86f),
            size = Size(base * 0.84f, base * 0.18f)
        )

        drawVortexArc(center, base * 1.24f, outerSpin, 188f, TarotGold.copy(alpha = 0.24f), 1.0.dp.toPx())
        drawVortexArc(center, base * 0.96f, middleSpin, 148f, TarotGold.copy(alpha = 0.36f), 0.9.dp.toPx())
        drawVortexArc(center, base * 0.68f, innerSpin, 112f, Color(0xFFFFE8B2).copy(alpha = 0.34f), 0.75.dp.toPx())

        repeat(4) { index ->
            val orbit = base * (0.66f + (index % 2) * 0.27f)
            val angle = (outerSpin * (0.8f + index * 0.07f) + index * 52f) * PI.toFloat() / 180f
            val point = Offset(
                x = center.x + cos(angle) * orbit,
                y = center.y + sin(angle) * orbit * 1.05f
            )
            val alpha = 0.13f + (index % 2) * 0.07f
            drawCircle(Color.White.copy(alpha = alpha), radius = 0.9.dp.toPx(), center = point)
            drawCircle(TarotGold.copy(alpha = alpha * 0.32f), radius = 3.2.dp.toPx(), center = point)
        }
    }
}

private fun DrawScope.drawVortexArc(
    center: Offset,
    radius: Float,
    rotation: Float,
    sweep: Float,
    color: Color,
    strokeWidth: Float
) {
    val topLeft = Offset(center.x - radius, center.y - radius)
    val arcSize = Size(radius * 2f, radius * 2f)
    drawArc(
        color = color.copy(alpha = color.alpha * 0.32f),
        startAngle = rotation + sweep * 0.72f,
        sweepAngle = sweep * 0.28f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(strokeWidth * 0.55f)
    )
    drawArc(
        color = color,
        startAngle = rotation,
        sweepAngle = sweep * 0.74f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(strokeWidth)
    )
    drawArc(
        color = Color.White.copy(alpha = color.alpha * 0.42f),
        startAngle = rotation + sweep * 0.1f,
        sweepAngle = sweep * 0.12f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(strokeWidth * 0.58f)
    )
}

@Composable
private fun ResultOverlay(
    visible: Boolean,
    result: String,
    isFlipped: Boolean,
    cinzel: FontFamily,
    answerLabel: String,
    onClose: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450)),
        exit = fadeOut(tween(260))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            ResultAtmosphere()
            Text(
                text = answerLabel,
                color = TarotGold.copy(alpha = 0.86f),
                fontFamily = cinzel,
                fontSize = 13.sp,
                letterSpacing = 7.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 92.dp)
            )
            ResultCard(result = result, isFlipped = isFlipped)
        }
    }
}

@Composable
private fun ResultAtmosphere() {
    val infinite = rememberInfiniteTransition(label = "resultAtmosphere")
    val pulse by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(6_000), RepeatMode.Reverse),
        label = "resultRay"
    )
    Canvas(Modifier.fillMaxSize()) {
        drawOval(
            brush = Brush.radialGradient(
                listOf(TarotGold.copy(alpha = 0.13f), TarotGoldSoft.copy(alpha = 0.05f), Color.Transparent),
                center = Offset(size.width / 2f, size.height * 0.12f),
                radius = size.minDimension * pulse
            ),
            topLeft = Offset(size.width * 0.05f, -size.height * 0.05f),
            size = Size(size.width * 0.9f, size.height * 0.7f)
        )
        repeat(18) { i ->
            val x = ((i * 47) % 100) / 100f * size.width
            val y = ((i * 83) % 100) / 100f * size.height
            drawCircle(Color.White.copy(alpha = 0.12f + (i % 3) * 0.04f), 1.5f + (i % 2), Offset(x, y))
        }
    }
}

@Composable
private fun ResultCard(result: String, isFlipped: Boolean) {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(isFlipped) {
        rotation.animateTo(if (isFlipped) 180f else 0f, tween(820, easing = FastOutSlowInEasing))
    }
    val infinite = rememberInfiniteTransition(label = "resultFloat")
    val float by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "resultFloatValue"
    )

    Box(
        modifier = Modifier
            .width(260.dp)
            .aspectRatio(0.62f)
            .graphicsLayer {
                translationY = float
                cameraDistance = 18f * density
                rotationY = rotation.value
            }
    ) {
        if (rotation.value <= 90f) {
            ResultCardBack()
        } else {
            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                ResultCardFront(result)
            }
        }
    }
}

@Composable
private fun ResultCardBack() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF191815), Color(0xFF07080B))))
            .border(1.dp, TarotGold.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
    ) {
        CardBack(icon = "☾", highlighted = false, glowScale = 1f)
    }
}

@Composable
private fun ResultCardFront(result: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF19150E), Color(0xFF090806))))
            .border(2.4.dp, Color(0xFFFFD36F), RoundedCornerShape(22.dp))
            .drawBehind {
                drawCircle(TarotGold.copy(alpha = 0.08f), radius = size.maxDimension * 0.55f)
            }
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .border(1.2.dp, Color(0xFFEAC66F).copy(alpha = 0.82f), RoundedCornerShape(16.dp))
                .background(Color(0xFF1A1710).copy(alpha = 0.72f))
                .padding(vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("☾", color = Color(0xFFFFD36F), fontSize = 23.sp, modifier = Modifier.align(Alignment.TopCenter))
            VerticalAnswer(result)
            Text("✦", color = Color(0xFFFFD36F), fontSize = 22.sp, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun VerticalAnswer(result: String) {
    val isEnglish = result.any { it in 'A'..'Z' || it in 'a'..'z' }
    if (isEnglish) {
        Text(
            text = result.uppercase(),
            color = Color(0xFFFFF8DC),
            fontSize = when {
                result.length <= 10 -> 29.sp
                result.length <= 22 -> 23.sp
                else -> 19.sp
            },
            fontWeight = FontWeight.Black,
            lineHeight = 28.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 22.dp, vertical = 44.dp),
            style = TextStyle(
                shadow = Shadow(
                    color = TarotGold.copy(alpha = 0.5f),
                    blurRadius = 7f
                )
            )
        )
        return
    }

    val fontSize = when {
        result.length <= 4 -> 34.sp
        result.length <= 7 -> 29.sp
        result.length <= 10 -> 24.sp
        else -> 21.sp
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(vertical = 44.dp)
    ) {
        result.forEach { char ->
            Text(
                text = char.toString(),
                color = Color(0xFFFFF8DC),
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                lineHeight = fontSize,
                style = TextStyle(
                    shadow = Shadow(
                        color = TarotGold.copy(alpha = 0.88f),
                        blurRadius = 7f
                    )
                )
            )
        }
    }
}

@Composable
private fun ScreenFlash() {
    val flash = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        flash.snapTo(0f)
        flash.animateTo(1f, tween(120))
        flash.animateTo(0f, tween(1_100))
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = flash.value))
    )
}

private fun hitTestCard(
    position: Offset,
    width: Float,
    height: Float,
    minCardWidth: Float,
    maxCardWidth: Float
): Int {
    val minSide = min(width, height)
    val radius = minSide * 0.34f
    val center = Offset(width / 2f, height * 0.52f)
    val cardWidth = (minSide * 0.205f).coerceIn(minCardWidth, maxCardWidth)
    val cardHeight = cardWidth * 2f
    val padding = cardWidth * 0.22f

    var bestIndex = -1
    var bestScore = Float.MAX_VALUE

    repeat(CardCount) { index ->
        val angle = 135f + (270f / (CardCount - 1)) * index
        val radians = angle * PI.toFloat() / 180f
        val cardCenter = Offset(
            x = center.x + radius * cos(radians),
            y = center.y + radius * sin(radians)
        )
        val rotation = (angle + 90f) * PI.toFloat() / 180f
        val dx = position.x - cardCenter.x
        val dy = position.y - cardCenter.y
        val localX = dx * cos(rotation) + dy * sin(rotation)
        val localY = -dx * sin(rotation) + dy * cos(rotation)

        if (abs(localX) <= cardWidth / 2f + padding && abs(localY) <= cardHeight / 2f + padding) {
            val score = abs(localX) + abs(localY) * 0.05f
            if (score < bestScore || (score == bestScore && index > bestIndex)) {
                bestScore = score
                bestIndex = index
            }
        }
    }

    if (bestIndex != -1) return bestIndex

    val dx = position.x - center.x
    val dy = position.y - center.y
    val dist = kotlin.math.sqrt(dx * dx + dy * dy)
    if (dist !in (radius * 0.38f)..(radius + cardHeight * 0.62f)) return -1

    var deg = atan2(dy, dx) * 180f / PI.toFloat()
    if (deg < 0f) deg += 360f
    var cardAngle = deg
    if (cardAngle < 135f) cardAngle += 360f
    if (cardAngle < 135f - 18f || cardAngle > 405f + 18f) return -1
    return ((cardAngle - 135f) / (270f / (CardCount - 1))).roundToInt().coerceIn(0, CardCount - 1)
}

private fun Float.floorWrap(max: Float): Float {
    var value = this
    while (value < 0f) value += max
    while (value > max) value -= max
    return value
}

@Composable
private fun BoxWithScreenMetrics(content: @Composable (Float, Float) -> Unit) {
    BoxWithConstraintsShim(content)
}

@Composable
private fun BoxWithConstraintsShim(content: @Composable (Float, Float) -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        content(with(density) { maxWidth.toPx() }, with(density) { maxHeight.toPx() })
    }
}
