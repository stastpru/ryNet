package dev.yzewe.rynet.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import dev.yzewe.rynet.R
import dev.yzewe.rynet.data.HomeBg
import dev.yzewe.rynet.data.Pings
import dev.yzewe.rynet.data.Profile
import dev.yzewe.rynet.data.ServerInfo
import dev.yzewe.rynet.data.Status
import dev.yzewe.rynet.data.VpnState
import dev.yzewe.rynet.tr
import kotlin.random.Random

@Composable
fun GrainHomeScreen(
    d: HomeData,
    act: HomeActions,
    clock: State<Long> = remember { mutableStateOf(0L) },
    pane: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val on = d.vpn.status == Status.On && !d.vpn.failing
    val glow by animateFloatAsState(if (on) 1f else 0f, MaterialTheme.motionScheme.slowEffectsSpec(), label = "glow")
    val menu = remember { SlideMenuState() }
    val field = remember { BlobField() }
    val look = Look(c, glow)
    Box(modifier.fillMaxSize().grainBackground(look, field, d.bg)) {
        Column(if (pane) Modifier.fillMaxSize() else Modifier.fillMaxSize().safeDrawingPadding()) {
            Bar(act.onSpeed.takeIf { d.profile?.supported == true }, act.onSettings, look)
            Column(Modifier.padding(horizontal = 16.dp)) {
                var lastAlert by remember { mutableStateOf(d.alert) }
                if (d.alert != null) lastAlert = d.alert
                AnimatedVisibility(d.alert != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    lastAlert?.let { a -> AlertBar(a.text, onClose = { act.onDismissAlert(a.sub) }) }
                }
                AnimatedVisibility(d.geoWarn, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    AlertBar(
                        tr("Списки российских сайтов не загружены: российские сайты пока идут через сервер", "Russian site lists are not loaded: Russian sites go through the server for now"),
                        null,
                        if (d.geoBusy) tr("Загрузка…", "Downloading…") else tr("Скачать", "Download")
                    ) { if (!d.geoBusy) act.onGeoDownload() }
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                val size = minOf(maxWidth * 0.56f, maxHeight * 0.5f).coerceIn(if (pane) 120.dp else 168.dp, 260.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GrainOrb(d.vpn.status, d.vpn.failing, act.onToggle, size, look)
                    Spacer(Modifier.height(36.dp))
                    GrainStatus(d, act, clock, look)
                }
            }
            Column(Modifier.padding(horizontal = 8.dp)) {
                AnimatedVisibility(d.chain, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Box(Modifier.padding(start = 8.dp)) {
                        ViaChip(d.via, d.vpn.status == Status.On, menu, { listOf(chainItem(d)) }, {
                            act.onChainSwitch(it.checked == true)
                            if (it.checked == false) menu.close()
                        }, act.onChain)
                    }
                }
                if (!pane || d.chain) {
                    GrainServerCard(
                        d, on, look, menu,
                        { listOf(chainItem(d)) + d.quickServers() },
                        { if (it.id == CHAIN_ITEM) act.onChainSwitch(it.checked == true) else act.onPickServer(it.id) },
                        act.onServers
                    )
                }
            }
            if (!pane) Spacer(Modifier.height(8.dp))
        }
        SlideMenuHost(menu)
    }
}

private const val FW = 396f
private const val FH = 880f
private const val MARGIN = 120f
private const val STEP = 6f
private val BW = ((FW + 2 * MARGIN) / STEP).toInt()
private val BH = ((FH + 2 * MARGIN) / STEP).toInt()

private val Shapes: List<android.graphics.Path> by lazy {
    fun shape(d: String) = androidx.compose.ui.graphics.vector.PathParser().parsePathString(d).toPath().asAndroidPath()
    listOf(
        shape("M0 29.5L0 374L511.5 248.5L687 48L754.5 0L556 70L132 306.5L95 153L0 29.5Z"),
        shape("M0 86.51L0 308.5L511.84 227.63L687.46 98.43L755 67.5L556.37 112.61L374 0L95.06 166.09L0 86.51Z"),
        shape("M867.17 137.19L855.23 79.8C846.5 37.77 789.83 25.65 761.35 59.72C747.09 76.77 723.24 83.65 701.88 76.86L495.47 11.28C413.62 -14.72 322.31 4.99 258.56 62.43L176.76 136.13C172 140.43 165.68 142.81 159.18 142.77L9.61 141.81C-1.61 141.74 -3.75 157.08 7.16 159.33C7.78 159.46 8.39 159.65 8.96 159.89L198.82 240.75C232.57 255.12 269.63 261.51 306.91 259.4L789.52 231.97C840.04 229.09 876.92 184.08 867.17 137.19Z"),
        shape("M0 22.2L0 281.44L384.91 187L516.98 36.12L567.78 0L418.4 52.68L99.33 230.65L71.49 115.14L0 22.2Z")
    )
}

private class Piece(val shape: Int, val m: FloatArray, val alpha: Float)

private val Pieces = arrayOf(
    Piece(1, floatArrayOf(1f, 0f, -56.82f, 0f, 1f, -19.5f), 1f),
    Piece(2, floatArrayOf(1f, 0f, -229f, 0f, 1f, 139.54f), 1f),
    Piece(0, floatArrayOf(1f, 0f, -130.82f, 0f, 1f, -53f), 1f),
    Piece(3, floatArrayOf(-0.7247f, 0.6891f, 258.46f, 0.6891f, 0.7247f, -136f), 1f)
)

private val PiecePaths: List<android.graphics.Path> by lazy {
    Pieces.map { p ->
        android.graphics.Path(Shapes[p.shape]).apply {
            transform(android.graphics.Matrix().apply { setValues(floatArrayOf(p.m[0], p.m[1], p.m[2], p.m[3], p.m[4], p.m[5], 0f, 0f, 1f)) })
        }
    }
}

private class BlobField {
    private val bitmap = Bitmap.createBitmap(BW, BH, Bitmap.Config.ARGB_8888)
    private val canvas = android.graphics.Canvas(bitmap)
    private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    private val px = IntArray(BW * BH)
    private val tmp = IntArray(BW * BH)
    private var key: List<Int>? = null
    val image = bitmap.asImageBitmap()
    private val maskBitmap = Bitmap.createBitmap(BW, BH, Bitmap.Config.ARGB_8888)
    val mask = maskBitmap.asImageBitmap()

    fun update(base: Int, tints: IntArray, halo: IntArray, haloR: Float) {
        val k = listOf(base, haloR.toBits()) + tints.toList() + halo.toList()
        if (k == key) return
        key = k
        canvas.drawColor(base)
        canvas.save()
        canvas.scale(1f / STEP, 1f / STEP)
        canvas.translate(MARGIN, MARGIN)
        for (i in PiecePaths.indices) {
            paint.color = tints[i]
            canvas.drawPath(PiecePaths[i], paint)
        }
        paint.color = android.graphics.Color.WHITE
        paint.shader = android.graphics.RadialGradient(288f, 716f, haloR, halo, floatArrayOf(0f, 0.5f, 1f), android.graphics.Shader.TileMode.CLAMP)
        canvas.drawCircle(288f, 716f, haloR, paint)
        paint.shader = null
        canvas.restore()
        bitmap.getPixels(px, 0, BW, 0, 0, BW, BH)
        repeat(3) {
            blur(px, tmp, BW, BH, 8, true)
            blur(tmp, px, BW, BH, 8, false)
        }
        bitmap.setPixels(px, 0, BW, 0, 0, BW, BH)
        val br = base shr 16 and 0xFF
        val bg = base shr 8 and 0xFF
        val bb = base and 0xFF
        for (i in px.indices) {
            val p = px[i]
            val diff = kotlin.math.abs((p shr 16 and 0xFF) - br) + kotlin.math.abs((p shr 8 and 0xFF) - bg) + kotlin.math.abs((p and 0xFF) - bb)
            tmp[i] = (diff * 3).coerceAtMost(255) shl 24
        }
        maskBitmap.setPixels(tmp, 0, BW, 0, 0, BW, BH)
        image.prepareToDraw()
        mask.prepareToDraw()
    }

    private fun blur(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int, across: Boolean) {
        val lines = if (across) h else w
        val len = if (across) w else h
        val n = 2 * r + 1
        for (line in 0 until lines) {
            fun at(i: Int): Int {
                val j = i.coerceIn(0, len - 1)
                return if (across) src[line * w + j] else src[j * w + line]
            }
            var sr = 0
            var sg = 0
            var sb = 0
            for (i in -r..r) {
                val p = at(i)
                sr += p shr 16 and 0xFF
                sg += p shr 8 and 0xFF
                sb += p and 0xFF
            }
            for (i in 0 until len) {
                val o = if (across) line * w + i else i * w + line
                dst[o] = (0xFF shl 24) or ((sr / n) shl 16) or ((sg / n) shl 8) or (sb / n)
                val add = at(i + r + 1)
                val sub = at(i - r)
                sr += (add shr 16 and 0xFF) - (sub shr 16 and 0xFF)
                sg += (add shr 8 and 0xFF) - (sub shr 8 and 0xFF)
                sb += (add and 0xFF) - (sub and 0xFF)
            }
        }
    }
}


private class Look(c: ColorScheme, val glow: Float) {
    val dark = c.surface.luminance() < 0.5f
    private val primary: FloatArray = FloatArray(3).also { android.graphics.Color.colorToHSV(c.primary.toArgb(), it) }
    private val tinted = primary[1] >= 0.12f
    private val warmHue: Float = run {
        val diff = ((30f - primary[0] + 540f) % 360f) - 180f
        if (kotlin.math.abs(diff) <= 60f) 30f else (primary[0] + diff.coerceIn(-20f, 20f) + 360f) % 360f
    }
    private val amoled = c.surface.luminance() < 0.002f

    private val tone: FloatArray = FloatArray(3).also { android.graphics.Color.colorToHSV(c.surfaceVariant.toArgb(), it) }

    fun fig(r: Int, g: Int, b: Int, a: Float = 1f): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.RGBToHSV(r, g, b, hsv)
        if (hsv[1] < 0.32f || !tinted) {
            hsv[0] = tone[0]
            hsv[1] = minOf(hsv[1], tone[1] + 0.04f)
        } else {
            hsv[0] = if (hsv[0] in 0f..70f) warmHue else primary[0]
        }
        return Color(android.graphics.Color.HSVToColor(hsv)).copy(alpha = a)
    }

    private fun mix(off: Color, on: Color) = lerp(off, on, glow)

    val bg = if (amoled) Color.Black else c.page
    val blobs: IntArray = if (dark) {
        intArrayOf(
            mix(fig(86, 76, 88, 0.24f), fig(242, 181, 128, 0.44f)).toArgb(),
            mix(fig(38, 34, 44, 0.75f), fig(58, 26, 45, 0.85f)).toArgb(),
            mix(fig(68, 58, 72, 0.22f), fig(232, 71, 143, 0.38f)).toArgb(),
            (if (amoled) Color.Black.copy(alpha = 0.92f) else fig(22, 16, 24, 0.92f)).toArgb()
        )
    } else {
        intArrayOf(
            mix(fig(222, 207, 200, 0.28f), fig(247, 160, 74, 0.36f)).toArgb(),
            mix(fig(236, 225, 221, 0.58f), fig(246, 216, 205, 0.68f)).toArgb(),
            mix(fig(214, 199, 204, 0.24f), fig(232, 71, 143, 0.28f)).toArgb(),
            fig(251, 244, 242, 0.86f).toArgb()
        )
    }
    val haloIn = if (dark) mix(fig(74, 64, 84, 0.28f), fig(247, 160, 74, 0.24f)) else mix(fig(222, 204, 200, 0.42f), fig(247, 160, 74, 0.22f))
    val haloMid = if (dark) mix(fig(57, 50, 65, 0.14f), fig(232, 71, 143, 0.16f)) else mix(fig(222, 204, 200, 0.2f), fig(232, 71, 143, 0.14f))
    val haloR = 130f + 20f * glow
    val grain = if (dark) 0.5f else 0.4f

    val button = c.card
    val shade = Color.Black.copy(alpha = if (dark) 0.6f else 0.25f)
    val icon = if (dark) mix(fig(168, 160, 169), fig(245, 240, 244)) else mix(fig(99, 86, 91), fig(30, 23, 26))
    val orbFill = if (dark) mix(fig(44, 38, 48), fig(66, 38, 54)) else mix(fig(255, 250, 250), fig(250, 218, 222))
    val orbLine = if (dark) mix(fig(142, 132, 145, 0.48f), fig(232, 151, 147)) else mix(fig(134, 120, 126, 0.45f), fig(240, 116, 108))
    val orbWidth = 1.75f + 0.5f * glow
    val orbIcon = if (dark) mix(fig(204, 196, 204), fig(245, 240, 244)) else mix(fig(78, 66, 71), fig(30, 23, 26))
    val title = if (dark) mix(fig(204, 196, 204), fig(245, 240, 244)) else mix(fig(75, 63, 68), fig(30, 23, 26))
    val sub = if (dark) mix(fig(132, 124, 134), fig(168, 160, 169)) else mix(fig(134, 120, 126), fig(99, 86, 91))
    val card = c.card
    val name = title
    val chip = if (dark) fig(168, 160, 169) else fig(99, 86, 91)
    val ping = if (dark) mix(fig(168, 160, 169), fig(242, 181, 128)) else mix(fig(99, 86, 91), fig(176, 96, 30))
}

