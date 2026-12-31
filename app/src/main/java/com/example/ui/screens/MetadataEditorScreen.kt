package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ExamMetadata
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioNavy
import com.example.ui.theme.StudioSurfaceVariant

@Composable
fun MetadataEditorScreen(
    metadata: ExamMetadata,
    onUpdateMetadata: ((ExamMetadata) -> ExamMetadata) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceVariant),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(title = "الترويسة الرسمية والجهة التربوية (موحدة للنموذجين أ / ب)") {
                OutlinedTextField(
                    value = metadata.country,
                    onValueChange = { v -> onUpdateMetadata { it.copy(country = v) } },
                    label = { Text("الدولة") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = metadata.ministry,
                    onValueChange = { v -> onUpdateMetadata { it.copy(ministry = v) } },
                    label = { Text("الوزارة") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = metadata.governorate,
                    onValueChange = { v -> onUpdateMetadata { it.copy(governorate = v) } },
                    label = { Text("المحافظة / مكتب التربية") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = metadata.directorate,
                    onValueChange = { v -> onUpdateMetadata { it.copy(directorate = v) } },
                    label = { Text("المديرية / إدارة التربية") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = metadata.schoolName,
                    onValueChange = { v -> onUpdateMetadata { it.copy(schoolName = v) } },
                    label = { Text("اسم المدرسة") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = metadata.controlCommittee,
                    onValueChange = { v -> onUpdateMetadata { it.copy(controlCommittee = v) } },
                    label = { Text("اللجنة / الكنترول") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        item {
            SectionCard(title = "بيانات الامتحان والدرجة الكلية") {
                OutlinedTextField(
                    value = metadata.examTitle,
                    onValueChange = { v -> onUpdateMetadata { it.copy(examTitle = v) } },
                    label = { Text("عنوان الامتحان") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = metadata.subject,
                        onValueChange = { v -> onUpdateMetadata { it.copy(subject = v) } },
                        label = { Text("المادة") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = metadata.grade,
                        onValueChange = { v -> onUpdateMetadata { it.copy(grade = v) } },
                        label = { Text("الصف") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = metadata.academicYear,
                        onValueChange = { v -> onUpdateMetadata { it.copy(academicYear = v) } },
                        label = { Text("العام الدراسي") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    var targetInput by remember(metadata.targetTotalMarks) {
                        mutableStateOf(
                            if (kotlin.math.abs(metadata.targetTotalMarks - metadata.targetTotalMarks.toInt()) < 0.01f)
                                metadata.targetTotalMarks.toInt().toString()
                            else metadata.targetTotalMarks.toString()
                        )
                    }
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { v ->
                            targetInput = v
                            v.toFloatOrNull()?.let { parsed ->
                                onUpdateMetadata { it.copy(targetTotalMarks = parsed.coerceAtLeast(0f)) }
                            }
                        },
                        label = { Text("الدرجة الكلية") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = metadata.duration,
                        onValueChange = { v -> onUpdateMetadata { it.copy(duration = v) } },
                        label = { Text("الزمن") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = metadata.session,
                        onValueChange = { v -> onUpdateMetadata { it.copy(session = v) } },
                        label = { Text("الفترة") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        }

        item {
            SectionCard(title = "التنبيهات ورسالة الختام") {
                ToggleRow(
                    label = "إظهار شريط التنبيه ضد الغش",
                    checked = metadata.showAntiCheat,
                    onCheckedChange = { c -> onUpdateMetadata { it.copy(showAntiCheat = c) } }
                )
                OutlinedTextField(
                    value = metadata.antiCheatNotice,
                    onValueChange = { v -> onUpdateMetadata { it.copy(antiCheatNotice = v) } },
                    label = { Text("نص تنبيه المراقبة") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                OutlinedTextField(
                    value = metadata.bismillahNote,
                    onValueChange = { v -> onUpdateMetadata { it.copy(bismillahNote = v) } },
                    label = { Text("عبارة التوجيه أعلى الأسئلة") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = metadata.modelBNote,
                    onValueChange = { v -> onUpdateMetadata { it.copy(modelBNote = v) } },
                    label = { Text("ملاحظة النموذج (ب)") },
                    modifier = Modifier.fillMaxWidth()
                )
                ToggleRow(
                    label = "إظهار الرسالة التحفيزية في الصفحة الأخيرة",
                    checked = metadata.showClosingBanner,
                    onCheckedChange = { c -> onUpdateMetadata { it.copy(showClosingBanner = c) } }
                )
                OutlinedTextField(
                    value = metadata.closingBanner,
                    onValueChange = { v -> onUpdateMetadata { it.copy(closingBanner = v) } },
                    label = { Text("نص رسالة الختام") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        }

        item {
            SectionCard(title = "التواقيع والاعتمادات") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = metadata.teacherTitle,
                        onValueChange = { v -> onUpdateMetadata { it.copy(teacherTitle = v) } },
                        label = { Text("صفة 1") },
                        modifier = Modifier.weight(0.4f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = metadata.teacherName,
                        onValueChange = { v -> onUpdateMetadata { it.copy(teacherName = v) } },
                        label = { Text("الاسم") },
                        modifier = Modifier.weight(0.6f),
                        singleLine = true
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = metadata.controlHeadTitle,
                        onValueChange = { v -> onUpdateMetadata { it.copy(controlHeadTitle = v) } },
                        label = { Text("صفة 2") },
                        modifier = Modifier.weight(0.4f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = metadata.controlHeadName,
                        onValueChange = { v -> onUpdateMetadata { it.copy(controlHeadName = v) } },
                        label = { Text("الاسم") },
                        modifier = Modifier.weight(0.6f),
                        singleLine = true
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = metadata.principalTitle,
                        onValueChange = { v -> onUpdateMetadata { it.copy(principalTitle = v) } },
                        label = { Text("صفة 3") },
                        modifier = Modifier.weight(0.4f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = metadata.principalName,
                        onValueChange = { v -> onUpdateMetadata { it.copy(principalName = v) } },
                        label = { Text("الاسم") },
                        modifier = Modifier.weight(0.6f),
                        singleLine = true
                    )
                }
                ToggleRow(
                    label = "إظهار التوقيع الجانبي العمودي",
                    checked = metadata.showEdgeSignature,
                    onCheckedChange = { c -> onUpdateMetadata { it.copy(showEdgeSignature = c) } }
                )
                OutlinedTextField(
                    value = metadata.edgeSignature,
                    onValueChange = { v -> onUpdateMetadata { it.copy(edgeSignature = v) } },
                    label = { Text("التوقيع الجانبي") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = metadata.footerCredit,
                    onValueChange = { v -> onUpdateMetadata { it.copy(footerCredit = v) } },
                    label = { Text("تذييل الصفحة الأخيرة") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
internal fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = StudioNavy
            )
            content()
        }
    }
}

@Composable
internal fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioNavy,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
