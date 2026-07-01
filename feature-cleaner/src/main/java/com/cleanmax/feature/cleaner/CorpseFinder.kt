package com.cleanmax.feature.cleaner

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.db.ClutterRuleDao
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.model.RiskLevel
import com.cleanmax.core.model.ScanCategory
import com.cleanmax.core.model.ScanItem
import com.cleanmax.core.model.StorageScope
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CorpseFinder(
    private val context: Context,
    private val clutterRuleDao: ClutterRuleDao,
    private val operationLogger: OperationLogger
) {
    suspend fun scan(storageRootPath: String): List<ScanItem> = scan(StorageScope.FullDevice(storageRootPath))

    suspend fun scan(scope: StorageScope): List<ScanItem> = withContext(Dispatchers.IO) {
        val storageRootPath = scopeRootPath(scope) ?: return@withContext unsupportedScope()
        val installedPackages = installedPackages()
        val rulesByPackage = clutterRuleDao.all().associateBy { it.packageName }
        val candidateRoots = listOf(
            File(storageRootPath, "Android/data"),
            File(storageRootPath, "Android/media")
        )
        val corpses = candidateRoots
            .flatMap { root -> root.listFiles().orEmpty().asList() }
            .filter { it.isDirectory && it.name.contains('.') && it.name !in installedPackages }
            .map { dir ->
                val rule = rulesByPackage[dir.name]
                ScanItem(
                    id = dir.absolutePath,
                    name = dir.name,
                    path = dir.absolutePath,
                    sizeBytes = directorySize(dir),
                    isDirectory = true,
                    category = ScanCategory.CORPSE,
                    reason = rule?.let { "Du lieu con sot cua ${it.label}" } ?: "Thu muc package khong con app cai dat",
                    riskLevel = rule?.toDomain()?.riskLevel ?: RiskLevel.COMMON,
                    lastModified = dir.lastModified()
                )
            }
            .sortedByDescending { it.sizeBytes }

        operationLogger.log(
            type = OperationType.CORPSE_SCAN,
            status = OperationStatus.SUCCESS,
            message = "Da tim thay ${corpses.size} thu muc corpse",
            affectedItems = corpses.size,
            affectedBytes = corpses.sumOf { it.sizeBytes }
        )
        corpses
    }

    @Suppress("DEPRECATION")
    private fun installedPackages(): Set<String> {
        val packageManager = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
        } else {
            packageManager.getInstalledPackages(0)
        }.map { it.packageName }.toSet()
    }

    private fun directorySize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { directorySize(it) } ?: 0L
    }

    private suspend fun unsupportedScope(): List<ScanItem> {
        operationLogger.log(
            type = OperationType.CORPSE_SCAN,
            status = OperationStatus.FAILED,
            message = "Android/data bi gioi han voi scope hien tai",
            affectedItems = 0,
            affectedBytes = 0L
        )
        return emptyList()
    }

    private fun scopeRootPath(scope: StorageScope): String? =
        when (scope) {
            is StorageScope.FullDevice -> scope.rootPath
            is StorageScope.LimitedMedia -> scope.rootPath
            is StorageScope.SafTree -> null
        }
}
