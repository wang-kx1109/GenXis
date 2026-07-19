package com.genxis.app.ui.npc

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * NPC 角色。优先用 assets 里的 Lottie(npc_idle.json / npc_talking.json);
 * 素材缺失时回落到程序绘制的 Canvas 占位小人(眨眼/说话嘴动/呼吸)。
 * 真实素材到位后丢进 assets 即可,无需改本文件。
 */
@Composable
fun NpcCharacter(
    isTalking: Boolean,
    modifier: Modifier = Modifier
) {
    val idleComp by rememberLottieComposition(LottieCompositionSpec.Asset("npc_idle.json"))
    val talkComp by rememberLottieComposition(LottieCompositionSpec.Asset("npc_talking.json"))

    val comp = if (isTalking) talkComp ?: idleComp else idleComp
    if (comp != null) {
        val progress by animateLottieCompositionAsState(
            comp,
            iterations = Int.MAX_VALUE,
            isPlaying = true
        )
        LottieAnimation(composition = comp, progress = { progress }, modifier = modifier)
    } else {
        CanvasPlaceholderNpc(isTalking = isTalking, modifier = modifier)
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

        // 光晕
        drawCircle(
            color = GenXisCyan.copy(alpha = 0.25f),
            radius = headR * 1.7f,
            center = Offset(cx, headCy)
        )

        // 身体(圆角梯形感,用圆角矩形)
        val bodyTop = headCy + headR * 0.7f
        drawRoundRect(
            color = GenXisDeep,
            topLeft = Offset(cx - headR * 0.9f, bodyTop),
            size = Size(headR * 1.8f, h - bodyTop - 8f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(headR * 0.5f, headR * 0.5f)
        )

        // 头
        drawCircle(color = GenXisBlue, radius = headR, center = Offset(cx, headCy))
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = headR, center = Offset(cx - headR * 0.18f, headCy - headR * 0.2f)
        )

        // 眼睛(眨眼:周期内短暂闭合)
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

        // 嘴:talking 时张合,idle 时一条微笑线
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
