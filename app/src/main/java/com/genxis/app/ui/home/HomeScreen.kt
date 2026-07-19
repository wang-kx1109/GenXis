package com.genxis.app.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.genxis.app.AppViewModel
import com.genxis.app.ui.theme.GenXisBg
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisCyan
import com.genxis.app.ui.theme.GenXisDeep
import com.genxis.app.ui.theme.GenXisMuted
import com.genxis.app.ui.theme.GenXisText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(viewModel: AppViewModel) {
    val profile by viewModel.profile.collectAsState()
    val context = LocalContext.current
    val tags = profile?.tags ?: emptyList()
    val greetingTag = tags.firstOrNull() ?: "创业者"

    Surface(modifier = Modifier.fillMaxSize(), color = GenXisBg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Text(
                text = "老板,你好 👋",
                style = MaterialTheme.typography.headlineMedium,
                color = GenXisDeep
            )
            Text(
                text = "你的个人 agent 已经记住你的画像",
                style = MaterialTheme.typography.bodyMedium,
                color = GenXisMuted
            )

            Spacer(Modifier.height(16.dp))

            // 画像卡片
            HeroCard(tags = tags)

            Spacer(Modifier.height(16.dp))

            Text("接下来", style = MaterialTheme.typography.titleMedium, color = GenXisText)
            Spacer(Modifier.height(10.dp))
            PlaceholderCard("创业星图", "探索外部资源与待办行动", "✦") {
                Toast.makeText(context, "创业星图 · 敬请期待", Toast.LENGTH_SHORT).show()
            }
            Spacer(Modifier.height(10.dp))
            PlaceholderCard("AI 创业搭子", "P9 / 阿强 / PMO 陪你推进", "🤖") {
                Toast.makeText(context, "AI 搭子 · 敬请期待", Toast.LENGTH_SHORT).show()
            }
            Spacer(Modifier.height(10.dp))
            PlaceholderCard("创业旅程", "任务进度与 Weekly Founder Progress", "✓") {
                Toast.makeText(context, "创业旅程 · 敬请期待", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCard(tags: List<String>) {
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
            Text(
                text = "你是 $tags".replace("[", "").replace("]", "").replace(",", "·"),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    AssistChip(
                        onClick = {},
                        label = { Text(tag, fontWeight = FontWeight.SemiBold) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.White.copy(alpha = 0.25f),
                            labelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceholderCard(
    title: String,
    subtitle: String,
    icon: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.85f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(GenXisBlue.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { Text(icon, style = MaterialTheme.typography.titleLarge) }
            Spacer(Modifier.size(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = GenXisDeep)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = GenXisMuted)
            }
        }
    }
}