private const val NOISE = 256

private val grainTexture by lazy {
    val rnd = java.util.Random(7)
    val px = IntArray(NOISE * NOISE) {
        val a = rnd.nextInt(60)
        if (rnd.nextBoolean()) (a shl 24) or 0xFFFFFF else a shl 24
    }
    Bitmap.createBitmap(px, NOISE, NOISE, Bitmap.Config.ARGB_8888).asImageBitmap()
}

private fun grainBrush(scale: Float): ShaderBrush = object : ShaderBrush() {
    override fun createShader(size: Size) = ImageShader(grainTexture, TileMode.Repeated, TileMode.Repeated).apply {
        setLocalMatrix(android.graphics.Matrix().apply { setScale(scale, scale) })
    }
}

@Composable
internal fun HomeBgSample(bg: HomeBg, modifier: Modifier = Modifier) {
    val field = remember { BlobField() }
    val look = Look(MaterialTheme.colorScheme, 1f)
    Box(modifier.grainBackground(look, field, bg))
}

private fun Modifier.grainBackground(look: Look, field: BlobField, bg: HomeBg): Modifier = drawBehind {
    if (bg == HomeBg.Plain) {
        drawRect(look.bg)
        return@drawBehind
    }
    field.update(look.bg.toArgb(), look.blobs, intArrayOf(look.haloIn.toArgb(), look.haloMid.toArgb(), look.haloMid.copy(alpha = 0f).toArgb()), look.haloR + 60f)
    val sx = size.width / FW
    val sy = size.height / FH
    val src = androidx.compose.ui.unit.IntSize(BW, BH)
    val dst = androidx.compose.ui.unit.IntOffset((-MARGIN * sx).toInt(), (-MARGIN * sy).toInt())
    val dstSize = androidx.compose.ui.unit.IntSize(((FW + 2 * MARGIN) * sx).toInt(), ((FH + 2 * MARGIN) * sy).toInt())
    drawImage(field.image, srcSize = src, dstOffset = dst, dstSize = dstSize, filterQuality = androidx.compose.ui.graphics.FilterQuality.Low)
    if (bg == HomeBg.Smooth) return@drawBehind
    drawContext.canvas.saveLayer(androidx.compose.ui.geometry.Rect(Offset.Zero, size), androidx.compose.ui.graphics.Paint())
    drawRect(grainBrush(density * 0.9f), alpha = look.grain)
    drawImage(field.mask, srcSize = src, dstOffset = dst, dstSize = dstSize, filterQuality = androidx.compose.ui.graphics.FilterQuality.Low, blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
    drawContext.canvas.restore()
}

@Composable
private fun Bar(onSpeed: (() -> Unit)?, onSettings: () -> Unit, look: Look) {
    Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp)) {
            if (onSpeed != null) BarButton(Glyph.Speed, tr("Скорость", "Speed"), look, onSpeed)
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_shield), null, tint = look.icon, modifier = Modifier.size(24.dp))
            Text("ryNet", color = look.icon, fontSize = 22.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 2.dp))
        }
        BarButton(Glyph.Settings, tr("Настройки", "Settings"), look, onSettings)
    }
}

