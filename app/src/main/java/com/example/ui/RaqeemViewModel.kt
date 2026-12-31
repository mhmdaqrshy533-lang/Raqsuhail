package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ARABIC_OPTION_LETTERS
import com.example.data.DefaultExamFactory
import com.example.data.ExamDocument
import com.example.data.ExamFontChoice
import com.example.data.ExamJsonSerializer
import com.example.data.ExamMetadata
import com.example.data.ExamModelType
import com.example.data.ExamQuestion
import com.example.data.ExamRepository
import com.example.data.ExamStyle
import com.example.data.ExamThemeId
import com.example.data.McqItem
import com.example.data.ModelBConfig
import com.example.data.ModelGenerator
import com.example.data.PdfQualityMode
import com.example.data.QuestionKind
import com.example.data.RaqeemDatabase
import com.example.data.RaqeemTool
import com.example.data.SavedExamSummary
import com.example.data.SubQuestionItem
import com.example.data.TrueFalseItem
import com.example.pdf.AssetStorage
import com.example.pdf.ExamPdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.util.UUID

enum class EditorTab(val labelAr: String) {
    PREVIEW("المعاينة"),
    QUESTIONS("الأسئلة"),
    METADATA("البيانات"),
    ANSWER_KEY("الإجابة"),
    STYLE("الهوية")
}

enum class SaveStatus(val labelAr: String) {
    IDLE("جاهز"),
    SAVING("جارٍ الحفظ..."),
    SAVED("محفوظ محلياً"),
    ERROR("تعذّر الحفظ")
}

data class RaqeemUiState(
    val document: ExamDocument = DefaultExamFactory.createDefaultYarmoukExam(),
    val isLoading: Boolean = true,
    val activeTool: RaqeemTool = RaqeemTool.EXAM_BUILDER,
    val activeTab: EditorTab = EditorTab.PREVIEW,
    val activeModel: ExamModelType = ExamModelType.MODEL_A,
    val saveStatus: SaveStatus = SaveStatus.IDLE,
    val isExportingPdf: Boolean = false,
    val snackbarMessage: String? = null,
    val showToolsSheet: Boolean = false,
    val showSavedExamsDialog: Boolean = false
)

class RaqeemViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExamRepository = ExamRepository(
        RaqeemDatabase.getInstance(application).examDao()
    )

    private val _uiState = MutableStateFlow(RaqeemUiState())
    val uiState: StateFlow<RaqeemUiState> = _uiState.asStateFlow()

    val savedExams: StateFlow<List<SavedExamSummary>> = repository.savedExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var autoSaveJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { repository.ensureSeeded() }
            _uiState.update {
                it.copy(
                    document = loaded,
                    isLoading = false,
                    saveStatus = SaveStatus.SAVED
                )
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun selectTool(tool: RaqeemTool) {
        _uiState.update { it.copy(activeTool = tool, showToolsSheet = false) }
    }

    fun setToolsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showToolsSheet = visible) }
    }

    fun setSavedExamsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSavedExamsDialog = visible) }
    }

    fun selectTab(tab: EditorTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun switchModel(model: ExamModelType) {
        _uiState.update { it.copy(activeModel = model) }
    }

    private fun updateDocument(transform: (ExamDocument) -> ExamDocument) {
        _uiState.update { state ->
            val updated = transform(state.document).copy(updatedAt = System.currentTimeMillis())
            state.copy(document = updated, saveStatus = SaveStatus.SAVING)
        }
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(450L)
            val snapshot = _uiState.value.document
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.saveExam(snapshot)
                }
            }.onSuccess {
                _uiState.update { it.copy(saveStatus = SaveStatus.SAVED) }
            }.onFailure {
                _uiState.update { it.copy(saveStatus = SaveStatus.ERROR) }
            }
        }
    }

    // ==================== Metadata ====================
    fun updateMetadata(transform: (ExamMetadata) -> ExamMetadata) {
        updateDocument { doc -> doc.copy(metadata = transform(doc.metadata)) }
    }

    // ==================== Style & Themes ====================
    fun selectTheme(themeId: ExamThemeId) {
        updateDocument { doc ->
            val stateModel = _uiState.value.activeModel
            val newStyle = if (stateModel == ExamModelType.MODEL_B && doc.style.autoThemePerModel) {
                doc.style.copy(modelBThemeId = themeId)
            } else {
                doc.style.copy(themeId = themeId)
            }
            doc.copy(style = newStyle)
        }
    }

    fun updateStyle(transform: (ExamStyle) -> ExamStyle) {
        updateDocument { doc -> doc.copy(style = transform(doc.style)) }
    }

    fun importSchoolLogo(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                AssetStorage.copyUriToInternalFile(getApplication(), uri, "logo", "png")
            }
            result.onSuccess { (path, _) ->
                updateStyle { it.copy(logoPath = path) }
                showMessage("تم استيراد شعار المدرسة بنجاح")
            }.onFailure {
                showMessage("تعذّر تحميل صورة الشعار: ${it.localizedMessage ?: "خطأ غير معروف"}")
            }
        }
    }

    fun clearSchoolLogo() {
        val old = _uiState.value.document.style.logoPath
        AssetStorage.deleteFileQuietly(old)
        updateStyle { it.copy(logoPath = null) }
    }

    fun importWatermark(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                AssetStorage.copyUriToInternalFile(getApplication(), uri, "watermark", "png")
            }
            result.onSuccess { (path, _) ->
                updateStyle { it.copy(watermarkPath = path, showWatermark = true) }
                showMessage("تم استيراد العلامة المائية بنجاح")
            }.onFailure {
                showMessage("تعذّر تحميل صورة العلامة المائية")
            }
        }
    }

    fun clearWatermark() {
        val old = _uiState.value.document.style.watermarkPath
        AssetStorage.deleteFileQuietly(old)
        updateStyle { it.copy(watermarkPath = null) }
    }

    fun importCustomFont(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                AssetStorage.copyUriToInternalFile(getApplication(), uri, "font", "ttf")
            }
            result.onSuccess { (path, displayName) ->
                val valid = runCatching { android.graphics.Typeface.createFromFile(path) }.isSuccess
                if (valid) {
                    updateStyle {
                        it.copy(
                            fontChoice = ExamFontChoice.CUSTOM,
                            customFontPath = path,
                            customFontName = displayName
                        )
                    }
                    showMessage("تم استيراد وتطبيق الخط: $displayName")
                } else {
                    AssetStorage.deleteFileQuietly(path)
                    showMessage("ملف الخط غير صالح؛ يرجى اختيار ملف .ttf أو .otf")
                }
            }.onFailure {
                showMessage("تعذّر استيراد الخط المخصص")
            }
        }
    }

    // ==================== Model B Shuffle / Reverse / Reset ====================
    fun updateModelBConfig(transform: (ModelBConfig) -> ModelBConfig) {
        updateDocument { doc -> doc.copy(modelBConfig = transform(doc.modelBConfig)) }
    }

    fun shuffleModelB() {
        updateDocument { doc ->
            doc.copy(
                modelBConfig = doc.modelBConfig.copy(
                    reverseMode = false,
                    shuffleQuestions = true,
                    shuffleObjectiveItems = true,
                    seed = System.currentTimeMillis()
                )
            )
        }
        _uiState.update { it.copy(activeModel = ExamModelType.MODEL_B, snackbarMessage = "تم خلط النموذج (ب) وتحديث مفتاح الإجابة تلقائياً") }
    }

    fun reverseModelB() {
        updateDocument { doc ->
            doc.copy(modelBConfig = doc.modelBConfig.copy(reverseMode = true))
        }
        _uiState.update { it.copy(activeModel = ExamModelType.MODEL_B, snackbarMessage = "تم عكس ترتيب الأسئلة في النموذج (ب)") }
    }

    fun resetToOriginalOrder() {
        updateDocument { doc ->
            doc.copy(
                modelBConfig = doc.modelBConfig.copy(
                    reverseMode = false,
                    shuffleQuestions = false,
                    shuffleObjectiveItems = false,
                    shuffleMcqOptions = false
                )
            )
        }
        showMessage("تمت استعادة الترتيب الأصلي للأسئلة")
    }

    // ==================== Question Bank CRUD ====================
    fun addQuestion(kind: QuestionKind) {
        val newQ = when (kind) {
            QuestionKind.TRUE_FALSE -> ExamQuestion(
                id = "q_${UUID.randomUUID()}",
                kind = kind,
                title = "ظلل الدائرة (ص) أمام العبارة الصحيحة، والدائرة (خ) أمام العبارة الخاطئة فيما يأتي:",
                marks = 2f,
                tfItems = listOf(
                    TrueFalseItem(text = "اكتب العبارة الأولى هنا.", correctAnswer = true),
                    TrueFalseItem(text = "اكتب العبارة الثانية هنا.", correctAnswer = false)
                )
            )
            QuestionKind.MCQ -> ExamQuestion(
                id = "q_${UUID.randomUUID()}",
                kind = kind,
                title = "اختر الإجابة الصحيحة بتظليل الدائرة المناسبة:",
                marks = 2f,
                mcqItems = listOf(
                    McqItem(
                        prompt = "اكتب نص السؤال هنا ............",
                        options = listOf("الخيار الأول", "الخيار الثاني", "الخيار الثالث", "كل ما سبق"),
                        correctOptionIndex = 0
                    )
                )
            )
            QuestionKind.FILL_SUB -> ExamQuestion(
                id = "q_${UUID.randomUUID()}",
                kind = kind,
                title = "",
                marks = 2f,
                prompt = "أكمل العبارة الآتية: ................................................",
                subQuestions = listOf(
                    SubQuestionItem(label = "أ", prompt = "السؤال الفرعي الأول؟", inlineAnswer = true),
                    SubQuestionItem(label = "ب", prompt = "السؤال الفرعي الثاني؟", inlineAnswer = false)
                )
            )
            QuestionKind.POEM_VERSE -> ExamQuestion(
                id = "q_${UUID.randomUUID()}",
                kind = kind,
                title = "",
                marks = 2f,
                poemVerse = "« اكتب البيت الشعري أو النص الاستشهادي هنا »",
                prompt = "اشرح البيت السابق أو بيّن دلالته:",
                answerLinesCount = 2
            )
            QuestionKind.ESSAY -> ExamQuestion(
                id = "q_${UUID.randomUUID()}",
                kind = kind,
                title = "",
                marks = 2f,
                prompt = "اكتب السؤال المقالي أو الإعرابي هنا:",
                answerLinesCount = 2
            )
        }
        updateDocument { doc -> doc.copy(questions = doc.questions + newQ) }
        showMessage("تمت إضافة سؤال: ${kind.shortLabel}")
    }

    fun updateQuestion(questionId: String, transform: (ExamQuestion) -> ExamQuestion) {
        updateDocument { doc ->
            doc.copy(
                questions = doc.questions.map { q ->
                    if (q.id == questionId) transform(q) else q
                }
            )
        }
    }

    fun deleteQuestion(questionId: String) {
        updateDocument { doc ->
            doc.copy(questions = doc.questions.filterNot { it.id == questionId })
        }
        showMessage("تم حذف السؤال")
    }

    fun duplicateQuestion(questionId: String) {
        updateDocument { doc ->
            val idx = doc.questions.indexOfFirst { it.id == questionId }
            if (idx < 0) return@updateDocument doc
            val orig = doc.questions[idx]
            val copy = orig.copy(
                id = "q_${UUID.randomUUID()}",
                tfItems = orig.tfItems.map { it.copy(id = UUID.randomUUID().toString()) },
                mcqItems = orig.mcqItems.map { it.copy(id = UUID.randomUUID().toString()) },
                subQuestions = orig.subQuestions.map { it.copy(id = UUID.randomUUID().toString()) }
            )
            val mutable = doc.questions.toMutableList()
            mutable.add(idx + 1, copy)
            doc.copy(questions = mutable)
        }
        showMessage("تم نسخ السؤال")
    }

    fun moveQuestion(questionId: String, delta: Int) {
        updateDocument { doc ->
            val idx = doc.questions.indexOfFirst { it.id == questionId }
            val target = idx + delta
            if (idx < 0 || target !in doc.questions.indices) return@updateDocument doc
            val mutable = doc.questions.toMutableList()
            val item = mutable.removeAt(idx)
            mutable.add(target, item)
            doc.copy(questions = mutable)
        }
    }

    fun addTfItem(questionId: String) {
        updateQuestion(questionId) { q ->
            q.copy(tfItems = q.tfItems + TrueFalseItem(text = "عبارة جديدة...", correctAnswer = true))
        }
    }

    fun addMcqItem(questionId: String) {
        updateQuestion(questionId) { q ->
            q.copy(
                mcqItems = q.mcqItems + McqItem(
                    prompt = "سؤال جديد ............",
                    options = listOf("أ", "ب", "ج", "د"),
                    correctOptionIndex = 0
                )
            )
        }
    }

    fun addSubQuestion(questionId: String) {
        updateQuestion(questionId) { q ->
            val nextLabel = ARABIC_OPTION_LETTERS.getOrElse(q.subQuestions.size) { "${q.subQuestions.size + 1}" }
            q.copy(
                subQuestions = q.subQuestions + SubQuestionItem(
                    label = nextLabel,
                    prompt = "سؤال فرعي جديد؟"
                )
            )
        }
    }

    // ==================== Saved Exams Library ====================
    fun createNewExamCopy() {
        val current = _uiState.value.document
        val newDoc = current.copy(
            id = "exam_${UUID.randomUUID()}",
            metadata = current.metadata.copy(examTitle = "${current.metadata.examTitle} (نسخة جديدة)"),
            updatedAt = System.currentTimeMillis()
        )
        _uiState.update { it.copy(document = newDoc, saveStatus = SaveStatus.SAVING, showSavedExamsDialog = false) }
        scheduleAutoSave()
        showMessage("تم إنشاء نسخة مستقلة جديدة من الامتحان")
    }

    fun resetToDefaultYarmoukExam() {
        val fresh = DefaultExamFactory.createDefaultYarmoukExam().copy(
            id = "exam_${UUID.randomUUID()}"
        )
        _uiState.update { it.copy(document = fresh, saveStatus = SaveStatus.SAVING, showSavedExamsDialog = false) }
        scheduleAutoSave()
        showMessage("تم تحميل نموذج مدرسة اليرموك الافتراضي")
    }

    fun openSavedExam(id: String) {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { repository.loadExam(id) }
            if (loaded != null) {
                _uiState.update {
                    it.copy(
                        document = loaded,
                        saveStatus = SaveStatus.SAVED,
                        showSavedExamsDialog = false
                    )
                }
                showMessage("تم فتح: ${loaded.metadata.examTitle}")
            } else {
                showMessage("تعذّر فتح الامتحان المحفوظ")
            }
        }
    }

    fun deleteSavedExam(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.deleteExam(id) }
            showMessage("تم حذف النسخة المحفوظة")
        }
    }

    // ==================== JSON Import / Export ====================
    fun exportJsonToUri(uri: Uri) {
        viewModelScope.launch {
            val doc = _uiState.value.document
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val json = ExamJsonSerializer.toJson(doc)
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: error("تعذّر فتح الملف للحفظ")
                }
            }
            res.onSuccess { showMessage("تم تصدير ملف المشروع (.raq.json) بنجاح") }
                .onFailure { showMessage("فشل تصدير المشروع: ${it.localizedMessage ?: ""}") }
        }
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val text = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("تعذّر قراءة ملف المشروع")
                    ExamJsonSerializer.fromJson(text).getOrThrow()
                }
            }
            res.onSuccess { doc ->
                val imported = doc.copy(updatedAt = System.currentTimeMillis())
                _uiState.update {
                    it.copy(
                        document = imported,
                        saveStatus = SaveStatus.SAVING,
                        activeTab = EditorTab.PREVIEW
                    )
                }
                scheduleAutoSave()
                showMessage("تم استيراد الامتحان: ${imported.metadata.subject}")
            }.onFailure {
                showMessage("ملف المشروع غير صالح أو تالف")
            }
        }
    }

    // ==================== PDF Export & Print ====================
    fun exportPdfToUri(
        uri: Uri,
        model: ExamModelType = _uiState.value.activeModel,
        showAnswerKey: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true) }
            val doc = _uiState.value.document
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val out: OutputStream = getApplication<Application>().contentResolver.openOutputStream(uri)
                        ?: error("تعذّر إنشاء ملف PDF")
                    out.use {
                        ExamPdfExporter.writePdfToStream(
                            context = getApplication(),
                            document = doc,
                            model = model,
                            quality = doc.style.pdfQuality,
                            showAnswerKey = showAnswerKey,
                            outputStream = it
                        ).getOrThrow()
                    }
                }
            }
            _uiState.update { it.copy(isExportingPdf = false) }
            res.onSuccess { pages ->
                showMessage("تم حفظ ملف PDF الملون ($pages صفحات) بجودة ${doc.style.pdfQuality.labelAr}")
            }.onFailure {
                showMessage("فشل تصدير PDF: ${it.localizedMessage ?: ""}")
            }
        }
    }

    fun sharePdf(
        context: android.content.Context,
        model: ExamModelType = _uiState.value.activeModel,
        showAnswerKey: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true) }
            val doc = _uiState.value.document
            val res = withContext(Dispatchers.IO) {
                ExamPdfExporter.sharePdf(
                    context = context,
                    document = doc,
                    model = model,
                    quality = doc.style.pdfQuality,
                    showAnswerKey = showAnswerKey
                )
            }
            _uiState.update { it.copy(isExportingPdf = false) }
            res.onFailure {
                showMessage("تعذّر مشاركة ملف PDF: ${it.localizedMessage ?: ""}")
            }
        }
    }

    fun printCurrent(
        context: android.content.Context,
        model: ExamModelType = _uiState.value.activeModel,
        showAnswerKey: Boolean = false
    ) {
        val doc = _uiState.value.document
        runCatching {
            ExamPdfExporter.printExam(context, doc, model, showAnswerKey)
        }.onFailure {
            showMessage("تعذّر فتح خدمة الطباعة")
        }
    }
}
