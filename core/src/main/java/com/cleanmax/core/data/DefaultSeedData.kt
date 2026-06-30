package com.cleanmax.core.data

import com.cleanmax.core.db.CleanupRuleDao
import com.cleanmax.core.db.ClutterRuleDao
import com.cleanmax.core.db.toEntity
import com.cleanmax.core.model.CleanupRule
import com.cleanmax.core.model.ClutterRule
import com.cleanmax.core.model.RiskLevel

object DefaultSeedData {
    val cleanupRules: List<CleanupRule> = listOf(
        CleanupRule("log-files", "Log files", ".*\\.log$", "Log file khong can giu cho demo", RiskLevel.NORMAL),
        CleanupRule("tmp-files", "Temporary files", ".*\\.(tmp|temp|bak)$", "File tam hoac ban sao cu", RiskLevel.NORMAL),
        CleanupRule("cache-folders", "Cache folders", ".*/cache(/.*)?$", "Thu muc cache co the tao lai", RiskLevel.COMMON),
        CleanupRule("thumbnails", "Thumbnail cache", ".*(\\.thumbnails|thumbs?|thumbnail).*", "Anh thumbnail tao tu media", RiskLevel.NORMAL)
    )

    val clutterRules: List<ClutterRule> = listOf(
        ClutterRule("com.facebook.katana", "Facebook", "Android/data/com.facebook.katana", RiskLevel.COMMON),
        ClutterRule("com.instagram.android", "Instagram", "Android/data/com.instagram.android", RiskLevel.COMMON),
        ClutterRule("com.spotify.music", "Spotify", "Android/data/com.spotify.music", RiskLevel.NORMAL),
        ClutterRule("com.tencent.ig", "PUBG Mobile", "Android/data/com.tencent.ig", RiskLevel.KEEPER),
        ClutterRule("com.zhiliaoapp.musically", "TikTok", "Android/data/com.zhiliaoapp.musically", RiskLevel.COMMON)
    )

    suspend fun seedIfNeeded(cleanupRuleDao: CleanupRuleDao, clutterRuleDao: ClutterRuleDao) {
        if (cleanupRuleDao.count() == 0) {
            cleanupRuleDao.upsertAll(cleanupRules.map { it.toEntity() })
        }
        if (clutterRuleDao.count() == 0) {
            clutterRuleDao.upsertAll(clutterRules.map { it.toEntity() })
        }
    }
}