@Composable
private fun BarButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, look: Look, onClick: () -> Unit) {
    val view = LocalView.current
    val src = remember { MutableInteractionSource() }
    Box(
        Modifier
            .size(48.dp)
            .pressSquish(src, 0.9f)
            .shadow(6.dp, CircleShape, ambientColor = look.shade, spotColor = look.shade)
            .clip(CircleShape)
            .background(look.button)
            .clickable(src, ripple()) {
                view.haptic(Haptic.Tap)
                onClick()
            }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        FilledIcon(icon, label, look.icon, Modifier.size(24.dp))
    }
}

private val Scallop: RoundedPolygon by lazy { RoundedPolygon.star(20, radius = 1f, innerRadius = 0.9f, rounding = CornerRounding(0.1f)) }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GrainOrb(status: Status, failing: Boolean, onClick: () -> Unit, size: Dp, look: Look) {
    val c = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val on = status == Status.On && !failing
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.94f else 1f, spring(0.5f, 500f), label = "orbPress")
    val fill = look.orbFill
    val line by animateColorAsState(
        when {
            status == Status.Error || failing -> c.error
            status == Status.Connecting -> lerp(look.orbLine, c.primary, 0.6f)
            else -> look.orbLine
        },
        motion.defaultEffectsSpec(),
        label = "orbLine"
    )
    val width = look.orbWidth
    val icon = look.orbIcon
    val turn = remember { Animatable(0f) }
    LaunchedEffect(status) {
        if (status == Status.Connecting) {
            while (true) turn.animateTo(turn.value + 18f, tween(700, easing = LinearEasing))
        } else {
            val rest = (Math.round(turn.value / 18f) * 18f)
            turn.animateTo(rest, spring(0.6f, 300f))
        }
    }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(status) {
        if (status == Status.Error) {
            shake.snapTo(1f)
            shake.animateTo(0f, tween(520))
        }
    }
    val path = remember { Path() }
    val unit = remember { Scallop.toPath().asComposePathSafe() }
    val view = LocalView.current
    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                scaleX = press
                scaleY = press
                translationX = shake.value * 14f * kotlin.math.sin(shake.value * 26f)
            }
            .clickable(src, indication = null, role = Role.Button) {
                view.haptic(if (status == Status.On) Haptic.ToggleOff else Haptic.ToggleOn)
                onClick()
            }
            .semantics { contentDescription = if (status == Status.On) tr("Отключить", "Disconnect") else tr("Подключить", "Connect") },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            path.reset()
            path.addPath(unit)
            path.transform(Matrix().apply {
                translate(center.x, center.y)
                scale(r, r)
            })
            rotate(turn.value, center) {
                drawPath(path, fill)
                val w = width.dp.toPx()
                drawPath(path, line, style = Stroke(w))
            }
        }
        Icon(Glyph.Power, null, tint = icon, modifier = Modifier.size(28.dp))
    }
}

