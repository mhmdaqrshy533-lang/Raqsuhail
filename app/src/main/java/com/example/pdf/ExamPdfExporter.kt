package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.ExamDocument
import com.example.data.ExamModelType
import com.example.data.PdfQualityMode
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object ExamPdfExporter {

    /**
     * Writes a color-locked compressed A4 PDF using the selected quality mode (light/balanced/sharp).
     */
    fun writePdfToStream(
        context: Context,
        document: ExamDocument,
        model: ExamModelType,
        quality: PdfQualityMode,
        showAnswerKey: Boolean,
        outputStream: OutputStream
    ): Result<Int> = runCatching {
        val (variant, slices) = ExamPageRenderer.buildPagesFor(document, model)
        val pdf = PdfDocument()
        try {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = variant.themeId.primaryHex.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 1.0f
            }

            slices.forEachIndexed { idx, slice ->
                val pageInfo = PdfDocument.PageInfo.Builder(
                    ExamPageRenderer.A4_WIDTH_PT.toInt(),
                    ExamPageRenderer.A4_HEIGHT_PT.toInt(),
                    idx + 1
                ).create()
                val page = pdf.startPage(pageInfo)

                val rendered = ExamPageRenderer.renderExamPageToBitmap(
                    context = context,
                    document = document,
                    variant = variant,
                    slice = slice,
                    scaleFactor = quality.scaleFactor,
                    showAnswerKey = showAnswerKey
                )
                // Re-encode via JPEG for compact, color-locked PDF output matching quality tier
                val baos = ByteArrayOutputStream()
                rendered.compress(Bitmap.CompressFormat.JPEG, quality.jpegQuality, baos)
                rendered.recycle()

                val bytes = baos.toByteArray()
                val compressed = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                if (compressed != null) {
                    page.canvas.drawBitmap(
                        compressed,
                        null,
                        RectF(0f, 0f, ExamPageRenderer.A4_WIDTH_PT, ExamPageRenderer.A4_HEIGHT_PT),
                        null
                    )
                    compressed.recycle()
                }
                page.canvas.drawRect(
                    4f, 4f,
                    ExamPageRenderer.A4_WIDTH_PT - 4f,
                    ExamPageRenderer.A4_HEIGHT_PT - 4f,
                    borderPaint
                )
                pdf.finishPage(page)
            }
            pdf.writeTo(outputStream)
            outputStream.flush()
            slices.size
        } finally {
            pdf.close()
        }
    }

    /**
     * Generates a PDF in app cache and opens the Android share sheet.
     */
    fun sharePdf(
        context: Context,
        document: ExamDocument,
        model: ExamModelType,
        quality: PdfQualityMode,
        showAnswerKey: Boolean
    ): Result<File> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val suffix = if (showAnswerKey) "AnswerKey" else "Exam"
        val fileName = "Raqeem_${suffix}_Model_${model.name.last()}.pdf"
        val file = File(dir, fileName)
        FileOutputStream(file).use { fos ->
            writePdfToStream(context, document, model, quality, showAnswerKey, fos).getOrThrow()
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, document.metadata.examTitle)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة ملف PDF"))
        file
    }

    /**
     * Launches native Android PrintManager with exact A4 portrait vector rendering.
     */
    fun printExam(
        context: Context,
        document: ExamDocument,
        model: ExamModelType,
        showAnswerKey: Boolean
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = if (showAnswerKey) {
            "إجابة ${document.metadata.subject} - ${model.labelAr}"
        } else {
            "امتحان ${document.metadata.subject} - ${model.labelAr}"
        }

        val (variant, slices) = ExamPageRenderer.buildPagesFor(document, model)

        val adapter = object : PrintDocumentAdapter() {
            private var pdfDocument: PdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(slices.size)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                if (destination == null) {
                    callback?.onWriteFailed("تعذّر فتح وجهة الطباعة")
                    return
                }
                val doc = PdfDocument()
                pdfDocument = doc
                try {
                    slices.forEachIndexed { idx, slice ->
                        if (cancellationSignal?.isCanceled == true) {
                            callback?.onWriteCancelled()
                            return
                        }
                        val info = PdfDocument.PageInfo.Builder(
                            ExamPageRenderer.A4_WIDTH_PT.toInt(),
                            ExamPageRenderer.A4_HEIGHT_PT.toInt(),
                            idx + 1
                        ).create()
                        val page = doc.startPage(info)
                        ExamPageRenderer.drawExamPage(
                            context = context,
                            canvas = page.canvas,
                            document = document,
                            variant = variant,
                            slice = slice,
                            showAnswerKey = showAnswerKey
                        )
                        doc.finishPage(page)
                    }
                    FileOutputStream(destination.fileDescriptor).use { fos ->
                        doc.writeTo(fos)
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message ?: "خطأ في الطباعة")
                } finally {
                    doc.close()
                    pdfDocument = null
                }
            }
        }

        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        printManager.print(jobName, adapter, attrs)
    }
}
