package com.cleanmax.core.scanner

import android.os.Environment
import java.io.File

object DefaultRoots {
    fun storageRoot(): File = Environment.getExternalStorageDirectory()

    fun downloads(): File = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

    fun pictures(): File = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
}
