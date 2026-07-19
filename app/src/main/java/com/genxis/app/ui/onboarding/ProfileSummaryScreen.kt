package com.genxis.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.genxis.app.ui.npc.NpcCharacter
import com.genxis.app.ui.theme.GenXisBg
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisDeep
import com.genxis.app.ui.theme.GenXisText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSummaryScreen(
    outro: String,
    tags: List<String>,
    onContinue: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = GenXisBg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("你的创业者画像", style = MaterialTheme.typography.titleLarge, color = GenXisDeep)
            Spacer(Modifier.size(16.dp))
            NpcCharacter(isTalking = false, modifier = Modifier.size(180.dp))
            Spacer(Modifier.size(12.dp))
            Surface(
                color = Color.White.copy(alpha = 0.85f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = outro,
                    modifier = Modifier.padding(16.dp),
                    color = GenXisText,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(Modifier.size(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                tags.forEach { tag ->
                    AssistChip(
                        onClick = {},
                        label = { Text(tag, fontWeight = FontWeight.SemiBold) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = GenXisBlue.copy(alpha = 0.16f),
                            labelColor = GenXisDeep
                        )
                    )
                }
            }
            Spacer(Modifier.size(24.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GenXisDeep),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) { Text("开始我的创业旅程 →", fontWeight = FontWeight.Bold) }
        }
    }
}
