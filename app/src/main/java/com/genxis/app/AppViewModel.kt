package com.genxis.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.genxis.app.data.OnbOption
import com.genxis.app.data.OnbQuestion
import com.genxis.app.data.OnboardingScript as ScriptModel
import com.genxis.app.data.ProfileRepository
import com.genxis.app.data.UserProfile
import com.genxis.app.onboarding.ProfileBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 引导流程当前阶段。 */
sealed interface OnbPhase {
    data object Intro : OnbPhase
    data class Asking(val index: Int) : OnbPhase
    data class Reply(val index: Int, val text: String) : OnbPhase
    data object Saving : OnbPhase
    data object Done : OnbPhase
}

data class AppUiState(
    val script: ScriptModel,
    val phase: OnbPhase = OnbPhase.Intro,
    val answers: Map<String, String> = emptyMap(),
    val talking: Boolean = false,
    val showOptions: Boolean = false,
    val tags: List<String> = emptyList()
) {
    val current: OnbQuestion? get() = (phase as? OnbPhase.Asking)?.let { script.questions.getOrNull(it.index) }
    val total: Int get() = script.questions.size
    val progress: Float get() = when (phase) {
        is OnbPhase.Asking -> phase.index / total.toFloat()
        is OnbPhase.Reply -> (phase.index + 1) / total.toFloat()
        OnbPhase.Done -> 1f
        else -> 0f
    }
    val outro: String get() = script.outro
}

/** App 顶层 ViewModel:管脚本、画像仓库、引导流程状态机。 */
class AppViewModel(
    val script: ScriptModel,
    private val repository: ProfileRepository
) : ViewModel() {

    val profile: StateFlow<UserProfile?> =
        repository.profile.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _ui = MutableStateFlow(AppUiState(script = script))
    val ui: StateFlow<AppUiState> = _ui.asStateFlow()

    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute.asStateFlow()

    init {
        viewModelScope.launch {
            _startRoute.value = if (repository.hasProfile()) "home" else "onboarding"
        }
    }

    fun startOnboarding() {
        if (_ui.value.phase !is OnbPhase.Intro) return
        enterQuestion(0)
    }

    private fun enterQuestion(index: Int) {
        if (index >= script.questions.size) {
            finish()
            return
        }
        _ui.value = _ui.value.copy(
            phase = OnbPhase.Asking(index),
            talking = true,
            showOptions = false
        )
        viewModelScope.launch {
            delay(1100)
            _ui.value = _ui.value.copy(talking = false, showOptions = true)
        }
    }

    fun pickOption(q: OnbQuestion, option: OnbOption) {
        if (_ui.value.phase !is OnbPhase.Asking) return
        submitAnswer(q.id, option.value, option.reply)
    }

    fun submitCustom(q: OnbQuestion, text: String) {
        if (_ui.value.phase !is OnbPhase.Asking) return
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val matched = q.options.firstOrNull { it.label == trimmed || it.value == trimmed }
        submitAnswer(q.id, matched?.value ?: trimmed, matched?.reply ?: "收到老板,我记下了。")
    }

    private fun submitAnswer(qId: String, value: String, reply: String?) {
        val idx = (_ui.value.phase as? OnbPhase.Asking)?.index ?: return
        _ui.value = _ui.value.copy(
            answers = _ui.value.answers + (qId to value),
            phase = OnbPhase.Reply(idx, reply ?: "嗯,我懂了。"),
            talking = true,
            showOptions = false
        )
        viewModelScope.launch {
            delay(950)
            enterQuestion(idx + 1)
        }
    }

    private fun finish() {
        val answers = _ui.value.answers
        val tags = ProfileBuilder.buildTags(answers)
        _ui.value = _ui.value.copy(phase = OnbPhase.Saving, talking = true, tags = tags)
        viewModelScope.launch {
            repository.saveProfile(answers, tags)
            _ui.value = _ui.value.copy(phase = OnbPhase.Done, talking = false)
        }
    }
}
