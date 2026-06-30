package com.cleanmax.core.data

import com.cleanmax.core.db.OperationLogDao
import com.cleanmax.core.db.toEntity
import com.cleanmax.core.model.OperationLog
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OperationLogger(
    private val dao: OperationLogDao
) {
    fun observeRecent(limit: Int = 20): Flow<List<OperationLog>> =
        dao.observeRecent(limit).map { logs -> logs.map { it.toDomain() } }

    suspend fun recent(limit: Int = 20): List<OperationLog> =
        dao.recent(limit).map { it.toDomain() }

    suspend fun log(
        type: OperationType,
        status: OperationStatus,
        message: String,
        affectedItems: Int,
        affectedBytes: Long,
        createdAt: Long = System.currentTimeMillis()
    ) {
        dao.insert(
            OperationLog(
                type = type,
                status = status,
                message = message,
                affectedItems = affectedItems,
                affectedBytes = affectedBytes,
                createdAt = createdAt
            ).toEntity()
        )
    }
}
