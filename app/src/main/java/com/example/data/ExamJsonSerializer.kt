package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object ExamJsonSerializer {
    private const val FORMAT_VERSION = 1

    fun toJson(document: ExamDocument): String {
        val root = JSONObject()
        root.put("format", "raqeem_exam")
        root.put("version", FORMAT_VERSION)
        root.put("id", document.id)
        root.put("updatedAt", document.updatedAt)

        val m = document.metadata
        val metaObj = JSONObject().apply {
            put("country", m.country)
            put("ministry", m.ministry)
            put("governorate", m.governorate)
            put("directorate", m.directorate)
            put("schoolName", m.schoolName)
            put("controlCommittee", m.controlCommittee)
            put("academicYear", m.academicYear)
            put("examTitle", m.examTitle)
            put("subject", m.subject)
            put("grade", m.grade)
            put("duration", m.duration)
            put("session", m.session)
            put("targetTotalMarks", m.targetTotalMarks.toDouble())
            put("antiCheatNotice", m.antiCheatNotice)
            put("showAntiCheat", m.showAntiCheat)
            put("bismillahNote", m.bismillahNote)
            put("modelBNote", m.modelBNote)
            put("closingBanner", m.closingBanner)
            put("showClosingBanner", m.showClosingBanner)
            put("teacherTitle", m.teacherTitle)
            put("teacherName", m.teacherName)
            put("controlHeadTitle", m.controlHeadTitle)
            put("controlHeadName", m.controlHeadName)
            put("principalTitle", m.principalTitle)
            put("principalName", m.principalName)
            put("edgeSignature", m.edgeSignature)
            put("showEdgeSignature", m.showEdgeSignature)
            put("footerCredit", m.footerCredit)
        }
        root.put("metadata", metaObj)

        val s = document.style
        val styleObj = JSONObject().apply {
            put("themeId", s.themeId.cssId)
            put("autoThemePerModel", s.autoThemePerModel)
            put("modelBThemeId", s.modelBThemeId.cssId)
            put("fontChoice", s.fontChoice.id)
            put("customFontPath", s.customFontPath ?: JSONObject.NULL)
            put("customFontName", s.customFontName ?: JSONObject.NULL)
            put("fontSizeScale", s.fontSizeScale.toDouble())
            put("pageMarginMm", s.pageMarginMm.toDouble())
            put("logoPath", s.logoPath ?: JSONObject.NULL)
            put("watermarkPath", s.watermarkPath ?: JSONObject.NULL)
            put("watermarkOpacity", s.watermarkOpacity.toDouble())
            put("showWatermark", s.showWatermark)
            put("pdfQuality", s.pdfQuality.id)
        }
        root.put("style", styleObj)

        val b = document.modelBConfig
        val modelBObj = JSONObject().apply {
            put("shuffleQuestions", b.shuffleQuestions)
            put("shuffleObjectiveItems", b.shuffleObjectiveItems)
            put("shuffleMcqOptions", b.shuffleMcqOptions)
            put("reverseMode", b.reverseMode)
            put("seed", b.seed)
        }
        root.put("modelBConfig", modelBObj)

        val qArr = JSONArray()
        document.questions.forEach { q ->
            val qObj = JSONObject().apply {
                put("id", q.id)
                put("kind", q.kind.name)
                put("title", q.title)
                put("marks", q.marks.toDouble())
                put("showMarksLabel", q.showMarksLabel)
                put("prompt", q.prompt)
                put("poemVerse", q.poemVerse)
                put("answerLinesCount", q.answerLinesCount)
                put("modelAnswer", q.modelAnswer)
                put("pageBreakBefore", q.pageBreakBefore)

                val tfArr = JSONArray()
                q.tfItems.forEach { item ->
                    tfArr.put(JSONObject().apply {
                        put("id", item.id)
                        put("text", item.text)
                        put("correctAnswer", item.correctAnswer)
                    })
                }
                put("tfItems", tfArr)

                val mcqArr = JSONArray()
                q.mcqItems.forEach { item ->
                    mcqArr.put(JSONObject().apply {
                        put("id", item.id)
                        put("prompt", item.prompt)
                        put("options", JSONArray(item.options))
                        put("correctOptionIndex", item.correctOptionIndex)
                    })
                }
                put("mcqItems", mcqArr)

                val subArr = JSONArray()
                q.subQuestions.forEach { sub ->
                    subArr.put(JSONObject().apply {
                        put("id", sub.id)
                        put("label", sub.label)
                        put("prompt", sub.prompt)
                        put("inlineAnswer", sub.inlineAnswer)
                        put("modelAnswer", sub.modelAnswer)
                    })
                }
                put("subQuestions", subArr)
            }
            qArr.put(qObj)
        }
        root.put("questions", qArr)

        return root.toString(2)
    }

    fun fromJson(json: String): Result<ExamDocument> = runCatching {
        val root = JSONObject(json)
        val mObj = root.optJSONObject("metadata") ?: JSONObject()
        val metadata = ExamMetadata(
            country = mObj.optString("country", "الجمهورية اليمنية"),
            ministry = mObj.optString("ministry", "وزارة التربية والتعليم والبحث العلمي"),
            governorate = mObj.optString("governorate", "مكتب التربية والتعليم محافظة تعز"),
            directorate = mObj.optString("directorate", "إدارة التربية والتعليم مديرية شرعب الرونة"),
            schoolName = mObj.optString("schoolName", "مدرسة اليرموك النموذجية"),
            controlCommittee = mObj.optString("controlCommittee", "لجنة النظام والمراقبة (الكنترول)"),
            academicYear = mObj.optString("academicYear", "2026 - 2027م"),
            examTitle = mObj.optString("examTitle", "امتحان نهاية العام الدراسي 2026 - 2027م"),
            subject = mObj.optString("subject", "اللغة العربية"),
            grade = mObj.optString("grade", "الثاني الثانوي"),
            duration = mObj.optString("duration", "ثلاث ساعات"),
            session = mObj.optString("session", "الصباحية"),
            targetTotalMarks = mObj.optDouble("targetTotalMarks", 20.0).toFloat(),
            antiCheatNotice = mObj.optString("antiCheatNotice", ""),
            showAntiCheat = mObj.optBoolean("showAntiCheat", true),
            bismillahNote = mObj.optString("bismillahNote", "أجب مستعيناً بالله عن جميع الأسئلة التالية:"),
            modelBNote = mObj.optString("modelBNote", "مع مراعاة اختلاف الترتيب في النموذج (ب)"),
            closingBanner = mObj.optString("closingBanner", ""),
            showClosingBanner = mObj.optBoolean("showClosingBanner", true),
            teacherTitle = mObj.optString("teacherTitle", "أستاذ المادة"),
            teacherName = mObj.optString("teacherName", ""),
            controlHeadTitle = mObj.optString("controlHeadTitle", "رئيس الكنترول"),
            controlHeadName = mObj.optString("controlHeadName", ".................."),
            principalTitle = mObj.optString("principalTitle", "مدير المدرسة"),
            principalName = mObj.optString("principalName", ""),
            edgeSignature = mObj.optString("edgeSignature", "محرر الرَّقيم التربوي ® برمجة وتطوير / سهيل الهزبري"),
            showEdgeSignature = mObj.optBoolean("showEdgeSignature", true),
            footerCredit = mObj.optString("footerCredit", "تم التصميم والإخراج بواسطة: محرر الرَّقيم التربوي ®")
        )

        val sObj = root.optJSONObject("style") ?: JSONObject()
        val fontId = sObj.optString("fontChoice", "cairo")
        val qualityId = sObj.optString("pdfQuality", "balanced")
        val style = ExamStyle(
            themeId = ExamThemeId.fromCssId(sObj.optString("themeId", "theme-royal")),
            autoThemePerModel = sObj.optBoolean("autoThemePerModel", false),
            modelBThemeId = ExamThemeId.fromCssId(sObj.optString("modelBThemeId", "theme-teal")),
            fontChoice = ExamFontChoice.entries.firstOrNull { it.id == fontId } ?: ExamFontChoice.CAIRO,
            customFontPath = sObj.optStringOrNull("customFontPath"),
            customFontName = sObj.optStringOrNull("customFontName"),
            fontSizeScale = sObj.optDouble("fontSizeScale", 1.0).toFloat().coerceIn(0.8f, 1.3f),
            pageMarginMm = sObj.optDouble("pageMarginMm", 13.0).toFloat().coerceIn(8f, 22f),
            logoPath = sObj.optStringOrNull("logoPath"),
            watermarkPath = sObj.optStringOrNull("watermarkPath"),
            watermarkOpacity = sObj.optDouble("watermarkOpacity", 0.12).toFloat().coerceIn(0.04f, 0.35f),
            showWatermark = sObj.optBoolean("showWatermark", true),
            pdfQuality = PdfQualityMode.entries.firstOrNull { it.id == qualityId } ?: PdfQualityMode.BALANCED
        )

        val bObj = root.optJSONObject("modelBConfig") ?: JSONObject()
        val modelBConfig = ModelBConfig(
            shuffleQuestions = bObj.optBoolean("shuffleQuestions", true),
            shuffleObjectiveItems = bObj.optBoolean("shuffleObjectiveItems", true),
            shuffleMcqOptions = bObj.optBoolean("shuffleMcqOptions", false),
            reverseMode = bObj.optBoolean("reverseMode", false),
            seed = bObj.optLong("seed", 2027L)
        )

        val qArr = root.optJSONArray("questions") ?: JSONArray()
        val questions = buildList {
            for (i in 0 until qArr.length()) {
                val qObj = qArr.getJSONObject(i)
                val kindName = qObj.optString("kind", QuestionKind.ESSAY.name)
                val kind = runCatching { QuestionKind.valueOf(kindName) }.getOrDefault(QuestionKind.ESSAY)

                val tfArr = qObj.optJSONArray("tfItems") ?: JSONArray()
                val tfItems = buildList {
                    for (j in 0 until tfArr.length()) {
                        val o = tfArr.getJSONObject(j)
                        add(
                            TrueFalseItem(
                                id = o.optString("id", "tf_${i}_$j"),
                                text = o.optString("text", ""),
                                correctAnswer = o.optBoolean("correctAnswer", true)
                            )
                        )
                    }
                }

                val mcqArr = qObj.optJSONArray("mcqItems") ?: JSONArray()
                val mcqItems = buildList {
                    for (j in 0 until mcqArr.length()) {
                        val o = mcqArr.getJSONObject(j)
                        val optArr = o.optJSONArray("options") ?: JSONArray()
                        val opts = buildList {
                            for (k in 0 until optArr.length()) add(optArr.optString(k, ""))
                        }
                        add(
                            McqItem(
                                id = o.optString("id", "mcq_${i}_$j"),
                                prompt = o.optString("prompt", ""),
                                options = if (opts.isEmpty()) listOf("أ", "ب", "ج", "د") else opts,
                                correctOptionIndex = o.optInt("correctOptionIndex", 0)
                                    .coerceIn(0, (opts.size - 1).coerceAtLeast(0))
                            )
                        )
                    }
                }

                val subArr = qObj.optJSONArray("subQuestions") ?: JSONArray()
                val subItems = buildList {
                    for (j in 0 until subArr.length()) {
                        val o = subArr.getJSONObject(j)
                        add(
                            SubQuestionItem(
                                id = o.optString("id", "sub_${i}_$j"),
                                label = o.optString("label", ARABIC_OPTION_LETTERS.getOrElse(j) { "${j + 1}" }),
                                prompt = o.optString("prompt", ""),
                                inlineAnswer = o.optBoolean("inlineAnswer", false),
                                modelAnswer = o.optString("modelAnswer", "")
                            )
                        )
                    }
                }

                add(
                    ExamQuestion(
                        id = qObj.optString("id", "q_$i"),
                        kind = kind,
                        title = qObj.optString("title", ""),
                        marks = qObj.optDouble("marks", 1.0).toFloat(),
                        showMarksLabel = qObj.optBoolean("showMarksLabel", true),
                        prompt = qObj.optString("prompt", ""),
                        poemVerse = qObj.optString("poemVerse", ""),
                        answerLinesCount = qObj.optInt("answerLinesCount", 2).coerceIn(0, 10),
                        tfItems = tfItems,
                        mcqItems = mcqItems,
                        subQuestions = subItems,
                        modelAnswer = qObj.optString("modelAnswer", ""),
                        pageBreakBefore = qObj.optBoolean("pageBreakBefore", false)
                    )
                )
            }
        }

        ExamDocument(
            id = root.optString("id", "imported_${System.currentTimeMillis()}"),
            metadata = metadata,
            style = style,
            questions = questions,
            modelBConfig = modelBConfig,
            updatedAt = root.optLong("updatedAt", System.currentTimeMillis())
        )
    }

    private fun JSONObject.optStringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val v = optString(key, "")
        return v.ifBlank { null }
    }
}
