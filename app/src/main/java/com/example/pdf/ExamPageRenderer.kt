package com.example.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.example.data.ARABIC_OPTION_LETTERS
import com.example.data.ExamDocument
import com.example.data.ExamModelType
import com.example.data.ExamPageSlice
import com.example.data.ExamQuestion
import com.example.data.ExamThemeId
import com.example.data.ModelGenerator
import com.example.data.QuestionKind
import com.example.data.RenderedExamVariant
import com.example.data.arabicQuestionOrdinal
import com.example.data.formatMarksAr

/**
 * High-precision native Android Canvas renderer producing exact A4 portrait exam pages
 * (595 x 842 pt base coordinate system) with full Arabic RTL shaping, theme styling,
 * watermarks, school logo, rotated edge signature, and dynamic Answer Key mode.
 */
object ExamPageRenderer {
    const val A4_WIDTH_PT = 595f
    const val A4_HEIGHT_PT = 842f

    fun renderExamPageToBitmap(
        context: Context,
        document: ExamDocument,
        variant: RenderedExamVariant,
        slice: ExamPageSlice,
        scaleFactor: Float,
        showAnswerKey: Boolean = false
    ): Bitmap {
        val w = (A4_WIDTH_PT * scaleFactor).toInt().coerceAtLeast(595)
        val h = (A4_HEIGHT_PT * scaleFactor).toInt().coerceAtLeast(842)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(scaleFactor, scaleFactor)
        drawExamPage(context, canvas, document, variant, slice, showAnswerKey)
        return bitmap
    }

    fun drawExamPage(
        context: Context,
        canvas: Canvas,
        document: ExamDocument,
        variant: RenderedExamVariant,
        slice: ExamPageSlice,
        showAnswerKey: Boolean = false
    ) {
        val theme = variant.themeId
        val meta = document.metadata
        val style = document.style
        val typeface = AssetStorage.resolveTypeface(context, style)
        val boldTypeface = Typeface.create(typeface, Typeface.BOLD)
        val fontScale = style.fontSizeScale.coerceIn(0.8f, 1.3f)

        val primary = theme.primaryHex.toInt()
        val secondary = theme.secondaryHex.toInt()
        val accent = theme.accentHex.toInt()
        val bgLight = theme.bgLightHex.toInt()
        val pageBg = theme.pageBgHex.toInt()
        val qHeaderBg = theme.qHeaderBgHex.toInt()
        val qHeaderText = theme.qHeaderTextHex.toInt()
        val qBorder = theme.qBorderHex.toInt()

        val marginPt = (style.pageMarginMm * 2.8346f).coerceIn(22f, 56f)
        val left = marginPt + if (meta.showEdgeSignature) 8f else 0f
        val right = A4_WIDTH_PT - marginPt
        val contentWidth = right - left
        val topPadding = 22f
        val bottomPadding = 20f

        // Background
        canvas.drawColor(pageBg)

        // Subtle outer color-locked frame border matching jsPDF lock
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            this.style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }
        canvas.drawRect(6f, 6f, A4_WIDTH_PT - 6f, A4_HEIGHT_PT - 6f, framePaint)

