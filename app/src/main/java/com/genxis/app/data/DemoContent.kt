package com.genxis.app.data

/** 创业资源/行动节点。kind: "todo"=待办行动(蓝),"external"=外部资源(黄)。 */
data class Resource(
    val id: String,
    val kind: String,            // "todo" | "external"
    val icon: String,
    val title: String,
    val short: String,
    val desc: String,
    val reason: String? = null,
    val profile: String? = null,
    val related: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val action: String
)

/** AI 助手 agent。 */
data class Agent(
    val id: String,
    val name: String,
    val title: String,
    val mark: String,
    val opening: String,
    val advice: String,
    val quest: String
)

/** 旅程任务。 */
data class Quest(
    val title: String,
    val type: String,            // 主线任务/支线任务/隐藏任务
    val status: String,         // active/locked/done
    val exp: Int
)

/** demo 内容(从原 HTML funderboost-demo-static.html 移植)。 */
object DemoContent {

    val agents = listOf(
        Agent("p9", "P9管理者-有招", "阶段策略与资源排序", "P9",
            "你现在不是缺点子,是缺一个能被验证的最小闭环。",
            "今天先不要扩功能,也不要急着找投资人。最该做的是把目标用户访谈补到 10 个,并沉淀可验证假设。",
            "完成 10 位目标用户访谈"),
        Agent("aqiang", "员工A-阿强", "今日行动陪跑", "A",
            "老板别想太远,今天先把能发出去的东西发出去。",
            "今天只做三件事:写一段 80 字访谈邀约、发给 5 个目标用户、把回复记录到表里。",
            "发出 5 条访谈邀约"),
        Agent("pmo", "PMO-无情的督工", "Deadline 与进度压力", "PM",
            "你已经连续两天在优化想法,这在项目管理里叫风险。",
            "本周目标是 5 个推进动作,目前完成 3 个。今晚前请补一个候补名单 Landing Page。",
            "发布候补名单 Landing Page")
    )

    val resources = listOf(
        Resource("interview", "todo", "🎙", "采访 10 位目标用户", "用户访谈",
            "围绕真实行为做 15 分钟访谈,不介绍产品,只记录问题和场景。",
            "项目还缺真实用户证据,访谈比继续打磨功能更能降低方向风险。",
            action = "加入今日任务", tags = listOf("下一步行动", "需求验证")),
        Resource("landing", "todo", "🧪", "发布候补名单 Landing Page", "落地页",
            "用一句话价值主张、三条痛点和一个登记按钮验证早期兴趣。",
            "它能把大家说感兴趣变成可追踪的登记行为。",
            action = "加入主线任务", tags = listOf("MVP", "可量化")),
        Resource("cofounder", "todo", "🤝", "寻找一位周末技术搭子", "技术搭子",
            "先用 7 天试协作验证节奏、质量和沟通方式。",
            "你有明确工具方向,但需要一个可控的小技术验证。",
            action = "发起试协作", tags = listOf("人脉", "试协作")),
        Resource("yc", "todo", "🎓", "YC Startup School 方法论", "YC 课程",
            "校准早期创业节奏:访谈、MVP、增长、融资各阶段该做什么。",
            "你需要一套外部标准判断自己是不是在做无效忙碌。",
            action = "加入资源库", tags = listOf("方法论", "免费资源")),
        Resource("bar", "external", "🍸", "热门地段酒吧转让中!", "酒吧转让",
            "线下经营资源位,适合观察场地、人流和现金流。",
            profile = "我在市中心经营一家小酒吧,位置和装修都已经跑通。现在因为个人精力原因准备转让,希望接手的人懂运营。",
            action = "查看 Profile", tags = listOf("场地资源", "线下商业")),
        Resource("skater", "external", "🛹", "10年专业滑手准备做教练", "滑手教练",
            "个人技能商业化资源位,适合观察个人 IP、教学和社群。",
            profile = "我滑板 10 年,带过新人,也参加过专业比赛。现在想把经验做成周末私教和小班课。",
            action = "查看 Profile", tags = listOf("个人 IP", "技能变现")),
        Resource("chivas", "external", "🥃", "出手一批正版查特黄", "查特黄",
            "库存资源位,适合观察闲置库存、渠道和小额撮合。",
            profile = "手里有一批正版查特黄,来源清楚,适合懂酒水渠道的人来看,也可以聊长期供货合作。",
            action = "查看 Profile", tags = listOf("库存", "酒水渠道")),
        Resource("t8", "external", "💻", "阿里T8程序员在线接单", "T8接单",
            "技术服务资源位,可帮助非技术创业者判断 MVP 范围。",
            profile = "我在大厂做过多年后端和 AI 工程,擅长把模糊需求拆成可交付的 MVP。",
            related = listOf("landing", "cofounder"),
            action = "发起技术咨询", tags = listOf("技术评估", "MVP")),
        Resource("ai-team", "external", "🤕", "热门AI native项目招队友", "AI队友",
            "早期 AI 项目招募资源位,适合找试协作和理解分工。",
            profile = "我们在做一个 AI native 工具项目,已有早期反馈。需要前端、增长和产品共创伙伴。",
            related = listOf("cofounder"),
            action = "发起试协作", tags = listOf("AI native", "招队友")),
        Resource("student", "external", "🎓", "五道口大学生热情求职", "大学生求职",
            "年轻人才资源位,可作为访谈对象、实习协作者或校园渠道。",
            profile = "我是五道口附近高校学生,正在找产品、运营、AI 工具相关机会,也可以帮忙触达校园用户。",
            related = listOf("interview"),
            action = "邀请访谈", tags = listOf("校园用户", "访谈对象")),
        Resource("yc-event", "external", "📅", "YC startup school 8月活动", "YC 8月",
            "创业方法论和同行交流活动资源位。",
            profile = "8 月活动围绕早期创业者如何做用户访谈、MVP 和增长验证展开。",
            related = listOf("yc"),
            action = "收藏活动", tags = listOf("活动", "方法论"))
    )

    val quests = listOf(
        Quest("完成 10 位目标用户访谈", "主线任务", "active", 100),
        Quest("发出 5 条访谈邀约", "支线任务", "active", 60),
        Quest("发布候补名单 Landing Page", "主线任务", "locked", 200),
        Quest("完成一次 7 天技术试协作", "隐藏任务", "locked", 120),
        Quest("看完 YC Startup School 早期课程", "支线任务", "done", 40)
    )

    fun resource(id: String): Resource? = resources.firstOrNull { it.id == id }
}
