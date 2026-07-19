package com.genxis.app.ui.npc

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.genxis.app.ui.theme.GenXisOrange
import com.genxis.app.ui.theme.GenXisYellow

/**
 * 用户自己的形象。优先用 assets/user_avatar.png(放进来即替换),
 * 否则用 Canvas 画一个橙色调小人和蓝色 NPC 区分开。
 */
@Composable
fun UserAvatar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bmp = remember {
        runCatching {
            context.assets.open("user_avatar.png").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()
    }
    if (bmp != null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "用户",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        CanvasPlaceholderUser(modifier = modifier)
    }
}

@Composable
private fun CanvasPlaceholderUser(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val headR = w * 0.30f
        val headCy = h * 0.40f

        drawCircle(
            color = GenXisYellow.copy(alpha = 0.22f),
            radius = headR * 1.6f,
            center = Offset(cx, headCy)
        )
        // 身体
        val bodyTop = headCy + headR * 0.7f
        drawRoundRect(
            color = GenXisOrange,
            topLeft = Offset(cx - headR * 0.9f, bodyTop),
            size = Size(headR * 1.8f, h - bodyTop - 6f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(headR * 0.5f, headR * 0.5f)
        )
        // 头
        drawCircle(color = GenXisYellow, radius = headR, center = Offset(cx, headCy))
        drawCircle(
            color = Color.White.copy(alpha = 0.3f),
            radius = headR, center = Offset(cx - headR * 0.18f, headCy - headR * 0.2f)
        )
        // 眼睛
        val eyeY = headCy - headR * 0.05f
        val eyeOff = headR * 0.32f
        val eyeR = headR * 0.10f
        drawOval(
            color = Color(0xFF5A2E00),
            topLeft = Offset(cx - eyeOff - eyeR, eyeY - eyeR),
            size = Size(eyeR * 2f, eyeR * 2f)
        )
        drawOval(
            color = Color(0xFF5A2E00),
            topLeft = Offset(cx + eyeOff - eyeR, eyeY - eyeR),
            size = Size(eyeR * 2f, eyeR * 2f)
        )
        // 微笑
        drawArc(
            color = Color(0xFF5A2E00),
            startAngle = 10f, sweepAngle = 160f, useCenter = false,
            topLeft = Offset(cx - headR * 0.22f, headCy + headR * 0.22f),
            size = Size(headR * 0.44f, headR * 0.24f),
            style = Stroke(width = headR * 0.06f)
        )
    }
}
