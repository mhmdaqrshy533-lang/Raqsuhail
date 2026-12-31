package com.example.data

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class ExamModelType(val labelAr: String, val shortLetter: String) {
    MODEL_A("النموذج (أ)", "أ"),
    MODEL_B("النموذج (ب)", "ب")
}

enum class QuestionKind(val labelAr: String, val shortLabel: String) {
    TRUE_FALSE("صح وخطأ (فقاعات ص / خ)", "صح/خطأ"),
    MCQ("اختيار من متعدد (أ / ب / ج / د)", "اختياري"),
    FILL_SUB("إكمال وأسئلة فرعية", "إكمال"),
    ESSAY("مقالي / إعراب / تصويب", "مقالي"),
    POEM_VERSE("بيت شعري / نص استشهادي", "استشهاد")
}

enum class ExamFontChoice(val id: String, val labelAr: String) {
    CAIRO("cairo", "Cairo (رسمي حديث)"),
    AMIRI("amiri", "Amiri (نسخ كلاسيكي)"),
    CUSTOM("custom", "خط مخصص مستورد")
}

enum class PdfQualityMode(
    val id: String,
    val labelAr: String,
    val jpegQuality: Int,
    val scaleFactor: Float
) {
    LIGHT("light", "خفيف جداً (0.62)", 62, 1.55f),
    BALANCED("balanced", "متوازن (0.74)", 74, 2.0f),
    SHARP("sharp", "واضح (0.85)", 85, 2.6f)
}

enum class RaqeemTool(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val isReady: Boolean
) {
    EXAM_BUILDER(
        id = "exam_builder",
        titleAr = "منشئ الامتحانات",
        subtitleAr = "إعداد وإخراج أوراق الاختبارات الرسمية (أ/ب) ومفاتيح الإجابة",
        isReady = true
    ),
    GRADE_SHEETS(
        id = "grade_sheets",
        titleAr = "كشوفات الرصد والدرجات",
        subtitleAr = "جداول رصد درجات الشُعب والمحصلات الشهرية والنهائية",
        isReady = false
    ),
    LESSON_PLANS(
        id = "lesson_plans",
        titleAr = "خطط وتحضير الدروس",
        subtitleAr = "دفاتر التحضير اليومي والأسبوعي وفق المنهج المدرسي",
        isReady = false
    ),
    CERTIFICATES(
        id = "certificates",
        titleAr = "الشهادات والإشعارات",
        subtitleAr = "تصميم شهادات التفوق وإشعارات النتائج والتقديرات",
        isReady = false
    ),
    OMR_SHEETS(
        id = "omr_sheets",
        titleAr = "أوراق البابل شيت / OMR",
        subtitleAr = "نماذج التصحيح الآلي المربوطة مباشرة بمفتاح الإجابة",
        isReady = false
    )
}

