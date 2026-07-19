package com.genxis.app.ui.agents

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import com.genxis.app.data.Agent
import com.genxis.app.data.DemoContent
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisCyan
import com.genxis.app.ui.theme.GenXisDeep
import com.genxis.app.ui.theme.GenXisMuted
import com.genxis.app.ui.theme.GenXisText

@Composable
fun AgentsScreen() {
    var selectedId by remember { mutableStateOf(DemoContent.agents.first().id) }
    val selected = DemoContent.agents.first { it.id == selectedId }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFEAF7FF)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(16.dp)
        ) {
            Text("AI 助手", style = MaterialTheme.typography.headlineMedium, color = GenXisDeep)
            Text("3 个 demo agent", color = GenXisMuted, fontSize = 13.sp)
            Spacer(Modifier.size(12.dp))

            DemoContent.agents.forEach { agent ->
                AgentRow(agent = agent, selected = agent.id == selectedId) { selectedId = agent.id }
                Spacer(Modifier.size(10.dp))
            }

            // 选中 agent 的话
            Surface(
                color = Color.White.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 6.dp
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(selected.opening, style = MaterialTheme.typography.titleMedium, color = GenXisDeep)
                    Spacer(Modifier.size(8.dp))
                    Text(selected.advice, color = GenXisText, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.size(12.dp))
                    Surface(
                        color = GenXisBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("推荐下一步", color = GenXisMuted, fontSize = 12.sp)
                            Spacer(Modifier.size(4.dp))
                            Text(selected.quest, color = GenXisDeep, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentRow(agent: Agent, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) GenXisBlue.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.6f)
    val border = if (selected) GenXisBlue.copy(alpha = 0.7f) else Color(0x386098CB)
    Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (selected) Brush.linearGradient(listOf(GenXisBlue, GenXisCyan))
                        else Brush.linearGradient(listOf(Color(0xFF77A7FF), Color(0xFF58D2FF))),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(agent.mark, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.size(10.dp))
            Column {
                Text(agent.name, style = MaterialTheme.typography.titleMedium, color = GenXisDeep)
                Text(agent.title, color = GenXisMuted, fontSize = 12.sp)
            }
        }
    }
}
