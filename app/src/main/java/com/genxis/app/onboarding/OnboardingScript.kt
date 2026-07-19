package com.genxis.app.onboarding

import android.content.Context
import com.genxis.app.data.OnboardingScript

/** 从 assets 读引导脚本。 */
object OnboardingScript {
    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    fun load(context: Context): OnboardingScript {
        val raw = context.assets.open("onboarding_script.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(OnboardingScript.serializer(), raw)
    }
}
