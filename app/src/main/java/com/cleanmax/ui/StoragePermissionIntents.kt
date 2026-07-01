package com.cleanmax.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

fun openAllFilesAccessSettings(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        return false
    }

    val appIntent = Intent(
        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
        Uri.parse("package:${context.packageName}")
    )
    val fallbackIntent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)

    return runCatching {
        context.startActivity(appIntent)
        true
    }.getOrElse {
        runCatching {
            context.startActivity(fallbackIntent)
            true
        }.getOrDefault(false)
    }
}
