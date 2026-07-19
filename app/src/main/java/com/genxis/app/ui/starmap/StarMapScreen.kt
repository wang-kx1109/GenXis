package com.genxis.app.ui.starmap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.genxis.app.data.DemoContent
import com.genxis.app.data.Resource
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisCyan
import com.genxis.app.ui.theme.GenXisOrange
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private data class ProjNode(
    val px: Float, val py: Float, val z2: Float,
    val depth: Float, val scale: Float, val resource: Resource
)

private data class Frame(
    val sorted: List<ProjNode>,     // by z2 asc, last = nearest
    val byId: Map<String, ProjNode>,
    val focusId: String
)

private val NODE_COUNT = 58

@Composable
fun StarMapScreen(onOpenDetail: (String) -> Unit) {
    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    var rotX by remember { mutableFloatStateOf(-0.18f) }
    var rotY by remember { mutableFloatStateOf(0.4f) }
    var velX by remember { mutableFloatStateOf(0.001f) }
    var velY by remember { mutableFloatStateOf(0.0022f) }
    var dragging by remember { mutableStateOf(false) }
    var frame by remember { mutableStateOf<Frame?>(null) }
    var focusId by remember { mutableStateOf(DemoContent.resources.first().id) }

    // 自旋 + 拖拽惯性 动画循环(显示刷新节拍)
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanosPacing()
            if (!dragging) {
                rotX += velX
                rotY += velY
                velX *= 0.96f
                velY *= 0.96f
                if (velY.absoluteValue < 0.0008f) velY += 0.00016f
            }
            val sz = viewSize
            if (sz.width > 0 && sz.height > 0) {
                val f = computeFrame(sz.width.toFloat(), sz.height.toFloat(), rotX, rotY)
                frame = f
                focusId = f.focusId
            }
        }
    }

    val density = LocalDensity.current
    val textPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF071A35), Color(0xFF0C2449), Color(0xFF0A1932))
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { viewSize = it }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                        onDrag = { change, drag ->
                            change.consume()
                            val dx = drag.x
                            val dy = drag.y
                            velY = dx * 0.0048f
                            velX = dy * 0.0048f
                            rotY += velY
                            rotX += velX
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { if (!dragging) onOpenDetail(focusId) }
                }
        ) {
            val f = frame ?: return@Canvas
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // 连接线(前面的近邻节点)
            val front = f.sorted.filter { it.depth > 0.48f }.takeLast(14)
            for (i in 0 until front.size - 1) {
                val a = front[i]; val b = front[i + 1]
                drawLine(
                    color = Color(0x2E6BB7FF),
                    start = Offset(a.px, a.py),
                    end = Offset(b.px, b.py),
                    strokeWidth = 1f
                )
            }
            // related 连线(黄)
            f.sorted.forEach { n ->
                if (n.resource.kind != "external") return@forEach
                n.resource.related.forEach { rid ->
                    val t = f.byId[rid] ?: return@forEach
                    drawLine(
                        color = Color(0x59FFD568),
                        start = Offset(n.px, n.py),
                        end = Offset(t.px, t.py),
                        strokeWidth = 2f
                    )
                }
            }
            // 节点
            f.sorted.forEach { n ->
                val external = n.resource.kind == "external"
                val r = maxOf(3f, 4.4f * n.scale)
                drawCircle(
                    color = (if (external) GenXisOrange else GenXisCyan),
                    radius = r,
                    center = Offset(n.px, n.py),
                    alpha = maxOf(0.18f, n.depth * n.depth)
                )
                if (n.depth > 0.68f) {
                    textPaint.textSize = with(density) { 12.dp.toPx() }
                    textPaint.alpha = (minOf(0.95f, n.depth) * 255).toInt()
                    drawContext.canvas.nativeCanvas.drawText(
                        n.resource.short,
                        n.px,
                        n.py - r - 6f,
                        textPaint
                    )
                }
            }
        }

        // 顶部提示
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendDot(GenXisCyan, "蓝色是 todo")
            LegendDot(GenXisOrange, "黄色是外部资源")
        }

        // 底部聚焦卡
        val focus = DemoContent.resource(focusId)
        if (focus != null) {
            FocusCard(
                resource = focus,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(14.dp)
                    .fillMaxWidth()
            ) { onOpenDetail(focus.id) }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(50))
        )
        Spacer(Modifier.size(6.dp))
        Text(text, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
    }
}

@Composable
private fun FocusCard(
    resource: Resource,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit
) {
    Surface(
        modifier = modifier,
        color = Color(0xB31A1932),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x29FFFFFF))
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = resource.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (resource.kind == "external") "外部资源" else "下一步行动",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x29FFFFFF))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.size(8.dp))
            Text(resource.desc, color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp)
            Spacer(Modifier.size(12.dp))
            Button(
                onClick = onOpen,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GenXisBlue)
            ) { Text("查看详情", color = Color.White) }
        }
    }
}

// ---- 球面计算 ----
private fun computeFrame(w: Float, h: Float, rotX: Float, rotY: Float): Frame {
    val radius = min(w, h) * 0.34f
    val focal = radius * 1.65f
    val phi = Math.PI * (3 - sqrt(5.0))
    val cy = cos(rotY); val sy = sin(rotY)
    val cx = cos(rotX); val sx = sin(rotX)

    val projected = ArrayList<ProjNode>(NODE_COUNT)
    for (i in 0 until NODE_COUNT) {
        val y = 1f - i.toFloat() / (NODE_COUNT - 1) * 2f
        val ring = sqrt(1f - y * y)
        val theta = (phi * i).toFloat()
        val nx = cos(theta) * ring * radius
        val ny = y * radius
        val nz = sin(theta) * ring * radius
        val x1 = nx * cy - nz * sy
        val z1 = nz * cy + nx * sy
        val y2 = ny * cx - z1 * sx
        val z2 = z1 * cx + ny * sx
        val scale = focal / (focal - z2)
        val px = w / 2f + x1 * scale
        val py = h / 2f + y2 * scale
        val depth = (z2 + radius) / (radius * 2f)
        val resource = DemoContent.resources[i % DemoContent.resources.size]
        projected.add(ProjNode(px, py, z2, depth, scale, resource))
    }
    projected.sortBy { it.z2 }  // asc: last = nearest
    val byId = HashMap<String, ProjNode>()
    projected.asReversed().forEach { n -> byId.putIfAbsent(n.resource.id, n) }
    val focusId = projected.lastOrNull()?.resource?.id ?: DemoContent.resources.first().id
    return Frame(projected, byId, focusId)
}

// 显示刷新节拍(等下一帧)
private suspend fun withFrameNanosPacing() {
    kotlinx.coroutines.delay(16)
}
