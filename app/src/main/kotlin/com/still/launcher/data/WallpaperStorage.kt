package com.still.launcher.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Stores a locally downsampled copy of the user's chosen wallpaper inside private app storage.
 * Uses ImageDecoder on API 28+ (single-pass, HEIC/WebP/EXIF-aware) with local temp-file fallback
 * so transient Photo Picker and OEM gallery URIs decode reliably with zero storage permissions.
 */
object WallpaperStorage {

    private const val FILE_NAME = "still_custom_wallpaper.jpg"
    private const val TEMP_FILE_NAME = "still_wallpaper_import.tmp"
    private const val MAX_DIMENSION_PX = 1600

    fun wallpaperFile(context: Context): File = File(context.filesDir, FILE_NAME)

    suspend fun saveFromUri(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeScaledBitmap(context, uri)
                ?: error("Could not decode the selected image.")

            val target = wallpaperFile(context)
            val staging = File(context.cacheDir, "still_wallpaper_out.jpg")
            try {
                FileOutputStream(staging).use { out ->
                    if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)) {
                        error("Could not save wallpaper.")
                    }
                }
                if (target.exists()) target.delete()
                if (!staging.renameTo(target)) {
                    staging.copyTo(target, overwrite = true)
                    staging.delete()
                }
            } finally {
                bitmap.recycle()
                if (staging.exists()) staging.delete()
            }
            target.absolutePath
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver

        // Pass 1 (API 28+): Native single-pass ImageDecoder handles Photo Picker URIs, HEIC, AVIF, WebP, and EXIF rotation.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val decoded = runCatching {
                val source = ImageDecoder.createSource(resolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    val longest = max(w, h)
                    if (longest > MAX_DIMENSION_PX && w > 0 && h > 0) {
                        val ratio = MAX_DIMENSION_PX.toFloat() / longest.toFloat()
                        decoder.setTargetSize(
                            (w * ratio).roundToInt().coerceAtLeast(1),
                            (h * ratio).roundToInt().coerceAtLeast(1),
                        )
                    }
                }
            }.getOrNull()
            if (decoded != null) return decoded
        }

        // Pass 2: Copy URI bytes once into local cache via FileDescriptor or InputStream, then decode safely from disk.
        val tempFile = File(context.cacheDir, TEMP_FILE_NAME)
        return try {
            val copied = copyUriToFile(context, uri, tempFile)
            if (!copied || !tempFile.exists() || tempFile.length() <= 0L) {
                return null
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val fromTemp = runCatching {
                    val source = ImageDecoder.createSource(tempFile)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val w = info.size.width
                        val h = info.size.height
                        val longest = max(w, h)
                        if (longest > MAX_DIMENSION_PX && w > 0 && h > 0) {
                            val ratio = MAX_DIMENSION_PX.toFloat() / longest.toFloat()
                            decoder.setTargetSize(
                                (w * ratio).roundToInt().coerceAtLeast(1),
                                (h * ratio).roundToInt().coerceAtLeast(1),
                            )
                        }
                    }
                }.getOrNull()
                if (fromTemp != null) return fromTemp
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tempFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION_PX)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(tempFile.absolutePath, decodeOptions)
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    private fun copyUriToFile(context: Context, uri: Uri, destination: File): Boolean {
        val resolver = context.contentResolver
        val viaStream = runCatching {
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destination).use { output ->
                    input.copyTo(output)
                }
                true
            } ?: false
        }.getOrDefault(false)
        if (viaStream) return true

        return runCatching {
            resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                FileInputStream(pfd.fileDescriptor).use { input ->
                    FileOutputStream(destination).use { output ->
                        input.copyTo(output)
                    }
                }
                true
            } ?: false
        }.getOrDefault(false)
    }

    suspend fun loadBitmap(path: String?): ImageBitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        runCatching {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    suspend fun clear(context: Context) = withContext(Dispatchers.IO) {
        runCatching { wallpaperFile(context).delete() }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        var halfW = width
        var halfH = height
        while (halfW > maxDim || halfH > maxDim) {
            halfW /= 2
            halfH /= 2
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