enum class ExamThemeId(
    val cssId: String,
    val indexNumber: Int,
    val nameAr: String,
    val shortNoteAr: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val bgLightHex: Long,
    val pageBgHex: Long,
    val headerGradStartHex: Long,
    val headerGradEndHex: Long,
    val qHeaderBgHex: Long,
    val qHeaderTextHex: Long,
    val qBorderHex: Long,
    val qRadiusDp: Float,
    val qHeaderEndBorderDp: Float,
    val qHeaderBottomBorderDp: Float,
    val qHeaderBorderColorHex: Long,
    val qHeaderBottomColorHex: Long,
    val qBorderWidthDp: Float,
    val isDoubleBorder: Boolean = false,
    val isDashedHeaderBottom: Boolean = false,
    val bubbleCornerPercent: Int = 50,
    val titleRadiusDp: Float = 6f,
    val asymmetricCorners: Boolean = false
) {
    ROYAL(
        cssId = "theme-royal", indexNumber = 1,
        nameAr = "الملكي الكلاسيكي", shortNoteAr = "كحلي + ذهبي",
        primaryHex = 0xFF0F172A, secondaryHex = 0xFF0D47A1, accentHex = 0xFFFFB300,
        bgLightHex = 0xFFF1F5F9, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF0F172A, headerGradEndHex = 0xFF0D47A1,
        qHeaderBgHex = 0xFF0F172A, qHeaderTextHex = 0xFFFFFFFF,
        qBorderHex = 0xFF334155, qRadiusDp = 6f,
        qHeaderEndBorderDp = 5f, qHeaderBottomBorderDp = 0f,
        qHeaderBorderColorHex = 0xFFFFB300, qHeaderBottomColorHex = 0xFFFFB300,
        qBorderWidthDp = 1.2f, bubbleCornerPercent = 50, titleRadiusDp = 6f
    ),
    EMERALD(
        cssId = "theme-emerald", indexNumber = 2,
        nameAr = "الزمردي الأكاديمي", shortNoteAr = "أخضر + نحاسي",
        primaryHex = 0xFF064E3B, secondaryHex = 0xFF047857, accentHex = 0xFFD97706,
        bgLightHex = 0xFFECFDF5, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF064E3B, headerGradEndHex = 0xFF10B981,
        qHeaderBgHex = 0xFFD1FAE5, qHeaderTextHex = 0xFF064E3B,
        qBorderHex = 0xFF065F46, qRadiusDp = 12f,
        qHeaderEndBorderDp = 8f, qHeaderBottomBorderDp = 1f,
        qHeaderBorderColorHex = 0xFFD97706, qHeaderBottomColorHex = 0xFF064E3B,
        qBorderWidthDp = 1.5f, bubbleCornerPercent = 30, titleRadiusDp = 20f
    ),
    CRIMSON(
        cssId = "theme-crimson", indexNumber = 3,
        nameAr = "العنابي الرسمي", shortNoteAr = "خمري + ذهبي",
        primaryHex = 0xFF7F1D1D, secondaryHex = 0xFF991B1B, accentHex = 0xFFCA8A04,
        bgLightHex = 0xFFFEF2F2, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF450A0A, headerGradEndHex = 0xFF991B1B,
        qHeaderBgHex = 0xFF7F1D1D, qHeaderTextHex = 0xFFFFFFFF,
        qBorderHex = 0xFF7F1D1D, qRadiusDp = 0f,
        qHeaderEndBorderDp = 0f, qHeaderBottomBorderDp = 3f,
        qHeaderBorderColorHex = 0xFFCA8A04, qHeaderBottomColorHex = 0xFFCA8A04,
        qBorderWidthDp = 1.5f, bubbleCornerPercent = 18, titleRadiusDp = 0f
    ),
    CYBER(
        cssId = "theme-cyber", indexNumber = 4,
        nameAr = "السايبر المستقبلي", shortNoteAr = "أسود + نيون سماوي",
        primaryHex = 0xFF09090B, secondaryHex = 0xFF0891B2, accentHex = 0xFF06B6D4,
        bgLightHex = 0xFFECFEFF, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF09090B, headerGradEndHex = 0xFF164E63,
        qHeaderBgHex = 0xFF18181B, qHeaderTextHex = 0xFF22D3EE,
        qBorderHex = 0xFF09090B, qRadiusDp = 2f,
        qHeaderEndBorderDp = 10f, qHeaderBottomBorderDp = 1f,
        qHeaderBorderColorHex = 0xFF06B6D4, qHeaderBottomColorHex = 0xFF06B6D4,
        qBorderWidthDp = 2f, bubbleCornerPercent = 0, titleRadiusDp = 2f
    ),
    IMPERIAL(
        cssId = "theme-imperial", indexNumber = 5,
        nameAr = "البنفسجي الإمبراطوري", shortNoteAr = "مخملي ناعم",
        primaryHex = 0xFF3B0764, secondaryHex = 0xFF6B21A8, accentHex = 0xFFC084FC,
        bgLightHex = 0xFFFAF5FF, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF3B0764, headerGradEndHex = 0xFF7E22CE,
        qHeaderBgHex = 0xFFF3E8FF, qHeaderTextHex = 0xFF3B0764,
        qBorderHex = 0xFF7E22CE, qRadiusDp = 10f,
        qHeaderEndBorderDp = 0f, qHeaderBottomBorderDp = 2f,
        qHeaderBorderColorHex = 0xFF3B0764, qHeaderBottomColorHex = 0xFF3B0764,
        qBorderWidthDp = 1.5f, isDashedHeaderBottom = true,
        bubbleCornerPercent = 50, titleRadiusDp = 12f
    ),
    TEAL(
        cssId = "theme-teal", indexNumber = 6,
        nameAr = "الفيروزي البحري", shortNoteAr = "زوايا متقاطعة",
        primaryHex = 0xFF134E4A, secondaryHex = 0xFF0F766E, accentHex = 0xFF14B8A6,
        bgLightHex = 0xFFF0FDFA, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF115E59, headerGradEndHex = 0xFF0D9488,
        qHeaderBgHex = 0xFF134E4A, qHeaderTextHex = 0xFFFFFFFF,
        qBorderHex = 0xFF0F766E, qRadiusDp = 14f,
        qHeaderEndBorderDp = 6f, qHeaderBottomBorderDp = 0f,
        qHeaderBorderColorHex = 0xFF14B8A6, qHeaderBottomColorHex = 0xFF14B8A6,
        qBorderWidthDp = 1.5f, bubbleCornerPercent = 50, titleRadiusDp = 14f,
        asymmetricCorners = true
    ),
    BRONZE(
        cssId = "theme-bronze", indexNumber = 7,
        nameAr = "النحاسي الكلاسيكي", shortNoteAr = "طابع مخطوطة",
        primaryHex = 0xFF451A03, secondaryHex = 0xFF78350F, accentHex = 0xFFB45309,
        bgLightHex = 0xFFFFFBEB, pageBgHex = 0xFFFFFDF7,
        headerGradStartHex = 0xFF451A03, headerGradEndHex = 0xFF92400E,
        qHeaderBgHex = 0xFFFEF3C7, qHeaderTextHex = 0xFF451A03,
        qBorderHex = 0xFF78350F, qRadiusDp = 4f,
        qHeaderEndBorderDp = 4f, qHeaderBottomBorderDp = 2f,
        qHeaderBorderColorHex = 0xFFB45309, qHeaderBottomColorHex = 0xFF78350F,
        qBorderWidthDp = 1.5f, isDoubleBorder = true,
        bubbleCornerPercent = 50, titleRadiusDp = 4f
    ),
    GRAPHITE(
        cssId = "theme-graphite", indexNumber = 8,
        nameAr = "القرافيت المطفي", shortNoteAr = "أفضل للأبيض والأسود",
        primaryHex = 0xFF111827, secondaryHex = 0xFF374151, accentHex = 0xFF000000,
        bgLightHex = 0xFFF3F4F6, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF111827, headerGradEndHex = 0xFF374151,
        qHeaderBgHex = 0xFFE5E7EB, qHeaderTextHex = 0xFF000000,
        qBorderHex = 0xFF000000, qRadiusDp = 0f,
        qHeaderEndBorderDp = 8f, qHeaderBottomBorderDp = 1.5f,
        qHeaderBorderColorHex = 0xFF000000, qHeaderBottomColorHex = 0xFF000000,
        qBorderWidthDp = 2f, bubbleCornerPercent = 50, titleRadiusDp = 0f
    ),
    SUNSET(
        cssId = "theme-sunset", indexNumber = 9,
        nameAr = "الغروب الهندسي", shortNoteAr = "برتقالي + كحلي",
        primaryHex = 0xFF1E293B, secondaryHex = 0xFFC2410C, accentHex = 0xFFEA580C,
        bgLightHex = 0xFFFFF7ED, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF1E293B, headerGradEndHex = 0xFFC2410C,
        qHeaderBgHex = 0xFF1E293B, qHeaderTextHex = 0xFFFFEDD5,
        qBorderHex = 0xFF1E293B, qRadiusDp = 8f,
        qHeaderEndBorderDp = 6f, qHeaderBottomBorderDp = 0f,
        qHeaderBorderColorHex = 0xFFEA580C, qHeaderBottomColorHex = 0xFFEA580C,
        qBorderWidthDp = 1.5f, bubbleCornerPercent = 25, titleRadiusDp = 30f
    ),
    SKY(
        cssId = "theme-sky", indexNumber = 10,
        nameAr = "الأزرق السماوي المودرن", shortNoteAr = "بطاقات",
        primaryHex = 0xFF0C4A6E, secondaryHex = 0xFF0284C7, accentHex = 0xFF38BDF8,
        bgLightHex = 0xFFF0F9FF, pageBgHex = 0xFFFFFFFF,
        headerGradStartHex = 0xFF0369A1, headerGradEndHex = 0xFF0284C7,
        qHeaderBgHex = 0xFFE0F2FE, qHeaderTextHex = 0xFF0C4A6E,
        qBorderHex = 0xFFBAE6FD, qRadiusDp = 10f,
        qHeaderEndBorderDp = 0f, qHeaderBottomBorderDp = 2f,
        qHeaderBorderColorHex = 0xFF0284C7, qHeaderBottomColorHex = 0xFF0284C7,
        qBorderWidthDp = 1.2f, bubbleCornerPercent = 50, titleRadiusDp = 10f
    );

    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val accentColor: Color get() = Color(accentHex)
    val bgLightColor: Color get() = Color(bgLightHex)
    val pageBgColor: Color get() = Color(pageBgHex)
    val qHeaderBgColor: Color get() = Color(qHeaderBgHex)
    val qHeaderTextColor: Color get() = Color(qHeaderTextHex)

    companion object {
        fun fromCssId(id: String): ExamThemeId =
            entries.firstOrNull { it.cssId.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true) }
                ?: ROYAL
    }
}

