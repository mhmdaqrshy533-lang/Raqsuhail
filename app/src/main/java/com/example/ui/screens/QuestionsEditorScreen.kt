package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ARABIC_OPTION_LETTERS
import com.example.data.ExamDocument
import com.example.data.ExamQuestion
import com.example.data.McqItem
import com.example.data.QuestionKind
import com.example.data.SubQuestionItem
import com.example.data.TrueFalseItem
import com.example.data.arabicQuestionOrdinal
import com.example.data.formatMarksAr
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioNavy
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.StudioTealDark
import com.example.ui.theme.StudioWarning
import com.example.ui.theme.StudioWarningBg

@Composable
fun QuestionsEditorScreen(
    document: ExamDocument,
    onAddQuestion: (QuestionKind) -> Unit,
    onUpdateQuestion: (String, (ExamQuestion) -> ExamQuestion) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onDuplicateQuestion: (String) -> Unit,
    onMoveQuestion: (String, Int) -> Unit,
    onAddTfItem: (String) -> Unit,
    onAddMcqItem: (String) -> Unit,
    onAddSubQuestion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedId by remember { mutableStateOf<String?>(document.questions.firstOrNull()?.id) }
    var showAddMenu by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(StudioSurfaceVariant)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Live Total Marks Summary Header
            val hasMismatch = document.hasMarksMismatch
            Surface(
                color = if (hasMismatch) StudioWarningBg else StudioSuccessBg,
                border = BorderStroke(1.dp, if (hasMismatch) StudioWarning.copy(alpha = 0.4f) else StudioSuccess.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (hasMismatch) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (hasMismatch) StudioWarning else StudioSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "مجموع الدرجات: ${document.computedTotalMarks.trimZero()} / ${document.metadata.targetTotalMarks.trimZero()}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (hasMismatch) StudioWarning else StudioSuccess
                            )
                            Text(
                                text = if (hasMismatch) {
                                    "يوجد فرق بمقدار ${kotlin.math.abs(document.computedTotalMarks - document.metadata.targetTotalMarks).trimZero()} درجة عن المحدد في بيانات الورقة"
                                } else {
                                    "عدد الأسئلة: ${document.questions.size} سؤالاً — الدرجات متطابقة تماماً"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasMismatch) StudioWarning else StudioSuccess
                            )
                        }
                    }

                    Box {
                        Button(
                            onClick = { showAddMenu = true },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioNavy, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("add_question_top_btn")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("سؤال جديد", style = MaterialTheme.typography.labelMedium)
                        }
                        DropdownMenu(
                            expanded = showAddMenu,
                            onDismissRequest = { showAddMenu = false }
                        ) {
                            QuestionKind.entries.forEach { kind ->
                                DropdownMenuItem(
                                    text = { Text(kind.labelAr, style = MaterialTheme.typography.bodyMedium) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.PostAdd, contentDescription = null, tint = StudioNavy)
                                    },
                                    onClick = {
                                        showAddMenu = false
                                        onAddQuestion(kind)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (document.questions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FormatListBulleted,
                        contentDescription = null,
                        tint = StudioNavy.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "بنك الأسئلة فارغ حالياً",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioNavy
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "اضغط على «سؤال جديد» لإضافة أسئلة صح/خطأ أو اختيار من متعدد أو مقالي أو أبيات شعرية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF475569)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = document.questions,
                        key = { _, q -> q.id }
                    ) { index, q ->
                        val isExpanded = expandedId == q.id
                        QuestionEditorCard(
                            index = index,
                            totalCount = document.questions.size,
                            question = q,
                            isExpanded = isExpanded,
                            onToggleExpand = {
                                expandedId = if (isExpanded) null else q.id
                            },
                            onUpdate = { transform -> onUpdateQuestion(q.id, transform) },
                            onDelete = { onDeleteQuestion(q.id) },
                            onDuplicate = { onDuplicateQuestion(q.id) },
                            onMoveUp = { onMoveQuestion(q.id, -1) },
                            onMoveDown = { onMoveQuestion(q.id, 1) },
                            onAddTfItem = { onAddTfItem(q.id) },
                            onAddMcqItem = { onAddMcqItem(q.id) },
                            onAddSubQuestion = { onAddSubQuestion(q.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionEditorCard(
    index: Int,
    totalCount: Int,
    question: ExamQuestion,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onUpdate: ((ExamQuestion) -> ExamQuestion) -> Unit,
    onDelete: () -> Unit,
    onDuplicate: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onAddTfItem: () -> Unit,
    onAddMcqItem: () -> Unit,
    onAddSubQuestion: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(if (isExpanded) 1.5.dp else 1.dp, if (isExpanded) StudioNavy else StudioBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isExpanded) StudioNavy else Color(0xFFF8FAFC))
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = arabicQuestionOrdinal(index),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isExpanded) Color.White else StudioNavy
                        )
                        Surface(
                            color = if (isExpanded) StudioGold else StudioNavy.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = question.kind.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isExpanded) Color.Black else StudioNavy,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (question.pageBreakBefore) {
                            Surface(
                                color = StudioTealDark,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "بداية صفحة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    val previewText = question.title.ifBlank { question.prompt.ifBlank { question.poemVerse } }
                    if (previewText.isNotBlank() && !isExpanded) {
                        Text(
                            text = previewText.replace("\n", " "),
                            maxLines = 1,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (question.showMarksLabel && question.marks > 0f) {
                        Text(
                            text = formatMarksAr(question.marks),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isExpanded) StudioGold else StudioTealDark,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (isExpanded) "طي" else "توسيع",
                        tint = if (isExpanded) Color.White else StudioNavy
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Action Bar (Move Up/Down, Duplicate, Delete)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            IconButton(onClick = onMoveUp, enabled = index > 0) {
                                Icon(Icons.Outlined.ArrowUpward, contentDescription = "تحريك للأعلى", modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = onMoveDown, enabled = index < totalCount - 1) {
                                Icon(Icons.Outlined.ArrowDownward, contentDescription = "تحريك للأسفل", modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = onDuplicate) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "نسخ السؤال", modifier = Modifier.size(20.dp))
                            }
                        }
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Outlined.Delete, contentDescription = "حذف السؤال", tint = StudioDanger, modifier = Modifier.size(20.dp))
                        }
                    }

                    // Common Fields: Title & Marks
                    OutlinedTextField(
                        value = question.title,
                        onValueChange = { v -> onUpdate { it.copy(title = v) } },
                        label = { Text("رأس السؤال (اختياري)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 2
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        var marksInput by remember(question.id, question.marks) {
                            mutableStateOf(question.marks.trimZero())
                        }
                        OutlinedTextField(
                            value = marksInput,
                            onValueChange = { v ->
                                marksInput = v
                                val parsed = v.toFloatOrNull()
                                if (parsed != null && parsed >= 0f) {
                                    onUpdate { it.copy(marks = parsed) }
                                }
                            },
                            label = { Text("الدرجة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.width(100.dp),
                            singleLine = true
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Switch(
                                checked = question.showMarksLabel,
                                onCheckedChange = { c -> onUpdate { it.copy(showMarksLabel = c) } }
                            )
                            Text("إظهار الدرجة", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("بدء السؤال من صفحة جديدة (فاصل صفحات)", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = question.pageBreakBefore,
                            onCheckedChange = { c -> onUpdate { it.copy(pageBreakBefore = c) } }
                        )
                    }

                    HorizontalDivider(color = StudioBorder)

                    // Type-specific Editor
                    when (question.kind) {
                        QuestionKind.TRUE_FALSE -> {
                            question.tfItems.forEachIndexed { tIdx, item ->
                                TrueFalseItemEditor(
                                    index = tIdx,
                                    item = item,
                                    onUpdate = { updatedItem ->
                                        onUpdate { q ->
                                            q.copy(tfItems = q.tfItems.map { if (it.id == item.id) updatedItem else it })
                                        }
                                    },
                                    onDelete = {
                                        onUpdate { q ->
                                            q.copy(tfItems = q.tfItems.filterNot { it.id == item.id })
                                        }
                                    }
                                )
                            }
                            OutlinedButton(onClick = onAddTfItem, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إضافة عبارة (ص / خ)")
                            }
                            OutlinedTextField(
                                value = question.modelAnswer,
                                onValueChange = { v -> onUpdate { it.copy(modelAnswer = v) } },
                                label = { Text("ملاحظة التصحيح لمفتاح الإجابة (اختياري)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        QuestionKind.MCQ -> {
                            question.mcqItems.forEachIndexed { mIdx, item ->
                                McqItemEditor(
                                    index = mIdx,
                                    item = item,
                                    onUpdate = { updatedItem ->
                                        onUpdate { q ->
                                            q.copy(mcqItems = q.mcqItems.map { if (it.id == item.id) updatedItem else it })
                                        }
                                    },
                                    onDelete = {
                                        onUpdate { q ->
                                            q.copy(mcqItems = q.mcqItems.filterNot { it.id == item.id })
                                        }
                                    }
                                )
                            }
                            OutlinedButton(onClick = onAddMcqItem, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إضافة فقرة اختيار من متعدد")
                            }
                        }

                        QuestionKind.FILL_SUB -> {
                            OutlinedTextField(
                                value = question.prompt,
                                onValueChange = { v -> onUpdate { it.copy(prompt = v) } },
                                label = { Text("نص السؤال أو جملة الإكمال") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                            OutlinedTextField(
                                value = question.modelAnswer,
                                onValueChange = { v -> onUpdate { it.copy(modelAnswer = v) } },
                                label = { Text("نموذج الإكمال (يظهر في مفتاح الإجابة)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            question.subQuestions.forEach { sub ->
                                SubQuestionEditor(
                                    sub = sub,
                                    onUpdate = { updated ->
                                        onUpdate { q ->
                                            q.copy(subQuestions = q.subQuestions.map { if (it.id == sub.id) updated else it })
                                        }
                                    },
                                    onDelete = {
                                        onUpdate { q ->
                                            q.copy(subQuestions = q.subQuestions.filterNot { it.id == sub.id })
                                        }
                                    }
                                )
                            }
                            OutlinedButton(onClick = onAddSubQuestion, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إضافة سؤال فرعي (أ / ب / ج...)")
                            }
                        }

                        QuestionKind.POEM_VERSE -> {
                            OutlinedTextField(
                                value = question.poemVerse,
                                onValueChange = { v -> onUpdate { it.copy(poemVerse = v) } },
                                label = { Text("البيت الشعري أو النص الاستشهادي") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                            OutlinedTextField(
                                value = question.prompt,
                                onValueChange = { v -> onUpdate { it.copy(prompt = v) } },
                                label = { Text("المطلوب من الطالب") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            AnswerLinesStepper(
                                count = question.answerLinesCount,
                                onChange = { c -> onUpdate { it.copy(answerLinesCount = c) } }
                            )
                            OutlinedTextField(
                                value = question.modelAnswer,
                                onValueChange = { v -> onUpdate { it.copy(modelAnswer = v) } },
                                label = { Text("الإجابة النموذجية") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                        }

                        QuestionKind.ESSAY -> {
                            OutlinedTextField(
                                value = question.prompt,
                                onValueChange = { v -> onUpdate { it.copy(prompt = v) } },
                                label = { Text("نص السؤال المقالي / الإعراب / التصويب") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                            AnswerLinesStepper(
                                count = question.answerLinesCount,
                                onChange = { c -> onUpdate { it.copy(answerLinesCount = c) } }
                            )
                            OutlinedTextField(
                                value = question.modelAnswer,
                                onValueChange = { v -> onUpdate { it.copy(modelAnswer = v) } },
                                label = { Text("الإجابة النموذجية") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrueFalseItemEditor(
    index: Int,
    item: TrueFalseItem,
    onUpdate: (TrueFalseItem) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = item.text,
                    onValueChange = { onUpdate(item.copy(text = it)) },
                    label = { Text("العبارة ${index + 1}") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "حذف العبارة", tint = StudioDanger, modifier = Modifier.size(18.dp))
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("الإجابة الصحيحة:", style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569))
                AnswerPill(
                    label = "ص (صحيحة)",
                    selected = item.correctAnswer,
                    selectedColor = StudioSuccess,
                    onClick = { onUpdate(item.copy(correctAnswer = true)) }
                )
                AnswerPill(
                    label = "خ (خاطئة)",
                    selected = !item.correctAnswer,
                    selectedColor = StudioDanger,
                    onClick = { onUpdate(item.copy(correctAnswer = false)) }
                )
            }
        }
    }
}

@Composable
private fun McqItemEditor(
    index: Int,
    item: McqItem,
    onUpdate: (McqItem) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = item.prompt,
                    onValueChange = { onUpdate(item.copy(prompt = it)) },
                    label = { Text("الفقرة ${index + 1}") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "حذف الفقرة", tint = StudioDanger, modifier = Modifier.size(18.dp))
                }
            }

            item.options.forEachIndexed { oIdx, optText ->
                val isCorrect = item.correctOptionIndex == oIdx
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = if (isCorrect) StudioSuccess else Color.White,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, if (isCorrect) StudioSuccess else StudioNavy),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onUpdate(item.copy(correctOptionIndex = oIdx)) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ARABIC_OPTION_LETTERS.getOrElse(oIdx) { "${oIdx + 1}" },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCorrect) Color.White else StudioNavy
                            )
                        }
                    }
                    OutlinedTextField(
                        value = optText,
                        onValueChange = { newVal ->
                            val newOpts = item.options.toMutableList()
                            newOpts[oIdx] = newVal
                            onUpdate(item.copy(options = newOpts))
                        },
                        label = { Text(if (isCorrect) "خيار صحيح" else "خيار ${ARABIC_OPTION_LETTERS.getOrElse(oIdx) { "" }}") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (item.options.size < 6) {
                    OutlinedButton(onClick = { onUpdate(item.copy(options = item.options + "خيار جديد")) }) {
                        Text("+ خيار", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (item.options.size > 2) {
                    OutlinedButton(onClick = {
                        val trimmed = item.options.dropLast(1)
                        onUpdate(
                            item.copy(
                                options = trimmed,
                                correctOptionIndex = item.correctOptionIndex.coerceAtMost(trimmed.lastIndex)
                            )
                        )
                    }) {
                        Text("− حذف الأخير", style = MaterialTheme.typography.labelSmall, color = StudioDanger)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubQuestionEditor(
    sub: SubQuestionItem,
    onUpdate: (SubQuestionItem) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = sub.label,
                    onValueChange = { onUpdate(sub.copy(label = it)) },
                    label = { Text("الرمز") },
                    singleLine = true,
                    modifier = Modifier.width(64.dp)
                )
                OutlinedTextField(
                    value = sub.prompt,
                    onValueChange = { onUpdate(sub.copy(prompt = it)) },
                    label = { Text("السؤال الفرعي") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "حذف الفرعي", tint = StudioDanger, modifier = Modifier.size(18.dp))
                }
            }
            OutlinedTextField(
                value = sub.modelAnswer,
                onValueChange = { onUpdate(sub.copy(modelAnswer = it)) },
                label = { Text("الإجابة النموذجية") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Switch(checked = sub.inlineAnswer, onCheckedChange = { onUpdate(sub.copy(inlineAnswer = it)) })
                Text("خط إجابة بجانب السؤال في نفس السطر", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun AnswerLinesStepper(count: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("عدد أسطر الإجابة المنقطة:", style = MaterialTheme.typography.bodySmall)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = { onChange((count - 1).coerceAtLeast(0)) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) { Text("−") }
            Text("$count سطر", style = MaterialTheme.typography.titleSmall, color = StudioNavy)
            OutlinedButton(
                onClick = { onChange((count + 1).coerceAtMost(10)) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) { Text("+") }
        }
    }
}

@Composable
private fun AnswerPill(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) selectedColor else Color.White,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (selected) selectedColor else StudioBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else StudioNavy,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

private fun Float.trimZero(): String =
    if (kotlin.math.abs(this - this.toInt()) < 0.01f) this.toInt().toString()
    else String.format(java.util.Locale.US, "%.1f", this)
