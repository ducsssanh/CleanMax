package com.cleanmax.core.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OperationLogDao {
    @Insert
    suspend fun insert(entity: OperationLogEntity): Long

    @Query("SELECT * FROM operation_logs ORDER BY createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 20): Flow<List<OperationLogEntity>>

    @Query("SELECT * FROM operation_logs ORDER BY createdAt DESC LIMIT :limit")
    suspend fun recent(limit: Int = 20): List<OperationLogEntity>

    @Query("DELETE FROM operation_logs")
    suspend fun clear()
}

@Dao
interface CleanupRuleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rules: List<CleanupRuleEntity>)

    @Query("SELECT * FROM cleanup_rules ORDER BY name")
    suspend fun all(): List<CleanupRuleEntity>

    @Query("SELECT COUNT(*) FROM cleanup_rules")
    suspend fun count(): Int
}

@Dao
interface ClutterRuleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rules: List<ClutterRuleEntity>)

    @Query("SELECT * FROM clutter_rules ORDER BY label")
    suspend fun all(): List<ClutterRuleEntity>

    @Query("SELECT * FROM clutter_rules WHERE packageName = :packageName LIMIT 1")
    suspend fun find(packageName: String): ClutterRuleEntity?

    @Query("SELECT COUNT(*) FROM clutter_rules")
    suspend fun count(): Int
}

@Dao
interface ScheduleConfigDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ScheduleConfigEntity)

    @Query("SELECT * FROM schedule_config WHERE id = 1")
    fun observe(): Flow<ScheduleConfigEntity?>

    @Query("SELECT * FROM schedule_config WHERE id = 1")
    suspend fun get(): ScheduleConfigEntity?
}
