package com.genxis.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.genxis.app.AppUiState
import com.genxis.app.AppViewModel
import com.genxis.app.OnbPhase
import com.genxis.app.data.OnbOption
import com.genxis.app.data.OnbQuestion
import com.genxis.app.ui.npc.NpcCharacter
import com.genxis.app.ui.npc.UserAvatar
import com.genxis.app.ui.theme.GenXisBg
import com.genxis.app.ui.theme.GenXisBlue
import com.genxis.app.ui.theme.GenXisDeep
import com.genxis.app.ui.theme.GenXisMuted
import com.genxis.app.ui.theme.GenXisText

private enum class TailSide { LEFT, RIGHT }

/** 对话气泡形状:圆角矩形 + 一侧三角尾巴指向头像。 */
private class BubbleShape(
    private val tail: TailSide,
    private val tailPad: Dp,
    private val corner: Dp,
    private val tailHalf: Dp
) : Shape {
    override fun createOutline(size: androidx.compose.ui.geometry.Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width; val h = size.height
        val c = with(density) { corner.toPx() }
        val tp = with(density) { tailPad.toPx() }
        val th = with(density) { tailHalf.toPx() }
        val body = when (tail) {
            TailSide.LEFT -> Rect(tp, 0f, w, h)
            TailSide.RIGHT -> Rect(0f, 0f, w - tp, h)
        }
        val path = Path().apply {
            addRoundRect(RoundRect(body, CornerRadius(c, c), CornerRadius(c, c), CornerRadius(c, c), CornerRadius(c, c)))
            if (tail == TailSide.LEFT) {
                moveTo(body.left, h / 2 - th)
                lineTo(0f, h / 2)
                lineTo(body.left, h / 2 + th)
            } else {
                moveTo(body.right, h / 2 - th)
                lineTo(w, h / 2)
                lineTo(body.right, h / 2 + th)
            }
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun OnboardingScreen(
    viewModel: AppViewModel,
    onDone: () -> Unit
) {
    val state by viewModel.ui.collectAsState()
    if (state.phase is OnbPhase.Done) {
        onDone(); return
    }

    Surface(modifier = Modifier.fillMaxSize(), color = GenXisBg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            ProgressHeader(state)
            Spacer(Modifier.height(10.dp))

            // NPC 行:头像左,气泡指向它
            Row(verticalAlignment = Alignment.Top) {
                NpcCharacter(isTalking = state.talking, modifier = Modifier.size(112.dp))
                Spacer(Modifier.size(6.dp))
                ChatBubble(
                    tail = TailSide.LEFT,
                    modifier = Modifier.weight(1f)
                ) {
                    AnimatedContent(
                        targetState = currentNpcLine(state),
                        transitionSpec = { (fadeIn() + slideInVertically { it / 4 }) togetherWith (fadeOut() + slideOutVertically { -it / 8 }) },
                        label = "npcLine"
                    ) { line ->
                        Text(line, color = GenXisText, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // 用户行:气泡指向右下头像,气泡里是答案
            val showUserBubble = when (state.phase) {
                is OnbPhase.Asking -> state.showOptions
                is OnbPhase.Reply -> true
                OnbPhase.Intro -> true
                else -> false
            }
            if (showUserBubble) {
                Row(verticalAlignment = Alignment.Bottom) {
                    ChatBubble(
                        tail = TailSide.RIGHT,
                        modifier = Modifier.weight(1f)
                    ) {
                        UserBubbleContent(
                            state = state,
                            onPick = { q, o -> viewModel.pickOption(q, o) },
                            onStart = viewModel::startOnboarding
                        )
                    }
                    Spacer(Modifier.size(6.dp))
                    UserAvatar(modifier = Modifier.size(84.dp))
                }
            }

            // 自定义输入
            val q = state.current
            if (state.phase is OnbPhase.Asking && state.showOptions && q?.allowFreeText == true) {
                Spacer(Modifier.height(8.dp))
                CustomInput(q) { viewModel.submitCustom(q, it) }
            }

            if (state.phase is OnbPhase.Saving) {
                Spacer(Modifier.height(6.dp))
                Text("正在生成你的创业者画像…", color = GenXisMuted, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ProgressHeader(state: AppUiState) {
    Text(progressLabel(state), style = MaterialTheme.typography.labelLarge, color = GenXisMuted)
    Spacer(Modifier.height(6.dp))
    LinearProgressIndicator(
        progress = { state.progress },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
        color = GenXisBlue,
        trackColor = GenXisBlue.copy(alpha = 0.14f)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserBubbleContent(
    state: AppUiState,
    onPick: (OnbQuestion, OnbOption) -> Unit,
    onStart: () -> Unit
) {
    AnimatedContent(
        targetState = state.phase,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "userBubble"
    ) { phase ->
        when (phase) {
            OnbPhase.Intro -> Button(
                onClick = onStart,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GenXisDeep)
            ) { Text("开始聊聊", fontWeight = FontWeight.Bold) }
            is OnbPhase.Asking -> {
                val q = state.current
                if (q != null) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.prompt, style = MaterialTheme.typography.labelLarge, color = GenXisMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        q.options.forEach { opt ->
                            OutlinedButton(
                                onClick = { onPick(q, opt) },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = GenXisDeep,
                                    containerColor = Color.White.copy(alpha = 0.5f)
                                )
                            ) { Text(opt.label, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }
            }
            is OnbPhase.Reply -> {
                val qid = state.script.questions.getOrNull(phase.phaseAsIndex())?.id
                val said = qid?.let { state.answers[it] }
                Surface(color = GenXisBlue.copy(alpha = 0.14f), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = said ?: "",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = GenXisDeep,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
private fun CustomInput(question: OnbQuestion, onSubmit: (String) -> Unit) {
    var text by remember(question.id) { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("或者自己说一句…", color = GenXisMuted) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )
        Spacer(Modifier.size(8.dp))
        Button(
            onClick = { onSubmit(text); text = "" },
            enabled = text.isNotBlank(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GenXisBlue,
                disabledContainerColor = GenXisBlue.copy(alpha = 0.4f)
            )
        ) { Text("发送", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun ChatBubble(
    tail: TailSide,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = BubbleShape(tail, tailPad = 16.dp, corner = 18.dp, tailHalf = 10.dp)
    val pad = when (tail) {
        TailSide.LEFT -> PaddingValues(start = 22.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
        TailSide.RIGHT -> PaddingValues(end = 22.dp, start = 12.dp, top = 10.dp, bottom = 10.dp)
    }
    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.White.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, GenXisBlue.copy(alpha = 0.22f)),
        shadowElevation = 6.dp
    ) {
        Box(Modifier.padding(pad).fillMaxWidth()) { content() }
    }
}

// reuse via import to avoid qualified call
private fun OnbPhase.phaseAsIndex(): Int = when (this) {
    is OnbPhase.Asking -> index
    is OnbPhase.Reply -> index
    else -> -1
}

private fun progressLabel(state: AppUiState): String = when (val p = state.phase) {
    is OnbPhase.Asking -> "${p.index + 1} / ${state.total}"
    is OnbPhase.Reply -> "${p.index + 1} / ${state.total}"
    OnbPhase.Intro -> "引导 · 0 / ${state.total}"
    OnbPhase.Saving -> "生成画像中…"
    OnbPhase.Done -> "完成"
}

private fun currentNpcLine(state: AppUiState): String = when (val p = state.phase) {
    OnbPhase.Intro -> state.script.intro
    is OnbPhase.Asking -> state.current?.npcLine ?: ""
    is OnbPhase.Reply -> p.text
    OnbPhase.Saving -> "收到老板,我把你的画像归拢一下…"
    OnbPhase.Done -> state.script.outro
}
