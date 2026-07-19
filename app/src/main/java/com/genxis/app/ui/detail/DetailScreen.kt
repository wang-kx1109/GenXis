package com.genxis.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.genxis.app.data.Resource
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisCyan
import com.genxis.app.ui.theme.GenXisDeep
import com.genxis.app.ui.theme.GenXisMuted
import com.genxis.app.ui.theme.GenXisText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    resource: Resource,
    onJoinJourney: () -> Unit,
    onBack: () -> Unit
) {
    var saved by remember { mutableStateOf(false) }
    var hidden by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFEAF7FF)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // 头部
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(GenXisBlue, GenXisCyan)),
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(resource.icon, fontSize = 42.sp)
                    Spacer(Modifier.size(10.dp))
                    Text(resource.title, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.size(6.dp))
                    Text(resource.desc, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    Spacer(Modifier.size(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        resource.tags.forEach { tag ->
                            AssistChip(
                                onClick = {},
                                label = { Text(tag) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = Color.White.copy(alpha = 0.25f),
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Section("为什么推荐", resource.reason ?: "这个资源可以作为当前阶段的补充探索。")

            val intro = if (resource.kind == "external") {
                resource.profile ?: "外部资源位。"
            } else {
                "这是创业者当前最应该推进的动作,用来把想法变成可验证的行为证据。"
            }
            Section(if (resource.kind == "external") "资源 Profile" else "行动说明", intro)

            // 动作按钮
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onJoinJourney,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GenXisDeep)
                    ) { Text(resource.action, color = Color.White) }
                    OutlinedButton(
                        onClick = { saved = !saved },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (saved) "已收藏" else "收藏", color = GenXisDeep) }
                }
                Spacer(Modifier.size(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { hidden = !hidden },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (hidden) "已隐藏" else "隐藏", color = GenXisMuted) }
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("回星图", color = GenXisDeep) }
                }
            }
            Spacer(Modifier.size(24.dp))
        }
    }
}

@Composable
private fun Section(title: String, body: String) {
    Surface(
        color = Color.White.copy(alpha = 0.7f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = GenXisDeep)
            Spacer(Modifier.size(8.dp))
            Text(body, color = GenXisText, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
