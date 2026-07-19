package com.genxis.app.onboarding

/**
 * 把问卷答案归一化成给用户看的"创业者身份标签"。
 * 逻辑沿用 HTML demo 的 tag 生成规则,并补齐新增的 3 个维度。
 */
object ProfileBuilder {

    fun buildTags(answers: Map<String, String>): List<String> = buildList {
        answers["stage"]?.let {
            add(if (it == "验证需求") "需求验证期" else "${it}阶段")
        }
        answers["skill"]?.let { add("${it}型发起人") }
        answers["time"]?.let {
            add(
                when {
                    it.contains("3-8") -> "轻量推进"
                    it.contains("8-20") -> "中量推进"
                    it.contains("20") -> "全情投入"
                    else -> "碎片推进"
                }
            )
        }
        answers["need"]?.let { add("${it}优先") }
        answers["industry"]?.let { add("${it}领域") }
        answers["team"]?.let {
            add(
                when (it) {
                    "一个人" -> "单人作战"
                    "2-3 人" -> "小队协作"
                    "小团队" -> "团队已成型"
                    "已有公司" -> "公司化运营"
                    else -> it
                }
            )
        }
        answers["goal3m"]?.let { add("目标·$it") }
    }.filter { it.isNotBlank() }
}
