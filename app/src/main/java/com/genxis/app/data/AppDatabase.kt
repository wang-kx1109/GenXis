package com.genxis.app.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** 本地账号画像(整体 JSON)。 */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val json: String,
    val createdAt: Long,
    val updatedAt: Long
)

/** 给后期 agent 记忆用的通用 KV。本期只占位。 */
@Entity(tableName = "memory_kv")
data class MemoryKvEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long
)

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile LIMIT 1")
    suspend fun getProfile(): UserProfileEntity?

    @Upsert
    suspend fun upsertProfile(entity: UserProfileEntity)

    @Upsert
    suspend fun upsertMemory(entity: MemoryKvEntity)
}

@Database(
    entities = [UserProfileEntity::class, MemoryKvEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: android.content.Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "genxis.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