data class ExamMetadata(
    val country: String = "الجمهورية اليمنية",
    val ministry: String = "وزارة التربية والتعليم والبحث العلمي",
    val governorate: String = "مكتب التربية والتعليم محافظة تعز",
    val directorate: String = "إدارة التربية والتعليم مديرية شرعب الرونة",
    val schoolName: String = "مدرسة اليرموك النموذجية",
    val controlCommittee: String = "لجنة النظام والمراقبة (الكنترول)",
    val academicYear: String = "2026 - 2027م",
    val examTitle: String = "امتحان نهاية العام الدراسي 2026 - 2027م",
    val subject: String = "اللغة العربية",
    val grade: String = "الثاني الثانوي",
    val duration: String = "ثلاث ساعات",
    val session: String = "الصباحية",
    val targetTotalMarks: Float = 20f,
    val antiCheatNotice: String = "تنبيه هام: سيتم تعقب الإجابات المتشابهة بالنظام الآلي وتصنيف الغش إلكترونياً؛ التزم الهدوء والاعتماد على النفس.",
    val showAntiCheat: Boolean = true,
    val bismillahNote: String = "أجب مستعيناً بالله عن جميع الأسئلة التالية:",
    val modelBNote: String = "مع مراعاة اختلاف الترتيب في النموذج (ب)",
    val closingBanner: String = "أنتم لستم مجرد طلاب يؤدون ورقة امتحان، بل أنتم جيل النهضة وصنّاع الغد المشرق؛ فكل حرف تكتبونه اليوم بصدق وعزم هو لبنة في صرح وطنكم، وكل فكرة تنيرونها بعقولكم هي قبس يرفع راية العلم والمعرفة في مدرسة اليرموك النموذجية، فامضوا واثقين بأن المستقبل لمن يتقن ويبني.",
    val showClosingBanner: Boolean = true,
    val teacherTitle: String = "أستاذ المادة",
    val teacherName: String = "الأستاذ القدير / عبدالقوي الهزبري",
    val controlHeadTitle: String = "رئيس الكنترول",
    val controlHeadName: String = "..................",
    val principalTitle: String = "مدير المدرسة",
    val principalName: String = "أ / محمد عبدالمغني",
    val edgeSignature: String = "محرر الرَّقيم التربوي ® برمجة وتطوير / سهيل الهزبري",
    val showEdgeSignature: Boolean = true,
    val footerCredit: String = "تم التصميم والإخراج بواسطة: محرر الرَّقيم التربوي ® | برمجة وتطوير: سهيل الهزبري"
)

