package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ARABIC_OPTION_LETTERS
import com.example.data.ExamDocument
import com.example.data.ExamModelType
import com.example.data.ModelGenerator
import com.example.data.QuestionKind
import com.example.data.arabicQuestionOrdinal
import com.example.data.formatMarksAr
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioNavy
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.StudioTeal

@Composable
fun AnswerKeyScreen(
    document: ExamDocument,
    activeModel: ExamModelType,
    isExportingPdf: Boolean,
    onSwitchModel: (ExamModelType) -> Unit,
    onSaveAnswerKeyPdf: () -> Unit,
    onShareAnswerKeyPdf: () -> Unit,
    onPrintAnswerKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showA4Sheet by remember { mutableStateOf(false) }

    if (showA4Sheet) {
        Column(modifier = modifier.fillMaxSize()) {
            Surface(color = StudioSuccessBg, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "معاينة ورقة الإجابة النموذجية (${activeModel.labelAr})",
                        style = MaterialTheme.typography.labelLarge,
                        color = StudioSuccess
                    )
                    OutlinedButton(
                        onClick = { showA4Sheet = false },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("عرض البطاقات", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            ExamPreviewScreen(
                document = document,
                activeModel = activeModel,
                isExportingPdf = isExportingPdf,
                showAnswerKey = true,
                onSwitchModel = onSwitchModel,
                onShuffleB = {},
                onReverseB = {},
                onResetOrder = {},
                onToggleShuffleMcqOptions = {},
                onSavePdf = onSaveAnswerKeyPdf,
                onSharePdf = onShareAnswerKeyPdf,
                onPrint = onPrintAnswerKey,
                modifier = Modifier.weight(1f)
            )
        }
        return
    }

    val variant = remember(document, activeModel) {
        ModelGenerator.generateVariant(document, activeModel)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceVariant)
    ) {
        // Header strip
        Surface(color = StudioNavy, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.FactCheck,
                            contentDescription = null,
                            tint = StudioGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "مفتاح الإجابة ونموذج التصحيح",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "يتحدث تلقائياً عند خلط النموذج (ب) أو خيارات الاختياري",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = activeModel == ExamModelType.MODEL_A,
                        onClick = { onSwitchModel(ExamModelType.MODEL_A) },
                        label = { Text("النموذج (أ)") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.08f),
                            labelColor = Color.White,
                            selectedContainerColor = StudioGold,
                            selectedLabelColor = Color.Black
                        ),
                        border = null
                    )
                    FilterChip(
                        selected = activeModel == ExamModelType.MODEL_B,
                        onClick = { onSwitchModel(ExamModelType.MODEL_B) },
                        label = { Text("النموذج (ب)") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.08f),
                            labelColor = Color.White,
                            selectedContainerColor = StudioTeal,
                            selectedLabelColor = Color(0xFF042F2E)
                        ),
                        border = null
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { showA4Sheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = StudioNavy),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("preview_answer_key_a4_btn")
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("معاينة A4", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSaveAnswerKeyPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = Color(0xFF042F2E)),
                        modifier = Modifier.weight(1f).testTag("export_answer_key_pdf_btn")
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("تصدير PDF للإجابة", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onPrintAnswerKey,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioGold, contentColor = Color.Black),
                        modifier = Modifier.weight(1f).testTag("print_answer_key_btn")
                    ) {
                        Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("طباعة الإجابة", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(variant.questions, key = { idx, q -> "${activeModel.name}_${idx}_${q.id}" }) { idx, q ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${arabicQuestionOrdinal(idx)} (${q.kind.shortLabel})",
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioNavy
                            )
                            if (q.marks > 0f) {
                                Text(
                                    text = formatMarksAr(q.marks),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioSuccess
                                )
                            }
                        }

                        when (q.kind) {
                            QuestionKind.TRUE_FALSE -> {
                                q.tfItems.forEachIndexed { tIdx, item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${tIdx + 1}. ${item.text}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioNavy,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )
                                        Surface(
                                            color = if (item.correctAnswer) StudioSuccess else StudioDanger,
                                            shape = CircleShape,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = if (item.correctAnswer) "ص" else "خ",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            QuestionKind.MCQ -> {
                                q.mcqItems.forEachIndexed { mIdx, item ->
                                    val letter = ARABIC_OPTION_LETTERS.getOrElse(item.correctOptionIndex) { "?" }
                                    val optText = item.options.getOrElse(item.correctOptionIndex) { "" }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${mIdx + 1}- ${item.prompt}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioNavy,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )
                                        Surface(
                                            color = StudioSuccessBg,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, StudioSuccess)
                                        ) {
                                            Text(
                                                text = "($letter) $optText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StudioSuccess,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            QuestionKind.FILL_SUB -> {
                                if (q.modelAnswer.isNotBlank()) {
                                    Text(
                                        text = "الإكمال: ${q.modelAnswer}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StudioSuccess
                                    )
                                }
                                q.subQuestions.forEach { sub ->
                                    Text(
                                        text = "${sub.label}- ${sub.prompt}\n← ${sub.modelAnswer.ifBlank { "لم تُحدد إجابة نموذجية بعد" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (sub.modelAnswer.isNotBlank()) StudioNavy else Color(0xFF64748B)
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = q.modelAnswer.ifBlank { "لم تُضف إجابة نموذجية في محرر الأسئلة." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (q.modelAnswer.isNotBlank()) StudioSuccess else Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
