package com.genxis.app.ui.npc

import android.graphics.BitmapFactory
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisCyan
import com.genxis.app.ui.theme.GenXisDeep
import kotlin.math.sin

/**
 * NPC 角色。加载优先级:
 *  1) Lottie:assets/npc_idle.json 存在 → 用 Lottie(idle/talking 两文件),自动切换
 *  2) PNG:  assets/npc.png 存在 → 用角色立绘 + 程序驱动 bob/抖动(talking 时更快更晃)
 *  3) Canvas 占位小人(无任何素材时)
 * Rive (.riv) 后续再接。
 */
@Composable
fun NpcCharacter(
    isTalking: Boolean,
    modifier: Modifier = Modifier
) {
    val idleComp by rememberLottieComposition(LottieCompositionSpec.Asset("npc_idle.json"))
    val talkComp by rememberLottieComposition(LottieCompositionSpec.Asset("npc_talking.json"))

    val context = LocalContext.current
    val pngBitmap = remember {
        runCatching {
            context.assets.open("npc.png").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()
    }

    when {
        // Lottie
        (if (isTalking) talkComp ?: idleComp else idleComp) != null -> {
            val comp = if (isTalking) talkComp ?: idleComp else idleComp
            val progress by animateLottieCompositionAsState(
                comp, iterations = Int.MAX_VALUE, isPlaying = true
            )
            LottieAnimation(composition = comp, progress = { progress }, modifier = modifier)
        }
        // PNG 立绘 + 程序动效
        pngBitmap != null -> PngNpc(bitmap = pngBitmap.asImageBitmap(), isTalking = isTalking, modifier = modifier)
        // Canvas 占位
        else -> CanvasPlaceholderNpc(isTalking = isTalking, modifier = modifier)
    }
}

@Composable
private fun PngNpc(
    bitmap: androidx.compose.ui.graphics.ImageBitmap,
    isTalking: Boolean,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "npc")
    val breath by inf.animateFloat(
        initialValue = 0f, targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(if (isTalking) 600 else 3000), RepeatMode.Restart),
        label = "breath"
    )
    val jitter by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (isTalking) 150 else 900), RepeatMode.Restart),
        label = "jitter"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            bitmap = bitmap,
            contentDescription = "NPC 小创",
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val ampY = if (isTalking) 9f else 4f
                    val ampX = if (isTalking) 4f else 0f
                    translationY = sin(breath) * ampY
                    translationX = if (isTalking) (jitter - 0.5f) * 2f * ampX else 0f
                    val s = if (isTalking) 1f + 0.02f * sin(breath * 2f) else 1f
                    scaleX = s
                    scaleY = s
                }
        )
    }
}

@Composable
private fun CanvasPlaceholderNpc(isTalking: Boolean, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "npc")
    val breath by inf.animateFloat(
        initialValue = 0f, targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Restart), label = "breath"
    )
    val blink by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Restart), label = "blink"
    )
    val mouth by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (isTalking) 150 else 900), RepeatMode.Restart),
        label = "mouth"
    )

    Canvas(modifier.size(200.dp)) {
        val w = size.width
        val h = size.height
        val float = sin(breath) * 6f
        val cx = w / 2f
        val headR = w * 0.30f
        val headCy = h * 0.38f + float

        drawCircle(
            color = GenXisCyan.copy(alpha = 0.25f),
            radius = headR * 1.7f,
            center = Offset(cx, headCy)
        )
        val bodyTop = headCy + headR * 0.7f
        drawRoundRect(
            color = GenXisDeep,
            topLeft = Offset(cx - headR * 0.9f, bodyTop),
            size = Size(headR * 1.8f, h - bodyTop - 8f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(headR * 0.5f, headR * 0.5f)
        )
        drawCircle(color = GenXisBlue, radius = headR, center = Offset(cx, headCy))
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = headR, center = Offset(cx - headR * 0.18f, headCy - headR * 0.2f)
        )
        val eyeOpen = if (blink > 0.92f) 0.15f else 1f
        val eyeY = headCy - headR * 0.05f
        val eyeOff = headR * 0.32f
        val eyeR = headR * 0.10f
        drawOval(
            color = Color(0xFF15304A),
            topLeft = Offset(cx - eyeOff - eyeR, eyeY - eyeR * eyeOpen),
            size = Size(eyeR * 2f, eyeR * 2f * eyeOpen)
        )
        drawOval(
            color = Color(0xFF15304A),
            topLeft = Offset(cx + eyeOff - eyeR, eyeY - eyeR * eyeOpen),
            size = Size(eyeR * 2f, eyeR * 2f * eyeOpen)
        )
        val mouthY = headCy + headR * 0.32f
        if (isTalking) {
            val open = (0.4f + 0.6f * (0.5f + 0.5f * sin(mouth * 2 * Math.PI.toFloat())))
            drawOval(
                color = Color(0xFF15304A),
                topLeft = Offset(cx - headR * 0.18f, mouthY - headR * 0.05f * open),
                size = Size(headR * 0.36f, headR * 0.10f * open)
            )
        } else {
            drawArc(
                color = Color(0xFF15304A),
                startAngle = 10f, sweepAngle = 160f, useCenter = false,
                topLeft = Offset(cx - headR * 0.22f, mouthY - headR * 0.12f),
                size = Size(headR * 0.44f, headR * 0.24f),
                style = Stroke(width = headR * 0.06f)
            )
        }
    }
}
