package com.cleanmax.feature.devtools

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Environment
import com.cleanmax.core.devtools.DemoDataSeeder
import com.cleanmax.core.devtools.SeedResult
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FileDemoDataSeeder : DemoDataSeeder {
    override suspend fun seed(): SeedResult = withContext(Dispatchers.IO) {
        val root = demoRoot()
        root.deleteRecursively()
        val dirs = listOf(
            "Logs",
            "Temp",
            "Duplicates",
            "AppA/cache",
            "AppB/.thumbnails",
            "thumbnail-cache",
            "EmptyFolder",
            "Large",
            "Pictures"
        )
        dirs.forEach { File(root, it).mkdirs() }

        writeText(File(root, "Logs/app-debug.log"), "CleanMax demo log")
        writeText(File(root, "Temp/session.tmp"), "temporary payload")
        writeText(File(root, "Temp/old.temp"), "old temp payload")
        writeText(File(root, "Temp/config.bak"), "backup payload")
        writeBytes(File(root, "AppA/cache/blob-cache.bin"), 512 * 1024)
        writeBytes(File(root, "AppB/.thumbnails/thumb-001.bin"), 128 * 1024)
        writeBytes(File(root, "thumbnail-cache/thumb-002.bin"), 128 * 1024)
        writeBytes(File(root, "Large/video-cache.tmp"), 2 * 1024 * 1024)

        val duplicate = File(root, "Duplicates/report-a.txt")
        writeText(duplicate, "same duplicate content for CleanMax")
        duplicate.copyTo(File(root, "Duplicates/report-b-copy.txt"), overwrite = true)
        duplicate.copyTo(File(root, "Duplicates/report-c-copy.txt"), overwrite = true)

        writeDemoImage(File(root, "Pictures/cleanmax-large.jpg"), Bitmap.CompressFormat.JPEG)
        writeDemoImage(File(root, "Pictures/cleanmax-large.png"), Bitmap.CompressFormat.PNG)

        SeedResult(affectedItems = root.walkTopDown().count(), message = "Demo data is ready")
    }

    override suspend fun clear(): SeedResult = withContext(Dispatchers.IO) {
        val root = demoRoot()
        val count = if (root.exists()) root.walkTopDown().count() else 0
        root.deleteRecursively()
        SeedResult(affectedItems = count, message = "Demo data cleared")
    }

    private fun demoRoot(): File =
        File(Environment.getExternalStorageDirectory(), "CleanMaxDump")

    private fun writeText(file: File, value: String) {
        file.parentFile?.mkdirs()
        file.writeText(value)
    }

    private fun writeBytes(file: File, size: Int) {
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { output ->
            val buffer = ByteArray(8192)
            var remaining = size
            while (remaining > 0) {
                val next = minOf(buffer.size, remaining)
                output.write(buffer, 0, next)
                remaining -= next
            }
        }
    }

    private fun writeDemoImage(file: File, format: Bitmap.CompressFormat) {
        file.parentFile?.mkdirs()
        val bitmap = Bitmap.createBitmap(1600, 1000, Bitmap.Config.ARGB_8888)
        for (x in 0 until bitmap.width) {
            for (y in 0 until bitmap.height) {
                val color = Color.rgb((x * 13) % 255, (y * 17) % 255, ((x + y) * 7) % 255)
                bitmap.setPixel(x, y, color)
            }
        }
        FileOutputStream(file).use { output ->
            bitmap.compress(format, 88, output)
        }
        bitmap.recycle()
    }
}
