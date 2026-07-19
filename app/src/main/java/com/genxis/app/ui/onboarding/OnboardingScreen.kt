package com.genxis.app.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.genxis.app.AppUiState
import com.genxis.app.AppViewModel
import com.genxis.app.OnbPhase
import com.genxis.app.data.OnbOption
import com.genxis.app.data.OnbQuestion
import com.genxis.app.ui.npc.NpcCharacter
import com.genxis.app.ui.theme.GenXisBg
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisDeep
import com.genxis.app.ui.theme.GenXisMuted
import com.genxis.app.ui.theme.GenXisText

@Composable
fun OnboardingScreen(
    viewModel: AppViewModel,
    onDone: () -> Unit
) {
    val state by viewModel.ui.collectAsState()

    if (state.phase is OnbPhase.Done) {
        onDone()
        return
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GenXisBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Text(
                text = progressLabel(state),
                style = MaterialTheme.typography.labelLarge,
                color = GenXisMuted
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = GenXisBlue,
                trackColor = GenXisBlue.copy(alpha = 0.14f)
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                NpcCharacter(isTalking = state.talking, modifier = Modifier.size(220.dp))
            }

            Spacer(Modifier.height(8.dp))

            Bubble(text = currentLine(state))

            Spacer(Modifier.height(14.dp))

            when (state.phase) {
                is OnbPhase.Intro -> IntroActions(onStart = viewModel::startOnboarding)
                is OnbPhase.Asking -> {
                    val q = state.current
                    if (q != null && state.showOptions) {
                        QuestionBody(
                            question = q,
                            onPick = { viewModel.pickOption(q, it) },
                            onSubmitCustom = { viewModel.submitCustom(q, it) }
                        )
                    }
                }
                is OnbPhase.Reply -> ReplyHint()
                is OnbPhase.Saving -> Text(
                    "正在生成你的创业者画像…",
                    style = MaterialTheme.typography.bodyLarge,
                    color = GenXisMuted
                )
                else -> Unit
            }
        }
    }
}

@Composable
private fun QuestionBody(
    question: OnbQuestion,
    onPick: (OnbOption) -> Unit,
    onSubmitCustom: (String) -> Unit
) {
    var customText by remember(question.id) { mutableStateOf("") }

    Text(
        text = question.prompt,
        style = MaterialTheme.typography.titleMedium,
        color = GenXisText
    )
    Spacer(Modifier.height(10.dp))

    // 手动 2 列网格(避免 LazyGrid 嵌进 verticalScroll 的无限高度问题)
    question.options.chunked(2).forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.forEach { opt ->
                OutlinedButton(
                    onClick = { onPick(opt) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = GenXisDeep,
                        containerColor = Color.White.copy(alpha = 0.6f)
                    )
                ) { Text(opt.label, fontWeight = FontWeight.SemiBold) }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
    }

    if (question.allowFreeText) {
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = customText,
            onValueChange = { customText = it },
            placeholder = { Text("或者自己说一句…") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = false
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { onSubmitCustom(customText); customText = "" },
            enabled = customText.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GenXisBlue,
                disabledContainerColor = GenXisBlue.copy(alpha = 0.4f)
            )
        ) { Text("提交自定义回答", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun IntroActions(onStart: () -> Unit) {
    Button(
        onClick = onStart,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GenXisDeep),
        contentPadding = PaddingValues(vertical = 14.dp)
    ) { Text("开始聊聊", fontWeight = FontWeight.Bold) }
}

@Composable
private fun ReplyHint() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("…", color = GenXisMuted, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.size(6.dp))
        Text("小创在记", color = GenXisMuted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Bubble(text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.85f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 6.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            color = GenXisText,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun progressLabel(state: AppUiState): String =
    when (val p = state.phase) {
        is OnbPhase.Asking -> "${p.index + 1} / ${state.total}"
        is OnbPhase.Reply -> "${p.index + 1} / ${state.total}"
        OnbPhase.Intro -> "引导 · 0 / ${state.total}"
        OnbPhase.Saving -> "生成画像中…"
        OnbPhase.Done -> "完成"
    }

private fun currentLine(state: AppUiState): String = when (val p = state.phase) {
    OnbPhase.Intro -> state.script.intro
    is OnbPhase.Asking -> state.current?.npcLine ?: ""
    is OnbPhase.Reply -> p.text
    OnbPhase.Saving -> "收到老板,我把你的画像归拢一下…"
    OnbPhase.Done -> state.script.outro
}
