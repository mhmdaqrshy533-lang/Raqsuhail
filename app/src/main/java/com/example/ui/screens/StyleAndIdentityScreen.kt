package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExamDocument
import com.example.data.ExamFontChoice
import com.example.data.ExamModelType
import com.example.data.ExamStyle
import com.example.data.ExamThemeId
import com.example.data.PdfQualityMode
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioNavy
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.StudioTealDark

@Composable
fun StyleAndIdentityScreen(
    document: ExamDocument,
    activeModel: ExamModelType,
    savedCount: Int,
    onSelectTheme: (ExamThemeId) -> Unit,
    onUpdateStyle: ((ExamStyle) -> ExamStyle) -> Unit,
    onPickLogo: () -> Unit,
    onClearLogo: () -> Unit,
    onPickWatermark: () -> Unit,
    onClearWatermark: () -> Unit,
    onPickCustomFont: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onOpenSavedExams: () -> Unit,
    onResetDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = document.style
    val currentTheme = document.effectiveThemeFor(activeModel)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurfaceVariant),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(title = "القوالب الرسمية العشرة (النشط حالياً: ${currentTheme.nameAr})") {
                ToggleRow(
                    label = "تلوين تلقائي مستقل لكل نموذج (أ / ب)",
                    checked = style.autoThemePerModel,
                    onCheckedChange = { c -> onUpdateStyle { it.copy(autoThemePerModel = c) } }
                )
                Text(
                    text = if (style.autoThemePerModel) {
                        "أنت الآن تعدّل قالب ${activeModel.labelAr} بشكل مستقل."
                    } else {
                        "القالب المختار يُطبق مباشرة على النموذجين (أ) و(ب) معاً."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF475569)
                )
                Spacer(Modifier.height(2.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamThemeId.entries.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { theme ->
                                val selected = currentTheme == theme
                                ThemeSwatchCard(
                                    theme = theme,
                                    selected = selected,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSelectTheme(theme) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = "الخطوط والطباعة العربية") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExamFontChoice.entries.forEach { choice ->
                        val enabled = choice != ExamFontChoice.CUSTOM || !style.customFontPath.isNullOrBlank()
                        FilterChip(
                            selected = style.fontChoice == choice,
                            onClick = {
                                if (enabled) {
                                    onUpdateStyle { it.copy(fontChoice = choice) }
                                } else {
                                    onPickCustomFont()
                                }
                            },
                            label = {
                                Text(
                                    text = when (choice) {
                                        ExamFontChoice.CAIRO -> "Cairo"
                                        ExamFontChoice.AMIRI -> "Amiri"
                                        ExamFontChoice.CUSTOM -> "مخصص"
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }
                OutlinedButton(
                    onClick = onPickCustomFont,
                    modifier = Modifier.fillMaxWidth().testTag("import_font_btn")
                ) {
                    Icon(Icons.Outlined.FontDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = style.customFontName?.let { "خط مستورد: $it (تغيير)" }
                            ?: "استيراد خط عربي محلي (.ttf / .otf)"
                    )
                }

                Text(
                    text = "حجم الخط النسبي داخل الورقة: ${(style.fontSizeScale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioNavy
                )
                Slider(
                    value = style.fontSizeScale,
                    onValueChange = { v -> onUpdateStyle { it.copy(fontSizeScale = v) } },
                    valueRange = 0.85f..1.20f
                )

                Text(
                    text = "هوامش صفحة A4 الجانبية: ${style.pageMarginMm.toInt()} مم",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioNavy
                )
                Slider(
                    value = style.pageMarginMm,
                    onValueChange = { v -> onUpdateStyle { it.copy(pageMarginMm = v) } },
                    valueRange = 8f..20f
                )
            }
        }

        item {
            SectionCard(title = "شعار المدرسة والعلامة المائية") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPickLogo,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioNavy, contentColor = Color.White),
                        modifier = Modifier.weight(1f).testTag("pick_logo_btn")
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (style.logoPath != null) "تغيير شعار المدرسة" else "رفع شعار المدرسة")
                    }
                    if (style.logoPath != null) {
                        IconButton(onClick = onClearLogo) {
                            Icon(Icons.Outlined.Delete, contentDescription = "إزالة الشعار", tint = StudioDanger)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onPickWatermark,
                        modifier = Modifier.weight(1f).testTag("pick_watermark_btn")
                    ) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (style.watermarkPath != null) "تغيير العلامة المائية" else "رفع علامة مائية")
                    }
                    if (style.watermarkPath != null) {
                        IconButton(onClick = onClearWatermark) {
                            Icon(Icons.Outlined.Delete, contentDescription = "إزالة العلامة المائية", tint = StudioDanger)
                        }
                    }
                }

                ToggleRow(
                    label = "إظهار العلامة المائية في الخلفية",
                    checked = style.showWatermark,
                    onCheckedChange = { c -> onUpdateStyle { it.copy(showWatermark = c) } }
                )
                Text(
                    text = "شفافية العلامة المائية: ${(style.watermarkOpacity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioNavy
                )
                Slider(
                    value = style.watermarkOpacity,
                    onValueChange = { v -> onUpdateStyle { it.copy(watermarkOpacity = v) } },
                    valueRange = 0.04f..0.28f
                )
            }
        }

        item {
            SectionCard(title = "جودة وضغط تصدير PDF الملون") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PdfQualityMode.entries.forEach { mode ->
                        val selected = style.pdfQuality == mode
                        Surface(
                            color = if (selected) StudioTealDark.copy(alpha = 0.1f) else Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (selected) StudioTealDark else StudioBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateStyle { it.copy(pdfQuality = mode) } }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = mode.labelAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) StudioTealDark else StudioNavy
                                )
                                if (selected) {
                                    Icon(Icons.Outlined.Check, contentDescription = null, tint = StudioTealDark, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionCard(title = "المشاريع المحفوظة والنسخ الاحتياطي (.raq.json)") {
                OutlinedButton(
                    onClick = onOpenSavedExams,
                    modifier = Modifier.fillMaxWidth().testTag("open_saved_exams_btn")
                ) {
                    Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("مكتبة الامتحانات المحفوظة ($savedCount)")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onExportJson,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioNavy, contentColor = Color.White),
                        modifier = Modifier.weight(1f).testTag("export_json_btn")
                    ) {
                        Icon(Icons.Outlined.SaveAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تصدير JSON", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        modifier = Modifier.weight(1f).testTag("import_json_btn")
                    ) {
                        Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("استيراد JSON", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedButton(
                    onClick = onResetDefault,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("استعادة نموذج مدرسة اليرموك الافتراضي")
                }
            }
        }
    }
}

@Composable
private fun ThemeSwatchCard(
    theme: ExamThemeId,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(if (selected) 2.2.dp else 1.dp, if (selected) theme.primaryColor else StudioBorder),
        modifier = modifier
            .testTag("theme_${theme.cssId}")
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(theme.headerGradStartHex), Color(theme.headerGradEndHex))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(theme.accentColor)
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 6.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "مُختار",
                            tint = theme.primaryColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            Text(
                text = "${theme.indexNumber}. ${theme.nameAr}",
                style = MaterialTheme.typography.labelMedium,
                color = StudioNavy,
                maxLines = 1
            )
            Text(
                text = theme.shortNoteAr,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B),
                maxLines = 1
            )
        }
    }
}
