package com.cleanmax.core.data

import com.cleanmax.core.db.CleanupRuleDao
import com.cleanmax.core.db.toEntity
import com.cleanmax.core.model.CleanupRule
import com.cleanmax.core.model.RiskLevel

object DefaultSeedData {
    val cleanupRules: List<CleanupRule> = listOf(
        CleanupRule("log-files", "Log files", ".*\\.log$", "Log file khong can giu cho demo", RiskLevel.NORMAL),
        CleanupRule("tmp-files", "Temporary files", ".*\\.(tmp|temp|bak)$", "File tam hoac ban sao cu", RiskLevel.NORMAL),
        CleanupRule("cache-folders", "Cache folders", ".*/cache(/.*)?$", "Thu muc cache co the tao lai", RiskLevel.COMMON),
        CleanupRule("thumbnails", "Thumbnail cache", ".*(\\.thumbnails|thumbs?|thumbnail).*", "Anh thumbnail tao tu media", RiskLevel.NORMAL)
    )

    suspend fun seedIfNeeded(cleanupRuleDao: CleanupRuleDao) {
        if (cleanupRuleDao.count() == 0) {
            cleanupRuleDao.upsertAll(cleanupRules.map { it.toEntity() })
        }
    }
}
