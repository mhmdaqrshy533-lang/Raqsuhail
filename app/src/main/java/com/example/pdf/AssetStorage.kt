package com.example.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.ExamFontChoice
import com.example.data.ExamStyle
import java.io.File
import java.io.FileOutputStream

object AssetStorage {

    private fun assetsDir(context: Context): File {
        val dir = File(context.filesDir, "raqeem_assets")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun copyUriToInternalFile(
        context: Context,
        uri: Uri,
        prefix: String,
        fallbackExt: String
    ): Result<Pair<String, String>> = runCatching {
        val resolver = context.contentResolver
        val originalName = queryDisplayName(context, uri) ?: "$prefix.$fallbackExt"
        val ext = originalName.substringAfterLast('.', fallbackExt).lowercase()
            .takeIf { it.isNotBlank() && it.length <= 6 } ?: fallbackExt
        val target = File(assetsDir(context), "${prefix}_${System.currentTimeMillis()}.$ext")
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        } ?: error("تعذّر قراءة الملف المحدد")
        target.absolutePath to originalName
    }

    fun deleteFileQuietly(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }

    fun loadBitmap(path: String?, maxDim: Int = 512): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    fun resolveTypeface(context: Context, style: ExamStyle): Typeface {
        return when (style.fontChoice) {
            ExamFontChoice.CUSTOM -> {
                val path = style.customFontPath
                if (!path.isNullOrBlank() && File(path).exists()) {
                    runCatching { Typeface.createFromFile(path) }.getOrNull()
                        ?: ResourcesCompat.getFont(context, R.font.cairo)
                        ?: Typeface.DEFAULT
                } else {
                    ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT
                }
            }
            ExamFontChoice.AMIRI -> ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
            ExamFontChoice.CAIRO -> ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }
}
