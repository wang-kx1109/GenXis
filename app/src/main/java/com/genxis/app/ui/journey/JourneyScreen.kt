package com.genxis.app.ui.journey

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.genxis.app.data.DemoContent
import com.genxis.app.data.Quest
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisCyan
import com.genxis.app.ui.theme.GenXisDeep
import com.genxis.app.ui.theme.GenXisGreen
import com.genxis.app.ui.theme.GenXisMuted
import com.genxis.app.ui.theme.GenXisText
import com.genxis.app.ui.theme.GenXisYellow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JourneyScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFEAF7FF)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("创业旅程", style = MaterialTheme.typography.headlineMedium, color = GenXisDeep)
                Text("EXP 600", color = GenXisMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Spacer(Modifier.size(12.dp))

            // hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(GenXisBlue, GenXisCyan)),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Text("本周完成 3 个推进动作", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.size(10.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.3f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize(0.72f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "North-star metric: Weekly Founder Progress。demo 用完成任务数表示。",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.size(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("需求洞察", "MVP Builder", "Network Master").forEach {
                            AssistChip(
                                onClick = {},
                                label = { Text(it) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = Color.White.copy(alpha = 0.25f),
                                    labelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.size(14.dp))

            Text("任务列表", style = MaterialTheme.typography.titleMedium, color = GenXisDeep)
            Spacer(Modifier.size(8.dp))

            DemoContent.quests.forEach { q ->
                QuestRow(q)
                Spacer(Modifier.size(10.dp))
            }
        }
    }
}

@Composable
private fun QuestRow(q: Quest) {
    val (badgeBg, badgeFg, label) = when (q.status) {
        "done" -> Triple(GenXisGreen.copy(alpha = 0.16f), GenXisGreen, "已完成")
        "locked" -> Triple(GenXisYellow.copy(alpha = 0.2f), Color(0xFF9A6A18), "待解锁")
        else -> Triple(GenXisBlue.copy(alpha = 0.14f), GenXisDeep, "进行中")
    }
    Surface(
        color = if (q.status == "done") Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.8f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(q.title, style = MaterialTheme.typography.titleMedium, color = GenXisText, modifier = Modifier.weight(1f))
                Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
                    Text(label, color = badgeFg, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Spacer(Modifier.size(6.dp))
            Text("${q.type} · +${q.exp} EXP · 完成后更新 Weekly Founder Progress", color = GenXisMuted, fontSize = 12.sp)
        }
    }
}
