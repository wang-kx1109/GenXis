package com.genxis.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 一道引导对话题。 */
@Serializable
data class OnbQuestion(
    val id: String,
    @SerialName("npcLine") val npcLine: String,
    val prompt: String,
    @SerialName("allowFreeText") val allowFreeText: Boolean = true,
    val options: List<OnbOption>
)

/** 题目下的一个选项。reply 是 NPC 选中后说的一句短反馈。 */
@Serializable
data class OnbOption(
    val label: String,
    val value: String,
    val reply: String? = null
)

/** 引导脚本整体(intro + 7 题 + outro)。资源化于 assets/onboarding_script.json。 */
@Serializable
data class OnboardingScript(
    val intro: String,
    val questions: List<OnbQuestion>,
    val outro: String
)

/**
 * 用户画像。answers 是"归一化值"(选项 value 或自定义文本),tags 是给用户看的身份标签。
 * 以 JSON 整体存进 Room,后续 agent 记忆直接复用。
 */
@Serializable
data class UserProfile(
    val userId: String,
    val answers: Map<String, String>,
    val tags: List<String>,
    val createdAt: Long,
    val updatedAt: Long
)
