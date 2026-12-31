package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.RaqeemTool
import com.example.data.SavedExamSummary
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioNavy
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.StudioTealDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun RaqeemTool.icon(): ImageVector = when (this) {
    RaqeemTool.EXAM_BUILDER -> Icons.Outlined.Assignment
    RaqeemTool.GRADE_SHEETS -> Icons.Outlined.TableChart
    RaqeemTool.LESSON_PLANS -> Icons.Outlined.AutoStories
    RaqeemTool.CERTIFICATES -> Icons.Outlined.WorkspacePremium
    RaqeemTool.OMR_SHEETS -> Icons.Outlined.GridOn
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsMenuSheet(
    activeTool: RaqeemTool,
    onSelectTool: (RaqeemTool) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "أدوات محرر الرَّقيم التربوي",
                style = MaterialTheme.typography.headlineSmall,
                color = StudioNavy
            )
            Text(
                text = "منظومة معيارية متكاملة لإدارة المستندات المدرسية — الوحدة المفعّلة حالياً: منشئ الامتحانات.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569)
            )
            Spacer(Modifier.height(4.dp))

            RaqeemTool.entries.forEach { tool ->
                val selected = tool == activeTool
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) StudioNavy.copy(alpha = 0.06f) else Color(0xFFF8FAFC),
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) StudioNavy else StudioBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tool_${tool.id}")
                        .clickable { onSelectTool(tool) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (tool.isReady) StudioNavy else Color(0xFFE2E8F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tool.icon(),
                                contentDescription = null,
                                tint = if (tool.isReady) StudioGold else Color(0xFF475569),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tool.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StudioNavy
                                )
                                Surface(
                                    color = if (tool.isReady) StudioSuccessBg else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (tool.isReady) "مفعّلة" else "قيد التطوير",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (tool.isReady) StudioSuccess else Color(0xFF475569),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = tool.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF475569)
                            )
                        }
                        if (selected) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = StudioTealDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpcomingToolPlaceholderScreen(
    tool: RaqeemTool,
    onReturnToExamBuilder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceVariant)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = StudioNavy,
            modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = tool.icon(),
                    contentDescription = null,
                    tint = StudioGold,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = tool.titleAr,
            style = MaterialTheme.typography.headlineSmall,
            color = StudioNavy
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = tool.subtitleAr,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF475569)
        )
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "بنية معيارية جاهزة للتوسعة",
                    style = MaterialTheme.typography.titleSmall,
                    color = StudioNavy
                )
                Text(
                    text = "تستفيد هذه الوحدة مستقبلاً من نفس محرك القوالب العشرة، الخطوط العربية المستوردة، شعار المدرسة، العلامة المائية، ومحرك طباعة وتصدير PDF الملون بدون أي تعديل على البيانات الحالية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onReturnToExamBuilder,
            colors = ButtonDefaults.buttonColors(containerColor = StudioNavy, contentColor = Color.White),
            modifier = Modifier.testTag("return_exam_builder_btn")
        ) {
            Text("العودة إلى منشئ الامتحانات")
        }
    }
}

@Composable
fun SavedExamsDialog(
    exams: List<SavedExamSummary>,
    activeExamId: String,
    onOpenExam: (String) -> Unit,
    onDeleteExam: (String) -> Unit,
    onCreateNewCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    val formatter = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("مكتبة الامتحانات المحفوظة محلياً", style = MaterialTheme.typography.titleMedium, color = StudioNavy)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onCreateNewCopy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("إنشاء نسخة مستقلة جديدة")
                }

                if (exams.isEmpty()) {
                    Text("لا توجد امتحانات محفوظة بعد.", style = MaterialTheme.typography.bodySmall)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().height(260.dp)
                    ) {
                        items(exams, key = { it.id }) { exam ->
                            val isCurrent = exam.id == activeExamId
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) StudioSuccessBg else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (isCurrent) StudioSuccess else StudioBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenExam(exam.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Description,
                                            contentDescription = null,
                                            tint = if (isCurrent) StudioSuccess else StudioNavy,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = exam.title.ifBlank { exam.subject },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = StudioNavy,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${exam.subject} • ${exam.grade} • ${formatter.format(Date(exam.updatedAt))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF475569)
                                            )
                                        }
                                    }
                                    if (!isCurrent) {
                                        IconButton(onClick = { onDeleteExam(exam.id) }) {
                                            Icon(
                                                Icons.Outlined.Delete,
                                                contentDescription = "حذف الامتحان",
                                                tint = StudioDanger,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}