data class ExamStyle(
    val themeId: ExamThemeId = ExamThemeId.ROYAL,
    val autoThemePerModel: Boolean = false,
    val modelBThemeId: ExamThemeId = ExamThemeId.TEAL,
    val fontChoice: ExamFontChoice = ExamFontChoice.CAIRO,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val fontSizeScale: Float = 1.0f,
    val pageMarginMm: Float = 13f,
    val logoPath: String? = null,
    val watermarkPath: String? = null,
    val watermarkOpacity: Float = 0.12f,
    val showWatermark: Boolean = true,
    val pdfQuality: PdfQualityMode = PdfQualityMode.BALANCED
)

data class TrueFalseItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val correctAnswer: Boolean = true
)

data class McqItem(
    val id: String = UUID.randomUUID().toString(),
    val prompt: String,
    val options: List<String>,
    val correctOptionIndex: Int = 0
)

data class SubQuestionItem(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val prompt: String,
    val inlineAnswer: Boolean = false,
    val modelAnswer: String = ""
)

data class ExamQuestion(
    val id: String = UUID.randomUUID().toString(),
    val kind: QuestionKind,
    val title: String,
    val marks: Float = 1f,
    val showMarksLabel: Boolean = true,
    val prompt: String = "",
    val poemVerse: String = "",
    val answerLinesCount: Int = 1,
    val tfItems: List<TrueFalseItem> = emptyList(),
    val mcqItems: List<McqItem> = emptyList(),
    val subQuestions: List<SubQuestionItem> = emptyList(),
    val modelAnswer: String = "",
    val pageBreakBefore: Boolean = false
)

