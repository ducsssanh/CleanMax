package com.cleanmax.feature.squeezer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.model.StorageScope
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImageSqueezer(
    private val context: Context,
    private val operationLogger: OperationLogger
) {
    suspend fun findImages(rootPath: String): List<File> = findImages(StorageScope.FullDevice(rootPath))

    suspend fun findImages(scope: StorageScope): List<File> = withContext(Dispatchers.IO) {
        when (scope) {
            is StorageScope.FullDevice -> findImagesInRoot(scope.rootPath)
            is StorageScope.LimitedMedia -> findImagesFromMediaStore().ifEmpty { findImagesInRoot(scope.rootPath) }
            is StorageScope.SafTree -> emptyList()
        }
    }

    private fun findImagesInRoot(rootPath: String): List<File> {
        val root = File(rootPath)
        if (!root.exists()) return emptyList()
        return root.walkTopDown()
            .filter { it.isFile && it.extension.lowercase() in SUPPORTED_EXTENSIONS }
            .sortedByDescending { it.length() }
            .take(200)
            .toList()
    }

    @Suppress("DEPRECATION")
    private fun findImagesFromMediaStore(): List<File> {
        val projection = arrayOf(
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.SIZE
        )
        return runCatching {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.SIZE} DESC"
            )?.use { cursor ->
                val dataIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                val files = mutableListOf<File>()
                while (cursor.moveToNext() && files.size < 200) {
                    val path = cursor.getString(dataIndex)
                    if (!path.isNullOrBlank()) {
                        val file = File(path)
                        if (file.isFile && file.extension.lowercase() in SUPPORTED_EXTENSIONS) {
                            files += file
                        }
                    }
                }
                files
            }.orEmpty()
        }.getOrDefault(emptyList())
    }

    suspend fun squeeze(files: List<File>, quality: Int): List<SqueezeResult> = withContext(Dispatchers.IO) {
        val clampedQuality = quality.coerceIn(35, 95)
        val results = files.map { file -> squeezeOne(file, clampedQuality) }
        operationLogger.log(
            type = OperationType.SQUEEZE,
            status = if (results.all { it.replaced }) OperationStatus.SUCCESS else OperationStatus.PARTIAL,
            message = "Da nen ${results.count { it.replaced }}/${results.size} anh",
            affectedItems = results.count { it.replaced },
            affectedBytes = results.sumOf { it.savedBytes }
        )
        results
    }

    private fun squeezeOne(file: File, quality: Int): SqueezeResult {
        if (!file.exists() || file.length() == 0L) {
            return SqueezeResult(file.absolutePath, 0L, 0L, false, "File khong ton tai")
        }
        val originalBytes = file.length()
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(file.absolutePath, options)
        val sampleSize = calculateInSampleSize(options.outWidth, options.outHeight)
        val bitmap = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        ) ?: return SqueezeResult(file.absolutePath, originalBytes, originalBytes, false, "Khong doc duoc anh")

        val temp = File(file.parentFile, "${file.name}.cleanmax.tmp")
        val format = if (file.extension.lowercase() == "png") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        FileOutputStream(temp).use { output ->
            bitmap.compress(format, quality, output)
        }
        bitmap.recycle()

        if (file.extension.lowercase() in setOf("jpg", "jpeg")) {
            copyExif(file, temp)
        }

        return if (temp.length() in 1 until originalBytes) {
            val replaced = runCatching {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }.isSuccess
            if (replaced) {
                SqueezeResult(file.absolutePath, originalBytes, file.length(), true, "Da thay bang anh nho hon")
            } else {
                temp.delete()
                SqueezeResult(file.absolutePath, originalBytes, originalBytes, false, "Khong the thay the file goc")
            }
        } else {
            temp.delete()
            SqueezeResult(file.absolutePath, originalBytes, originalBytes, false, "Anh nen khong nho hon ban goc")
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int): Int {
        var sample = 1
        var w = width
        var h = height
        while (w / sample > MAX_DIMENSION || h / sample > MAX_DIMENSION) {
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    private fun copyExif(source: File, target: File) {
        runCatching {
            val sourceExif = ExifInterface(source.absolutePath)
            val targetExif = ExifInterface(target.absolutePath)
            EXIF_TAGS.forEach { tag ->
                sourceExif.getAttribute(tag)?.let { value -> targetExif.setAttribute(tag, value) }
            }
            targetExif.saveAttributes()
        }
    }

    companion object {
        private const val MAX_DIMENSION = 4096
        private val SUPPORTED_EXTENSIONS = setOf("jpg", "jpeg", "png")
        private val EXIF_TAGS = listOf(
            ExifInterface.TAG_DATETIME,
            ExifInterface.TAG_DATETIME_ORIGINAL,
            ExifInterface.TAG_MAKE,
            ExifInterface.TAG_MODEL,
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.TAG_GPS_LATITUDE,
            ExifInterface.TAG_GPS_LATITUDE_REF,
            ExifInterface.TAG_GPS_LONGITUDE,
            ExifInterface.TAG_GPS_LONGITUDE_REF
        )
    }
}