private fun android.graphics.Path.asComposePathSafe(): Path = asComposePath()

@Composable
private fun GrainStatus(d: HomeData, act: HomeActions, clock: State<Long>, look: Look) {
    val c = MaterialTheme.colorScheme
    val vpn: VpnState = d.vpn
    val title = when (vpn.status) {
        Status.On -> if (vpn.failing) tr("Сервер не отвечает", "The server does not respond") else tr("Подключено", "Connected")
        Status.Connecting -> if (vpn.waiting) tr("Жду сеть…", "Waiting for network…") else tr("Подключение…", "Connecting…")
        Status.Error -> tr("Не удалось подключиться", "Couldn't connect")
        Status.Off -> tr("Не подключено", "Not connected")
    }
    val on = vpn.status == Status.On && !vpn.failing
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 24.dp)) {
        AnimatedContent(title, transitionSpec = { fadeIn(tween(220, 60)) togetherWith fadeOut(tween(120)) }, label = "statusTitle") { t ->
            Text(t, style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold), color = look.title, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(4.dp))
        val since = vpn.since.takeIf { on && it > 0 }
        val flag = d.exit?.flag?.takeIf { on && it.isNotEmpty() }
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.animation.AnimatedVisibility(flag != null, enter = fadeIn() + androidx.compose.animation.expandHorizontally(), exit = fadeOut() + androidx.compose.animation.shrinkHorizontally()) {
                var shown by remember { mutableStateOf(flag.orEmpty()) }
                if (flag != null) shown = flag
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FlagIcon(shown, Modifier.size(width = 18.dp, height = 13.dp), RoundedCornerShape(3.dp), outline = false)
                    Spacer(Modifier.width(6.dp))
                }
            }
            Text(
                if (since != null) d.title + " · " + uptime((clock.value - since).coerceAtLeast(0)) else d.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
                color = look.sub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        when {
            vpn.status == Status.On && vpn.failing -> RetryActions(act.onReconnect, act.onServers, Modifier.padding(top = 16.dp))
            vpn.status == Status.Error -> ConnectError(vpn.error, act.onToggle, act.onServers, Modifier.padding(top = 16.dp))
            vpn.error != null && vpn.status != Status.Off -> Text(
                vpn.error,
                style = MaterialTheme.typography.labelLarge,
                color = c.error,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GrainServerCard(
    d: HomeData,
    on: Boolean,
    look: Look,
    menu: SlideMenuState,
    quick: () -> List<SlideItem>,
    onPick: (SlideItem) -> Unit,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val profile: Profile? = d.profile
    val muted = look.chip
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = look.shade, spotColor = look.shade)
            .clip(RoundedCornerShape(20.dp))
            .background(look.card)
            .holdToSlide(menu, enabled = profile != null, items = quick, onPick = onPick, onTap = onClick, corner = 20.dp, ring = false)
    ) {
        Row(Modifier.heightIn(min = 76.dp).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            FlagIcon(profile?.flag.orEmpty(), Modifier.size(width = 54.dp, height = 40.dp), RoundedCornerShape(6.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    profile?.name ?: tr("Выберите сервер", "Choose a server"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = look.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (profile != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val second = when {
                            d.autoOn -> listOf(tr("авто", "auto"), d.autoSub.orEmpty()).filter { it.isNotBlank() }.joinToString(" · ")
                            on && d.exit != null -> d.exit.ip
                            d.info == ServerInfo.Description -> profile.description ?: profile.kind
                            d.info == ServerInfo.Protocol -> profile.kind
                            else -> null
                        }
                        if (second != null) {
                            AnimatedContent(
                                second,
                                Modifier.weight(1f, fill = false),
                                transitionSpec = {
                                    (fadeIn(tween(260, 90)) + slideInVertically(spring(0.85f, 380f)) { it / 2 }) togetherWith
                                        (fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it / 2 }) using SizeTransform(clip = false)
                                },
                                contentAlignment = Alignment.CenterStart,
                                label = "serverLine"
                            ) { text ->
                                Chip(if (d.autoOn) Glyph.Auto else Glyph.ServersOutline, text, muted)
                            }
                        }
                        if (d.pingWaiting) {
                            LoadingIndicator(Modifier.size(20.dp), color = c.primary)
                        } else if (d.ping != null && d.ping != Pings.FAILED) {
                            Chip(Glyph.Bolt, if (d.ping >= 0) tr("${d.ping} мс", "${d.ping} ms") else "—", if (d.ping >= 0) look.ping else muted)
                        }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(Glyph.ArrowRight, null, tint = muted, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun Chip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, color: Color, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
