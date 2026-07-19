package com.genxis.app.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.UUID

/**
 * 用户画像本地仓储。本期 = 本机账号(UUID),数据存 Room。
 * 后期接 Supabase 时把实现换成远程,接口不变。
 */
class ProfileRepository(private val context: Context) {

    private val dao = AppDatabase.get(context).profileDao()
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    val profile: Flow<UserProfile?> = dao.observeProfile().map { it?.toProfile(json) }

    suspend fun hasProfile(): Boolean = dao.getProfile() != null

    /** 首次保存画像(含归一化标签)。userId 本机生成。 */
    suspend fun saveProfile(answers: Map<String, String>, tags: List<String>) {
        val now = System.currentTimeMillis()
        val userId = UUID.randomUUID().toString()
        val profile = UserProfile(
            userId = userId,
            answers = answers,
            tags = tags,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertProfile(
            UserProfileEntity(
                userId = userId,
                json = json.encodeToString(UserProfile.serializer(), profile),
                createdAt = now,
                updatedAt = now
            )
        )
        // 顺带给 agent 记忆埋一个占位入口
        dao.upsertMemory(MemoryKvEntity(key = "portrait_summary", value = tags.joinToString("·"), updatedAt = now))
    }
}

private fun UserProfileEntity.toProfile(parser: Json): UserProfile =
    parser.decodeFromString(UserProfile.serializer(), json)
