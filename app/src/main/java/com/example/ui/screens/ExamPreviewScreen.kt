package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExamDocument
import com.example.data.ExamModelType
import com.example.data.ExamPageSlice
import com.example.data.RenderedExamVariant
import com.example.data.formatMarksAr
import com.example.pdf.ExamPageRenderer
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDeskBg
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioNavy
import com.example.ui.theme.StudioTeal
import com.example.ui.theme.StudioTealDark
import com.example.ui.theme.StudioWarning
import com.example.ui.theme.StudioWarningBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ExamPreviewScreen(
    document: ExamDocument,
    activeModel: ExamModelType,
    isExportingPdf: Boolean,
    showAnswerKey: Boolean = false,
    onSwitchModel: (ExamModelType) -> Unit,
    onShuffleB: () -> Unit,
    onReverseB: () -> Unit,
    onResetOrder: () -> Unit,
    onToggleShuffleMcqOptions: (Boolean) -> Unit,
    onSavePdf: () -> Unit,
    onSharePdf: () -> Unit,
    onPrint: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var zoom by remember { mutableFloatStateOf(1f) }
    var renderedPages by remember { mutableStateOf<List<Pair<ExamPageSlice, Bitmap>>>(emptyList()) }
    var isRendering by remember { mutableStateOf(true) }

    val renderKey = remember(document, activeModel, showAnswerKey) {
        Triple(document, activeModel, showAnswerKey)
    }

    LaunchedEffect(renderKey) {
        isRendering = true
        val pages = withContext(Dispatchers.Default) {
            val (variant, slices) = ExamPageRenderer.buildPagesFor(document, activeModel)
            slices.map { slice ->
                val bmp = ExamPageRenderer.renderExamPageToBitmap(
                    context = context,
                    document = document,
                    variant = variant,
                    slice = slice,
                    scaleFactor = 1.9f,
                    showAnswerKey = showAnswerKey
                )
                slice to bmp
            }
        }
        renderedPages = pages
        isRendering = false
    }

    val effectiveTheme = document.effectiveThemeFor(activeModel)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDeskBg)
    ) {
        // Compact Studio Control Ribbon
        Surface(
            color = StudioNavy,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Model Switch + Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Model A / B Pill Switch
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ModelSwitchButton(
                            label = "النموذج (أ)",
                            selected = activeModel == ExamModelType.MODEL_A,
                            selectedBg = StudioGold,
                            selectedFg = Color.Black,
                            testTag = "switch_model_a",
                            onClick = { onSwitchModel(ExamModelType.MODEL_A) }
                        )
                        ModelSwitchButton(
                            label = "النموذج (ب)",
                            selected = activeModel == ExamModelType.MODEL_B,
                            selectedBg = StudioTeal,
                            selectedFg = Color(0xFF042F2E),
                            testTag = "switch_model_b",
                            onClick = { onSwitchModel(ExamModelType.MODEL_B) }
                        )
                    }

                    // Page count + active theme badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(effectiveTheme.primaryColor)
                                .border(1.5.dp, effectiveTheme.accentColor, CircleShape)
                        )
                        Text(
                            text = "${effectiveTheme.nameAr} • ${renderedPages.size} ص",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }

                // Row 2: Reorder & Export Tools (scrollable horizontally on narrow phones)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!showAnswerKey) {
                        ToolbarActionChip(
                            label = "خلط (ب)",
                            icon = Icons.Outlined.Shuffle,
                            containerColor = Color(0xFF38BDF8),
                            contentColor = Color(0xFF082F49),
                            testTag = "shuffle_model_b_btn",
                            onClick = onShuffleB
                        )
                        ToolbarActionChip(
                            label = "عكس",
                            icon = Icons.Outlined.SwapVert,
                            containerColor = Color(0xFF38BDF8),
                            contentColor = Color(0xFF082F49),
                            testTag = "reverse_model_b_btn",
                            onClick = onReverseB
                        )
                        ToolbarActionChip(
                            label = "الأصلي",
                            icon = Icons.Outlined.Refresh,
                            containerColor = Color(0xFFE2E8F0),
                            contentColor = StudioNavy,
                            testTag = "reset_order_btn",
                            onClick = onResetOrder
                        )
                        FilterChip(
                            selected = document.modelBConfig.shuffleMcqOptions,
                            onClick = { onToggleShuffleMcqOptions(!document.modelBConfig.shuffleMcqOptions) },
                            label = { Text("خلط الخيارات", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                labelColor = Color.White,
                                selectedContainerColor = StudioTeal,
                                selectedLabelColor = Color(0xFF042F2E)
                            ),
                            border = null
                        )
                    }

                    ToolbarActionChip(
                        label = if (isExportingPdf) "جارٍ الضغط..." else "حفظ PDF",
                        icon = Icons.Outlined.FileDownload,
                        containerColor = StudioTeal,
                        contentColor = Color(0xFF042F2E),
                        testTag = "export_pdf_btn",
                        onClick = onSavePdf
                    )
                    ToolbarActionChip(
                        label = "مشاركة",
                        icon = Icons.Outlined.Share,
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White,
                        testTag = "share_pdf_btn",
                        onClick = onSharePdf
                    )
                    ToolbarActionChip(
                        label = "طباعة A4",
                        icon = Icons.Outlined.Print,
                        containerColor = StudioGold,
                        contentColor = Color.Black,
                        testTag = "print_exam_btn",
                        onClick = onPrint
                    )
                }
            }
        }

        // Marks mismatch warning if applicable
        if (document.hasMarksMismatch) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioWarningBg)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = "تنبيه مجموع الدرجات",
                    tint = StudioWarning,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "تنبيه: مجموع درجات الأسئلة ${formatMarksAr(document.computedTotalMarks)} يختلف عن الدرجة الكلية المحددة ${formatMarksAr(document.metadata.targetTotalMarks)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioWarning
                )
            }
        }

        // Zoom controls bar + Live A4 Desk Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, gestureZoom, _ ->
                        zoom = (zoom * gestureZoom).coerceIn(0.8f, 2.2f)
                    }
                }
        ) {
            if (isRendering && renderedPages.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = StudioNavy)
                    Text(
                        text = "جارٍ تجهيز معاينة صفحات A4...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioNavy
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                        },
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 14.dp,
                        bottom = 84.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(
                        items = renderedPages,
                        key = { "${activeModel.name}_${showAnswerKey}_${it.first.pageIndex}" }
                    ) { (slice, bitmap) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.widthIn(max = 620.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Description,
                                        contentDescription = null,
                                        tint = StudioNavy,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (showAnswerKey) {
                                            "مفتاح الإجابة (${activeModel.labelAr}) — صفحة ${slice.pageIndex + 1} من ${slice.totalPages}"
                                        } else {
                                            "${activeModel.labelAr} — صفحة ${slice.pageIndex + 1} من ${slice.totalPages}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StudioNavy
                                    )
                                }
                                Text(
                                    text = "A4 Portrait • ${document.style.pdfQuality.labelAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF475569)
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(ExamPageRenderer.A4_WIDTH_PT / ExamPageRenderer.A4_HEIGHT_PT)
                                    .shadow(elevation = 10.dp, shape = RoundedCornerShape(4.dp)),
                                color = Color.White,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "معاينة صفحة الامتحان رقم ${slice.pageIndex + 1}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // Floating Zoom Controls Pill (bottom start so it stays accessible and out of the way)
            Surface(
                color = StudioNavy.copy(alpha = 0.92f),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    IconButton(
                        onClick = { zoom = (zoom - 0.15f).coerceAtLeast(0.8f) },
                        modifier = Modifier.testTag("zoom_out_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomOut,
                            contentDescription = "تصغير",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "${(zoom * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioGold,
                        modifier = Modifier.clickable { zoom = 1f }.padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = { zoom = (zoom + 0.15f).coerceAtMost(2.2f) },
                        modifier = Modifier.testTag("zoom_in_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomIn,
                            contentDescription = "تكبير",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (isRendering) {
                Surface(
                    color = StudioNavy.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = StudioGold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "تحديث المعاينة...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModelSwitchButton(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) selectedBg else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Black,
            color = if (selected) selectedFg else Color(0xFFE2E8F0),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun ToolbarActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