data class ModelBConfig(
    val shuffleQuestions: Boolean = true,
    val shuffleObjectiveItems: Boolean = true,
    val shuffleMcqOptions: Boolean = false,
    val reverseMode: Boolean = false,
    val seed: Long = 2027L
)

data class ExamDocument(
    val id: String = "default_yarmouk_arabic",
    val metadata: ExamMetadata = ExamMetadata(),
    val style: ExamStyle = ExamStyle(),
    val questions: List<ExamQuestion> = emptyList(),
    val modelBConfig: ModelBConfig = ModelBConfig(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val computedTotalMarks: Float
        get() = questions.sumOf { it.marks.toDouble() }.toFloat()

    val hasMarksMismatch: Boolean
        get() = kotlin.math.abs(computedTotalMarks - metadata.targetTotalMarks) > 0.01f

    fun effectiveThemeFor(model: ExamModelType): ExamThemeId =
        if (model == ExamModelType.MODEL_B && style.autoThemePerModel) {
            style.modelBThemeId
        } else {
            style.themeId
        }
}

fun formatMarksAr(marks: Float): String {
    if (marks <= 0f) return ""
    val isWhole = kotlin.math.abs(marks - marks.toInt()) < 0.01f
    val numText = if (isWhole) marks.toInt().toString() else String.format(java.util.Locale.US, "%.1f", marks)
    return when {
        isWhole && marks.toInt() == 1 -> "(درجة واحدة)"
        isWhole && marks.toInt() == 2 -> "(درجتان)"
        isWhole && marks.toInt() in 3..10 -> "($numText درجات)"
        else -> "($numText درجة)"
    }
}

fun arabicQuestionOrdinal(index: Int): String = when (index) {
    0 -> "السؤال الأول"
    1 -> "السؤال الثاني"
    2 -> "السؤال الثالث"
    3 -> "السؤال الرابع"
    4 -> "السؤال الخامس"
    5 -> "السؤال السادس"
    6 -> "السؤال السابع"
    7 -> "السؤال الثامن"
    8 -> "السؤال التاسع"
    9 -> "السؤال العاشر"
    10 -> "السؤال الحادي عشر"
    11 -> "السؤال الثاني عشر"
    12 -> "السؤال الثالث عشر"
    13 -> "السؤال الرابع عشر"
    14 -> "السؤال الخامس عشر"
    15 -> "السؤال السادس عشر"
    16 -> "السؤال السابع عشر"
    17 -> "السؤال الثامن عشر"
    18 -> "السؤال التاسع عشر"
    19 -> "السؤال العشرون"
    else -> "السؤال (${index + 1})"
}

val ARABIC_OPTION_LETTERS = listOf("أ", "ب", "ج", "د", "هـ", "و")