        // Watermark (center, translucent grayscale)
        if (style.showWatermark && !style.watermarkPath.isNullOrBlank()) {
            val wmBitmap = AssetStorage.loadBitmap(style.watermarkPath, 520)
            if (wmBitmap != null) {
                val cm = ColorMatrix().apply { setSaturation(0f) }
                val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    alpha = (style.watermarkOpacity.coerceIn(0.04f, 0.35f) * 255).toInt()
                    colorFilter = ColorMatrixColorFilter(cm)
                }
                val boxSize = 240f
                val ratio = wmBitmap.width.toFloat() / wmBitmap.height.coerceAtLeast(1)
                val dstW = if (ratio >= 1f) boxSize else boxSize * ratio
                val dstH = if (ratio >= 1f) boxSize / ratio else boxSize
                val cx = A4_WIDTH_PT / 2f
                val cy = A4_HEIGHT_PT / 2f
                canvas.drawBitmap(
                    wmBitmap,
                    null,
                    RectF(cx - dstW / 2f, cy - dstH / 2f, cx + dstW / 2f, cy + dstH / 2f),
                    wmPaint
                )
            }
        }

        // Rotated left edge signature
        if (meta.showEdgeSignature && meta.edgeSignature.isNotBlank()) {
            canvas.save()
            val edgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(72, 15, 23, 42)
                textSize = 9.5f
                this.typeface = boldTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.translate(18f, A4_HEIGHT_PT / 2f)
            canvas.rotate(-90f)
            canvas.drawText(meta.edgeSignature, 0f, 3f, edgePaint)
            canvas.restore()
        }

        var y = topPadding

        // HEADER SECTION (Page 1 only)
        if (slice.isFirstPage) {
            val logoColW = 90f
            val sideW = (contentWidth - logoColW) / 2f
            val rightText = buildString {
                appendLine(meta.country)
                appendLine(meta.ministry)
                appendLine(meta.governorate)
                append(meta.directorate)
            }
            val leftText = buildString {
                appendLine(meta.schoolName)
                appendLine(meta.controlCommittee)
                appendLine("العام الدراسي: ${meta.academicYear}")
                append(if (showAnswerKey) "مفتاح الإجابة - النموذج: (${variant.model.shortLetter})" else "النموذج: ( ${variant.model.shortLetter} )")
            }

            val hdrPaintR = textPaint(primary, 8.6f * fontScale, boldTypeface)
            val hdrPaintL = textPaint(primary, 8.6f * fontScale, boldTypeface)
            val rLayout = rtlLayout(rightText, hdrPaintR, sideW, Layout.Alignment.ALIGN_NORMAL)
            val lLayout = rtlLayout(leftText, hdrPaintL, sideW, Layout.Alignment.ALIGN_OPPOSITE)

            val headerH = maxOf(rLayout.height.toFloat(), lLayout.height.toFloat(), 58f)
            canvas.save()
            canvas.translate(right - sideW, y)
            rLayout.draw(canvas)
            canvas.restore()

            canvas.save()
            canvas.translate(left, y)
            lLayout.draw(canvas)
            canvas.restore()

            // Center logo
            val logoRect = RectF(
                left + sideW + 8f,
                y + 2f,
                left + sideW + logoColW - 8f,
                y + headerH - 2f
            )
            val logoBmp = AssetStorage.loadBitmap(style.logoPath, 300)
            if (logoBmp != null) {
                val ratio = logoBmp.width.toFloat() / logoBmp.height.coerceAtLeast(1)
                val availW = logoRect.width()
                val availH = logoRect.height()
                val dw = if (availW / availH > ratio) availH * ratio else availW
                val dh = if (availW / availH > ratio) availH else availW / ratio
                val cx = logoRect.centerX()
                val cy = logoRect.centerY()
                canvas.drawBitmap(
                    logoBmp,
                    null,
                    RectF(cx - dw / 2f, cy - dh / 2f, cx + dw / 2f, cy + dh / 2f),
                    Paint(Paint.ANTI_ALIAS_FLAG)
                )
            } else {
                val phPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = secondary
                    this.style = Paint.Style.STROKE
                    strokeWidth = 1f
                    pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
                }
                canvas.drawRect(logoRect, phPaint)
                val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = secondary
                    textSize = 7.8f
                    this.typeface = boldTypeface
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("شعار المدرسة", logoRect.centerX(), logoRect.centerY() + 3f, labelPaint)
            }

            y += headerH + 5f
            canvas.drawLine(left, y, right, y, Paint().apply { color = primary; strokeWidth = 1.6f })
            y += 6f

            // Title Bar with theme gradient
            val titleText = if (showAnswerKey) {
                "نموذج الإجابة الرسمية - ${meta.examTitle} (${variant.model.labelAr})"
            } else if (variant.model == ExamModelType.MODEL_B) {
                "${meta.examTitle} (${variant.model.labelAr})"
            } else {
                meta.examTitle
            }
            val titleH = 24f
            val titleRect = RectF(left, y, right, y + titleH)
            val titlePath = buildRoundedPath(titleRect, theme.titleRadiusDp, theme.asymmetricCorners)
            val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    left, y, right, y + titleH,
                    theme.headerGradStartHex.toInt(),
                    theme.headerGradEndHex.toInt(),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(titlePath, gradPaint)
            // Accent bottom line under title
            canvas.drawLine(
                left + 2f, y + titleH, right - 2f, y + titleH,
                Paint().apply { color = accent; strokeWidth = 2.2f }
            )
            val titleTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 11.2f * fontScale
                this.typeface = boldTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(titleText, (left + right) / 2f, y + titleH * 0.68f, titleTP)
            y += titleH + 6f

            // Meta Grid (4 columns)
            val metaH = 21f
            val metaRect = RectF(left, y, right, y + metaH)
            drawBox(canvas, metaRect, bgLight, primary, 1.0f, theme.qRadiusDp, theme.asymmetricCorners)
            val metaItems = listOf(
                "المادة: ${meta.subject}",
                "الصف: ${meta.grade}",
                "الزمن: ${meta.duration}",
                "الفترة: ${meta.session}"
            )
            val colW = contentWidth / 4f
            val metaTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                textSize = 8.4f * fontScale
                this.typeface = boldTypeface
                textAlign = Paint.Align.CENTER
            }
            metaItems.forEachIndexed { idx, txt ->
                val cx = right - (idx * colW) - colW / 2f
                canvas.drawText(txt, cx, y + metaH * 0.68f, metaTP)
            }
            y += metaH + 5f

            // Student Info bar (hidden in Answer Key mode, replaced by answer key badge)
            if (!showAnswerKey) {
                val stuH = 21f
                val stuRect = RectF(left, y, right, y + stuH)
                val stuFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 255, 255, 255) }
                val stuPath = buildRoundedPath(stuRect, theme.qRadiusDp, theme.asymmetricCorners)
                canvas.drawPath(stuPath, stuFill)
                val stuStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = secondary
                    this.style = Paint.Style.STROKE
                    strokeWidth = 1f
                    pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
                }
                canvas.drawPath(stuPath, stuStroke)
                val stuTP = textPaint(Color.BLACK, 8.3f * fontScale, boldTypeface)
                val stuW1 = contentWidth * 0.50f
                val stuW2 = contentWidth * 0.28f
                val stuW3 = contentWidth * 0.22f
                drawSingleRtl(canvas, "اسم الطالب: .....................................", right - 8f, y + stuH * 0.68f, stuW1 - 12f, stuTP)
                drawSingleRtl(canvas, "رقم الجلوس: .................", right - stuW1 - 6f, y + stuH * 0.68f, stuW2 - 10f, stuTP)
                drawSingleRtl(canvas, "الشعبة: ........", right - stuW1 - stuW2 - 6f, y + stuH * 0.68f, stuW3 - 10f, stuTP)
                y += stuH + 5f

                // Anti-cheat banner
                if (meta.showAntiCheat && meta.antiCheatNotice.isNotBlank()) {
                    val acTP = textPaint(0xFF7F1D1D.toInt(), 7.8f * fontScale, boldTypeface)
                    val acLayout = rtlLayout(meta.antiCheatNotice, acTP, contentWidth - 18f, Layout.Alignment.ALIGN_CENTER)
                    val acH = acLayout.height + 7f
                    val acRect = RectF(left, y, right, y + acH)
                    canvas.drawRoundRect(acRect, 4f, 4f, Paint().apply { color = 0xFFFEF2F2.toInt() })
                    canvas.drawRoundRect(acRect, 4f, 4f, Paint().apply { color = 0xFF991B1B.toInt(); this.style = Paint.Style.STROKE; strokeWidth = 1f })
                    canvas.drawRect(right - 4f, y, right, y + acH, Paint().apply { color = 0xFF991B1B.toInt() })
                    canvas.save()
                    canvas.translate(left + 9f, y + 3.5f)
                    acLayout.draw(canvas)
                    canvas.restore()
                    y += acH + 5f
                }

                // Bismillah note
                val note = if (variant.model == ExamModelType.MODEL_B && meta.modelBNote.isNotBlank()) {
                    "${meta.bismillahNote} (${meta.modelBNote})"
                } else {
                    meta.bismillahNote
                }
                val noteTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primary
                    textSize = 9.0f * fontScale
                    this.typeface = boldTypeface
                    textAlign = Paint.Align.CENTER
                    isUnderlineText = true
                }
                canvas.drawText(note, (left + right) / 2f, y + 10f, noteTP)
                y += 16f
            } else {
                val keyBadgeH = 22f
                val keyRect = RectF(left, y, right, y + keyBadgeH)
                canvas.drawRoundRect(keyRect, 4f, 4f, Paint().apply { color = 0xFFECFDF5.toInt() })
                canvas.drawRoundRect(keyRect, 4f, 4f, Paint().apply { color = 0xFF047857.toInt(); this.style = Paint.Style.STROKE; strokeWidth = 1.2f })
                val keyTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF065F46.toInt()
                    textSize = 9.0f * fontScale
                    this.typeface = boldTypeface
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    "سري للكنترول ولجنة التصحيح فقط — الدرجة الكلية: ${formatMarksAr(document.computedTotalMarks)}",
                    (left + right) / 2f,
                    y + keyBadgeH * 0.67f,
                    keyTP
                )
                y += keyBadgeH + 8f
            }
        } else {
            // Subsequent pages header strip
            val metaH = 21f
            val metaRect = RectF(left, y, right, y + metaH)
            drawBox(canvas, metaRect, bgLight, primary, 1.0f, theme.qRadiusDp, theme.asymmetricCorners)
            val items = listOf(
                "تابع: ${meta.subject}",
                "الصف: ${meta.grade}",
                meta.schoolName.take(24),
                "${if (showAnswerKey) "إجابة " else ""}${variant.model.labelAr} (${slice.pageIndex + 1} من ${slice.totalPages})"
            )
            val colW = contentWidth / 4f
            val metaTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                textSize = 8.2f * fontScale
                this.typeface = boldTypeface
                textAlign = Paint.Align.CENTER
            }
            items.forEachIndexed { idx, txt ->
                val cx = right - (idx * colW) - colW / 2f
                canvas.drawText(txt, cx, y + metaH * 0.68f, metaTP)
            }
            y += metaH + 9f
        }

        // FOOTER reserved height
        val footerH = 62f
        val maxContentY = A4_HEIGHT_PT - bottomPadding - footerH

        // QUESTIONS
        slice.questions.forEach { iq ->
            if (y >= maxContentY - 12f) return@forEach
            val qH = drawQuestionBlock(
                canvas = canvas,
                left = left,
                right = right,
                top = y,
                q = iq.question,
                ordinalLabel = arabicQuestionOrdinal(iq.displayNumber),
                theme = theme,
                typeface = typeface,
                boldTypeface = boldTypeface,
                fontScale = fontScale,
                showAnswerKey = showAnswerKey
            )
            y += qH + 6.5f
        }

        // Closing renaissance banner on last page
        if (slice.isLastPage && meta.showClosingBanner && meta.closingBanner.isNotBlank() && !showAnswerKey) {
            val bannerTP = textPaint(primary, 9.0f * fontScale, boldTypeface)
            val bLayout = rtlLayout(meta.closingBanner, bannerTP, contentWidth - 26f, Layout.Alignment.ALIGN_CENTER)
            val bH = bLayout.height + 16f
            val bannerY = (y + 10f).coerceAtMost(maxContentY - bH - 6f)
            if (bannerY > y - 4f) {
                val bRect = RectF(left, bannerY, right, bannerY + bH)
                val bPath = buildRoundedPath(bRect, theme.qRadiusDp, theme.asymmetricCorners)
                canvas.drawPath(bPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 255, 255, 255) })
                canvas.drawPath(
                    bPath,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accent
                        this.style = Paint.Style.STROKE
                        strokeWidth = 1.6f
                        pathEffect = DashPathEffect(floatArrayOf(5f, 3f), 0f)
                    }
                )
                canvas.save()
                canvas.translate(left + 13f, bannerY + 8f)
                bLayout.draw(canvas)
                canvas.restore()
            }
        }

        // FOOTER
        val footerTop = A4_HEIGHT_PT - bottomPadding - footerH + 6f
        canvas.drawLine(left, footerTop, right, footerTop, Paint().apply { color = primary; strokeWidth = 1.6f })

        val sigY = footerTop + 14f
        val colW = contentWidth / 3f
        val sigTitleTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            textSize = 8.4f * fontScale
            this.typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        val sigNameTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            textSize = 8.6f * fontScale
            this.typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        val sigs = listOf(
            meta.teacherTitle to meta.teacherName,
            meta.controlHeadTitle to meta.controlHeadName,
            meta.principalTitle to meta.principalName
        )
        sigs.forEachIndexed { idx, (title, name) ->
            val cx = right - (idx * colW) - colW / 2f
            canvas.drawText(title, cx, sigY, sigTitleTP)
            canvas.drawText(name, cx, sigY + 13f, sigNameTP)
        }

        // Footer note strip
        val noteRect = RectF(left, footerTop + 34f, right, footerTop + 52f)
        canvas.drawRoundRect(noteRect, 3f, 3f, Paint().apply { color = bgLight })
        canvas.drawRoundRect(noteRect, 3f, 3f, Paint().apply { color = secondary; this.style = Paint.Style.STROKE; strokeWidth = 0.8f })
        val fNote = if (!slice.isLastPage) {
            "للأسئلة بقية في الصفحة التالية >>> (${variant.model.labelAr} - صفحة ${slice.pageIndex + 1} من ${slice.totalPages})"
        } else {
            "${meta.footerCredit} (${variant.model.labelAr} - صفحة ${slice.pageIndex + 1} من ${slice.totalPages})"
        }
        val fNoteTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            textSize = 7.4f * fontScale
            this.typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(fNote, (left + right) / 2f, noteRect.top + 12f, fNoteTP)
    }

    private fun drawQuestionBlock(
        canvas: Canvas,
        left: Float,
        right: Float,
        top: Float,
        q: ExamQuestion,
        ordinalLabel: String,
        theme: ExamThemeId,
        typeface: Typeface,
        boldTypeface: Typeface,
        fontScale: Float,
        showAnswerKey: Boolean
    ): Float {
        val width = right - left
        val primary = theme.primaryHex.toInt()
        val secondary = theme.secondaryHex.toInt()
        val accent = theme.accentHex.toInt()
        val qHeaderBg = theme.qHeaderBgHex.toInt()
        val qHeaderText = theme.qHeaderTextHex.toInt()
        val qBorder = theme.qBorderHex.toInt()

        val headerTitle = if (q.title.isNotBlank()) "$ordinalLabel: ${q.title}" else "$ordinalLabel:"
        val marksText = if (q.showMarksLabel) formatMarksAr(q.marks) else ""

        val headerTP = textPaint(qHeaderText, 8.7f * fontScale, boldTypeface)
        val marksW = if (marksText.isNotBlank()) 64f else 0f
        val hdrLayout = rtlLayout(headerTitle, headerTP, width - 22f - marksW, Layout.Alignment.ALIGN_NORMAL)
        val headerH = maxOf(hdrLayout.height + 8f, 20f)

        // Pre-measure body height
        val bodyPadH = 7f
        val bodyPadV = 6f
        val innerW = width - bodyPadH * 2f

        val bodyHeight = measureQuestionBodyHeight(q, innerW, typeface, boldTypeface, fontScale, showAnswerKey)
        val totalH = headerH + bodyHeight + bodyPadV * 2f

        val blockRect = RectF(left, top, right, top + totalH)
        val blockPath = buildRoundedPath(blockRect, theme.qRadiusDp, theme.asymmetricCorners)

        // Semi-transparent white body fill so watermark stays faintly visible
        canvas.save()
        canvas.clipPath(blockPath)
        canvas.drawRect(blockRect, Paint().apply { color = Color.argb(175, 255, 255, 255) })

        // Header fill
        canvas.drawRect(left, top, right, top + headerH, Paint().apply { color = qHeaderBg })
        if (theme.qHeaderEndBorderDp > 0f) {
            canvas.drawRect(
                right - theme.qHeaderEndBorderDp,
                top,
                right,
                top + headerH,
                Paint().apply { color = theme.qHeaderBorderColorHex.toInt() }
            )
        }
        if (theme.qHeaderBottomBorderDp > 0f) {
            val bPaint = Paint().apply {
                color = theme.qHeaderBottomColorHex.toInt()
                strokeWidth = theme.qHeaderBottomBorderDp
                if (theme.isDashedHeaderBottom) pathEffect = DashPathEffect(floatArrayOf(5f, 3f), 0f)
            }
            canvas.drawLine(left, top + headerH, right, top + headerH, bPaint)
        }
        canvas.restore()

        // Outer border (supports double border for BRONZE theme)
        canvas.drawPath(
            blockPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = qBorder
                this.style = Paint.Style.STROKE
                strokeWidth = theme.qBorderWidthDp
            }
        )
        if (theme.isDoubleBorder) {
            val innerRect = RectF(left + 2.5f, top + 2.5f, right - 2.5f, top + totalH - 2.5f)
            canvas.drawRoundRect(
                innerRect,
                theme.qRadiusDp,
                theme.qRadiusDp,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = qBorder
                    this.style = Paint.Style.STROKE
                    strokeWidth = 0.7f
                }
            )
        }

        // Draw header text
        canvas.save()
        val headerTextLeft = left + bodyPadH + marksW
        canvas.translate(headerTextLeft, top + (headerH - hdrLayout.height) / 2f)
        hdrLayout.draw(canvas)
        canvas.restore()

        if (marksText.isNotBlank()) {
            val marksTP = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = qHeaderText
                textSize = 8.2f * fontScale
                this.typeface = boldTypeface
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(marksText, left + 8f, top + headerH * 0.67f, marksTP)
        }

        // Draw body content
        var curY = top + headerH + bodyPadV
        val bodyTP = textPaint(Color.BLACK, 8.7f * fontScale, boldTypeface)
        val dotLinePaint = Paint().apply {
            color = 0xFFCBD5E1.toInt()
            strokeWidth = 0.8f
            pathEffect = DashPathEffect(floatArrayOf(2f, 2f), 0f)
        }
        val answerLinePaint = Paint().apply {
            color = 0xFF475569.toInt()
            strokeWidth = 0.9f
            pathEffect = DashPathEffect(floatArrayOf(2.2f, 2.2f), 0f)
        }

        when (q.kind) {
            QuestionKind.TRUE_FALSE -> {
                q.tfItems.forEachIndexed { idx, item ->
                    val bubblesW = 46f
                    val itemText = "${idx + 1}. ${item.text}"
                    val layout = rtlLayout(itemText, bodyTP, innerW - bubblesW, Layout.Alignment.ALIGN_NORMAL)
                    val rowH = maxOf(layout.height + 5f, 19f)
                    canvas.save()
                    canvas.translate(left + bodyPadH + bubblesW, curY + 2f)
                    layout.draw(canvas)
                    canvas.restore()

                    val bSize = 14.5f
                    val cy = curY + rowH / 2f
                    drawBubble(
                        canvas,
                        left + bodyPadH + 22f,
                        cy,
                        bSize,
                        "ص",
                        theme,
                        boldTypeface,
                        filled = showAnswerKey && item.correctAnswer
                    )
                    drawBubble(
                        canvas,
                        left + bodyPadH + 2f,
                        cy,
                        bSize,
                        "خ",
                        theme,
                        boldTypeface,
                        filled = showAnswerKey && !item.correctAnswer
                    )
                    curY += rowH
                    if (idx < q.tfItems.lastIndex) {
                        canvas.drawLine(left + bodyPadH, curY, right - bodyPadH, curY, dotLinePaint)
                    }
                }
            }

            QuestionKind.MCQ -> {
                q.mcqItems.forEachIndexed { idx, item ->
                    val promptText = "${idx + 1}- ${item.prompt}"
                    val pLayout = rtlLayout(promptText, bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    canvas.save()
                    canvas.translate(left + bodyPadH, curY)
                    pLayout.draw(canvas)
                    canvas.restore()
                    curY += pLayout.height + 3f

                    val optCount = item.options.size.coerceAtLeast(1)
                    val cols = if (optCount <= 4) optCount else 4
                    val colW = innerW / cols
                    val optTP = textPaint(Color.BLACK, 8.2f * fontScale, boldTypeface)
                    item.options.forEachIndexed { oIdx, optText ->
                        val col = oIdx % cols
                        val row = oIdx / cols
                        val rowY = curY + row * 17f
                        val cellRight = right - bodyPadH - (col * colW) - 4f
                        val letter = ARABIC_OPTION_LETTERS.getOrElse(oIdx) { "${oIdx + 1}" }
                        val bSize = 13.5f
                        drawBubble(
                            canvas,
                            cellRight - bSize,
                            rowY + bSize / 2f + 1f,
                            bSize,
                            letter,
                            theme,
                            boldTypeface,
                            filled = showAnswerKey && oIdx == item.correctOptionIndex
                        )
                        val optX = cellRight - bSize - 4f
                        drawSingleRtl(canvas, optText, optX, rowY + 11f, colW - bSize - 10f, optTP)
                    }
                    val totalRows = (optCount + cols - 1) / cols
                    curY += totalRows * 17f + 3f
                    if (idx < q.mcqItems.lastIndex) {
                        canvas.drawLine(left + bodyPadH, curY - 1f, right - bodyPadH, curY - 1f, dotLinePaint)
                        curY += 2f
                    }
                }
            }

            QuestionKind.FILL_SUB -> {
                if (q.prompt.isNotBlank()) {
                    val pLayout = rtlLayout(q.prompt, bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    canvas.save()
                    canvas.translate(left + bodyPadH, curY)
                    pLayout.draw(canvas)
                    canvas.restore()
                    curY += pLayout.height + 4f
                }
                if (showAnswerKey && q.modelAnswer.isNotBlank()) {
                    val aTP = textPaint(0xFF065F46.toInt(), 8.2f * fontScale, boldTypeface)
                    val aLayout = rtlLayout("الإكمال: ${q.modelAnswer}", aTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    canvas.save()
                    canvas.translate(left + bodyPadH, curY)
                    aLayout.draw(canvas)
                    canvas.restore()
                    curY += aLayout.height + 3f
                }
                q.subQuestions.forEach { sub ->
                    val subTP = textPaint(secondary, 8.3f * fontScale, boldTypeface)
                    val label = "${sub.label}- ${sub.prompt}"
                    if (sub.inlineAnswer && !showAnswerKey) {
                        val sLayout = rtlLayout(label, subTP, innerW * 0.42f, Layout.Alignment.ALIGN_NORMAL)
                        canvas.save()
                        canvas.translate(right - bodyPadH - innerW * 0.42f, curY)
                        sLayout.draw(canvas)
                        canvas.restore()
                        val lineY = curY + sLayout.height - 2f
                        canvas.drawLine(left + bodyPadH, lineY, right - bodyPadH - innerW * 0.42f - 4f, lineY, answerLinePaint)
                        curY += maxOf(sLayout.height + 4f, 16f)
                    } else {
                        val sLayout = rtlLayout(label, subTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                        canvas.save()
                        canvas.translate(left + bodyPadH, curY)
                        sLayout.draw(canvas)
                        canvas.restore()
                        curY += sLayout.height + 2f
                        if (showAnswerKey && sub.modelAnswer.isNotBlank()) {
                            val aTP = textPaint(0xFF065F46.toInt(), 8.1f * fontScale, boldTypeface)
                            val aLayout = rtlLayout("ج: ${sub.modelAnswer}", aTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                            canvas.save()
                            canvas.translate(left + bodyPadH, curY)
                            aLayout.draw(canvas)
                            canvas.restore()
                            curY += aLayout.height + 3f
                        } else {
                            curY += 11f
                            canvas.drawLine(left + bodyPadH, curY, right - bodyPadH, curY, answerLinePaint)
                            curY += 4f
                        }
                    }
                }
            }

            QuestionKind.POEM_VERSE -> {
                if (q.poemVerse.isNotBlank()) {
                    val vTP = textPaint(primary, 9.2f * fontScale, boldTypeface)
                    val vLayout = rtlLayout(q.poemVerse, vTP, innerW - 12f, Layout.Alignment.ALIGN_CENTER)
                    val vRect = RectF(left + bodyPadH + 6f, curY, right - bodyPadH - 6f, curY + vLayout.height + 8f)
                    canvas.drawRoundRect(vRect, 4f, 4f, Paint().apply { color = theme.bgLightHex.toInt() })
                    canvas.drawRoundRect(vRect, 4f, 4f, Paint().apply { color = accent; this.style = Paint.Style.STROKE; strokeWidth = 0.8f })
                    canvas.save()
                    canvas.translate(vRect.left + 6f, vRect.top + 4f)
                    vLayout.draw(canvas)
                    canvas.restore()
                    curY += vRect.height() + 5f
                }
                if (q.prompt.isNotBlank()) {
                    val pLayout = rtlLayout(q.prompt, bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    canvas.save()
                    canvas.translate(left + bodyPadH, curY)
                    pLayout.draw(canvas)
                    canvas.restore()
                    curY += pLayout.height + 3f
                }
                if (showAnswerKey && q.modelAnswer.isNotBlank()) {
                    val aTP = textPaint(0xFF065F46.toInt(), 8.3f * fontScale, boldTypeface)
                    val aLayout = rtlLayout("الإجابة النموذجية: ${q.modelAnswer}", aTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    canvas.save()
                    canvas.translate(left + bodyPadH, curY)
                    aLayout.draw(canvas)
                    canvas.restore()
                    curY += aLayout.height + 2f
                } else {
                    repeat(q.answerLinesCount) {
                        curY += 13f
                        canvas.drawLine(left + bodyPadH, curY, right - bodyPadH, curY, answerLinePaint)
                    }
                }
            }

            QuestionKind.ESSAY -> {
                if (q.prompt.isNotBlank()) {
                    val pLayout = rtlLayout(q.prompt, bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    canvas.save()
                    canvas.translate(left + bodyPadH, curY)
                    pLayout.draw(canvas)
                    canvas.restore()
                    curY += pLayout.height + 3f
                }
                if (showAnswerKey && q.modelAnswer.isNotBlank()) {
                    val aTP = textPaint(0xFF065F46.toInt(), 8.3f * fontScale, boldTypeface)
                    val aLayout = rtlLayout("الإجابة النموذجية: ${q.modelAnswer}", aTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    canvas.save()
                    canvas.translate(left + bodyPadH, curY)
                    aLayout.draw(canvas)
                    canvas.restore()
                    curY += aLayout.height + 2f
                } else {
                    repeat(q.answerLinesCount) {
                        curY += 13f
                        canvas.drawLine(left + bodyPadH, curY, right - bodyPadH, curY, answerLinePaint)
                    }
                }
            }
        }

        // Optional teacher note in Answer Key mode for objective questions
        if (showAnswerKey && (q.kind == QuestionKind.TRUE_FALSE || q.kind == QuestionKind.MCQ) && q.modelAnswer.isNotBlank()) {
            val nTP = textPaint(0xFF065F46.toInt(), 7.6f * fontScale, boldTypeface)
            val nLayout = rtlLayout(q.modelAnswer, nTP, innerW, Layout.Alignment.ALIGN_NORMAL)
            canvas.save()
            canvas.translate(left + bodyPadH, curY + 3f)
            nLayout.draw(canvas)
            canvas.restore()
        }

        return totalH
    }

    private fun measureQuestionBodyHeight(
        q: ExamQuestion,
        innerW: Float,
        typeface: Typeface,
        boldTypeface: Typeface,
        fontScale: Float,
        showAnswerKey: Boolean
    ): Float {
        val bodyTP = textPaint(Color.BLACK, 8.7f * fontScale, boldTypeface)
        val extraNote = if (showAnswerKey && (q.kind == QuestionKind.TRUE_FALSE || q.kind == QuestionKind.MCQ) && q.modelAnswer.isNotBlank()) {
            rtlLayout(q.modelAnswer, textPaint(0xFF065F46.toInt(), 7.6f * fontScale, boldTypeface), innerW, Layout.Alignment.ALIGN_NORMAL).height + 6f
        } else 0f

        return when (q.kind) {
            QuestionKind.TRUE_FALSE -> {
                var h = 0f
                q.tfItems.forEachIndexed { idx, item ->
                    val l = rtlLayout("${idx + 1}. ${item.text}", bodyTP, innerW - 46f, Layout.Alignment.ALIGN_NORMAL)
                    h += maxOf(l.height + 5f, 19f)
                }
                h + extraNote
            }
            QuestionKind.MCQ -> {
                var h = 0f
                q.mcqItems.forEachIndexed { idx, item ->
                    val l = rtlLayout("${idx + 1}- ${item.prompt}", bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL)
                    val cols = if (item.options.size <= 4) item.options.size.coerceAtLeast(1) else 4
                    val rows = (item.options.size.coerceAtLeast(1) + cols - 1) / cols
                    h += l.height + 3f + rows * 17f + 3f
                    if (idx < q.mcqItems.lastIndex) h += 2f
                }
                h + extraNote
            }
            QuestionKind.FILL_SUB -> {
                var h = 0f
                if (q.prompt.isNotBlank()) {
                    h += rtlLayout(q.prompt, bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL).height + 4f
                }
                if (showAnswerKey && q.modelAnswer.isNotBlank()) {
                    h += rtlLayout("الإكمال: ${q.modelAnswer}", textPaint(0xFF065F46.toInt(), 8.2f * fontScale, boldTypeface), innerW, Layout.Alignment.ALIGN_NORMAL).height + 3f
                }
                q.subQuestions.forEach { sub ->
                    val subTP = textPaint(Color.BLACK, 8.3f * fontScale, boldTypeface)
                    if (sub.inlineAnswer && !showAnswerKey) {
                        val s = rtlLayout("${sub.label}- ${sub.prompt}", subTP, innerW * 0.42f, Layout.Alignment.ALIGN_NORMAL)
                        h += maxOf(s.height + 4f, 16f)
                    } else {
                        h += rtlLayout("${sub.label}- ${sub.prompt}", subTP, innerW, Layout.Alignment.ALIGN_NORMAL).height + 2f
                        if (showAnswerKey && sub.modelAnswer.isNotBlank()) {
                            h += rtlLayout("ج: ${sub.modelAnswer}", textPaint(0xFF065F46.toInt(), 8.1f * fontScale, boldTypeface), innerW, Layout.Alignment.ALIGN_NORMAL).height + 3f
                        } else {
                            h += 15f
                        }
                    }
                }
                h
            }
            QuestionKind.POEM_VERSE -> {
                var h = 0f
                if (q.poemVerse.isNotBlank()) {
                    h += rtlLayout(q.poemVerse, textPaint(Color.BLACK, 9.2f * fontScale, boldTypeface), innerW - 12f, Layout.Alignment.ALIGN_CENTER).height + 13f
                }
                if (q.prompt.isNotBlank()) {
                    h += rtlLayout(q.prompt, bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL).height + 3f
                }
                if (showAnswerKey && q.modelAnswer.isNotBlank()) {
                    h += rtlLayout("الإجابة النموذجية: ${q.modelAnswer}", textPaint(0xFF065F46.toInt(), 8.3f * fontScale, boldTypeface), innerW, Layout.Alignment.ALIGN_NORMAL).height + 2f
                } else {
                    h += q.answerLinesCount * 13f + 2f
                }
                h
            }
            QuestionKind.ESSAY -> {
                var h = 0f
                if (q.prompt.isNotBlank()) {
                    h += rtlLayout(q.prompt, bodyTP, innerW, Layout.Alignment.ALIGN_NORMAL).height + 3f
                }
                if (showAnswerKey && q.modelAnswer.isNotBlank()) {
                    h += rtlLayout("الإجابة النموذجية: ${q.modelAnswer}", textPaint(0xFF065F46.toInt(), 8.3f * fontScale, boldTypeface), innerW, Layout.Alignment.ALIGN_NORMAL).height + 2f
                } else {
                    h += q.answerLinesCount * 13f + 2f
                }
                h
            }
        }
    }

    private fun drawBubble(
        canvas: Canvas,
        left: Float,
        centerY: Float,
        size: Float,
        text: String,
        theme: ExamThemeId,
        boldTypeface: Typeface,
        filled: Boolean
    ) {
        val rect = RectF(left, centerY - size / 2f, left + size, centerY + size / 2f)
        val radius = size * (theme.bubbleCornerPercent / 100f)
        val primary = theme.primaryHex.toInt()
        val fillColor = if (filled) primary else Color.WHITE
        val textColor = if (filled) Color.WHITE else primary

        canvas.drawRoundRect(rect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor })
        canvas.drawRoundRect(
            rect, radius, radius,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primary
                this.style = Paint.Style.STROKE
                strokeWidth = 1.1f
            }
        )
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = size * 0.56f
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(text, rect.centerX(), rect.centerY() + size * 0.2f, tp)
    }

    private fun drawBox(
        canvas: Canvas,
        rect: RectF,
        fillColor: Int,
        strokeColor: Int,
        strokeWidth: Float,
        radius: Float,
        asymmetric: Boolean
    ) {
        val path = buildRoundedPath(rect, radius, asymmetric)
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor })
        canvas.drawPath(
            path,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = strokeColor
                style = Paint.Style.STROKE
                this.strokeWidth = strokeWidth
            }
        )
    }

    private fun buildRoundedPath(rect: RectF, radius: Float, asymmetric: Boolean): Path {
        val path = Path()
        if (radius <= 0f) {
            path.addRect(rect, Path.Direction.CW)
            return path
        }
        val r = radius
        val radii = if (asymmetric) {
            floatArrayOf(r, r, 2f, 2f, r, r, 2f, 2f)
        } else {
            floatArrayOf(r, r, r, r, r, r, r, r)
        }
        path.addRoundRect(rect, radii, Path.Direction.CW)
        return path
    }

    private fun textPaint(color: Int, sizeSp: Float, typeface: Typeface): TextPaint {
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = sizeSp
            this.typeface = typeface
        }
    }

    private fun rtlLayout(
        text: String,
        paint: TextPaint,
        width: Float,
        align: Layout.Alignment
    ): StaticLayout {
        val w = width.toInt().coerceAtLeast(16)
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, w)
            .setAlignment(align)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(1.4f, 1.15f)
            .setIncludePad(false)
            .build()
    }

    private fun drawSingleRtl(
        canvas: Canvas,
        text: String,
        rightEdge: Float,
        baselineY: Float,
        maxWidth: Float,
        paint: TextPaint
    ) {
        val oldAlign = paint.textAlign
        paint.textAlign = Paint.Align.RIGHT
        val clipped = if (paint.measureText(text) > maxWidth) {
            var len = text.length
            while (len > 3 && paint.measureText(text.substring(0, len) + "…") > maxWidth) {
                len--
            }
            text.substring(0, len) + "…"
        } else text
        canvas.drawText(clipped, rightEdge, baselineY, paint)
        paint.textAlign = oldAlign
    }

    /** Convenience helper to render all pages for a model & answer key option */
    fun buildPagesFor(
        document: ExamDocument,
        model: ExamModelType
    ): Pair<RenderedExamVariant, List<ExamPageSlice>> {
        val variant = ModelGenerator.generateVariant(document, model)
        val slices = ModelGenerator.paginate(variant, document.metadata, document.style)
        return variant to slices
    }
}
