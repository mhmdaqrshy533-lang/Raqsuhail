package com.example.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Preview
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.RaqeemTool
import com.example.ui.screens.AnswerKeyScreen
import com.example.ui.screens.ExamPreviewScreen
import com.example.ui.screens.MetadataEditorScreen
import com.example.ui.screens.QuestionsEditorScreen
import com.example.ui.screens.SavedExamsDialog
import com.example.ui.screens.StyleAndIdentityScreen
import com.example.ui.screens.ToolsMenuSheet
import com.example.ui.screens.UpcomingToolPlaceholderScreen
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioNavy
import com.example.ui.theme.StudioTeal

@Composable
fun RaqeemApp(viewModel: RaqeemViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val savedExams by viewModel.savedExams.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Track whether pending PDF save is for Answer Key or Exam sheet
    var pendingPdfIsAnswerKey by remember { mutableStateOf(false) }

    // Zero-permission Photo Pickers for School Logo & Watermark
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::importSchoolLogo)
    }
    val watermarkPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::importWatermark)
    }
    // SAF document picker for custom fonts (.ttf/.otf/.woff)
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::importCustomFont)
    }
    // SAF create/open for .raq.json project backup
    val jsonExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(viewModel::exportJsonToUri)
    }
    val jsonImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::importJsonFromUri)
    }
    // SAF create for compressed color-locked PDF
    val pdfExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        uri?.let {
            viewModel.exportPdfToUri(
                uri = it,
                model = state.activeModel,
                showAnswerKey = pendingPdfIsAnswerKey
            )
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    // Back button returns from placeholder tools or non-preview tab back to Preview
    BackHandler(enabled = state.activeTool != RaqeemTool.EXAM_BUILDER) {
        viewModel.selectTool(RaqeemTool.EXAM_BUILDER)
    }
    BackHandler(enabled = state.activeTool == RaqeemTool.EXAM_BUILDER && state.activeTab != EditorTab.PREVIEW) {
        viewModel.selectTab(EditorTab.PREVIEW)
    }

    val saveExamPdf = {
        pendingPdfIsAnswerKey = false
        val letter = state.activeModel.name.last()
        pdfExportLauncher.launch("Raqeem_Exam_Model_${letter}.pdf")
    }
    val saveAnswerKeyPdf = {
        pendingPdfIsAnswerKey = true
        val letter = state.activeModel.name.last()
        pdfExportLauncher.launch("Raqeem_AnswerKey_Model_${letter}.pdf")
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            RaqeemTopBar(
                activeTool = state.activeTool,
                saveStatus = state.saveStatus,
                onOpenTools = { viewModel.setToolsSheetVisible(true) },
                onOpenSaved = { viewModel.setSavedExamsDialogVisible(true) }
            )
        },
        bottomBar = {
            if (state.activeTool == RaqeemTool.EXAM_BUILDER) {
                BoxWithConstraints {
                    if (maxWidth < 840.dp) {
                        RaqeemBottomNav(
                            activeTab = state.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 840.dp

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = StudioNavy)
                        Text("جارٍ تحميل محرر الرَّقيم التربوي...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (state.activeTool != RaqeemTool.EXAM_BUILDER) {
                UpcomingToolPlaceholderScreen(
                    tool = state.activeTool,
                    onReturnToExamBuilder = { viewModel.selectTool(RaqeemTool.EXAM_BUILDER) }
                )
            } else if (isWideScreen) {
                // Split Workspace on Tablets / Foldables / Wide Screens
                val editorTabs = remember {
                    listOf(EditorTab.QUESTIONS, EditorTab.METADATA, EditorTab.ANSWER_KEY, EditorTab.STYLE)
                }
                val selectedEditorTab = if (state.activeTab == EditorTab.PREVIEW) EditorTab.QUESTIONS else state.activeTab

                Row(modifier = Modifier.fillMaxSize()) {
                    // Right panel (RTL start): Structured Editor Tabs
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight()
                            .background(Color.White)
                    ) {
                        TabRow(
                            selectedTabIndex = editorTabs.indexOf(selectedEditorTab).coerceAtLeast(0),
                            containerColor = StudioNavy,
                            contentColor = Color.White,
                            indicator = { tabPositions ->
                                val idx = editorTabs.indexOf(selectedEditorTab).coerceAtLeast(0)
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[idx]),
                                    color = StudioGold
                                )
                            }
                        ) {
                            editorTabs.forEach { tab ->
                                Tab(
                                    selected = tab == selectedEditorTab,
                                    onClick = { viewModel.selectTab(tab) },
                                    text = {
                                        Text(
                                            text = tab.labelAr,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (tab == selectedEditorTab) StudioGold else Color(0xFFCBD5E1)
                                        )
                                    }
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            EditorTabContent(
                                tab = selectedEditorTab,
                                state = state,
                                savedCount = savedExams.size,
                                viewModel = viewModel,
                                onPickLogo = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                onPickWatermark = { watermarkPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                onPickFont = { fontPicker.launch(arrayOf("*/*")) },
                                onExportJson = { jsonExportLauncher.launch("raqeem_exam_${state.document.metadata.subject}.raq.json") },
                                onImportJson = { jsonImportLauncher.launch(arrayOf("application/json", "*/*")) },
                                onSaveAnswerKeyPdf = saveAnswerKeyPdf,
                                onShareAnswerKeyPdf = { viewModel.sharePdf(context, state.activeModel, showAnswerKey = true) },
                                onPrintAnswerKey = { viewModel.printCurrent(context, state.activeModel, showAnswerKey = true) }
                            )
                        }
                    }

                    VerticalDivider(color = StudioBorder)

                    // Left panel (RTL end): Always-live A4 Preview
                    ExamPreviewScreen(
                        document = state.document,
                        activeModel = state.activeModel,
                        isExportingPdf = state.isExportingPdf,
                        onSwitchModel = viewModel::switchModel,
                        onShuffleB = viewModel::shuffleModelB,
                        onReverseB = viewModel::reverseModelB,
                        onResetOrder = viewModel::resetToOriginalOrder,
                        onToggleShuffleMcqOptions = { enabled ->
                            viewModel.updateModelBConfig { it.copy(shuffleMcqOptions = enabled) }
                        },
                        onSavePdf = saveExamPdf,
                        onSharePdf = { viewModel.sharePdf(context, state.activeModel, showAnswerKey = false) },
                        onPrint = { viewModel.printCurrent(context, state.activeModel, showAnswerKey = false) },
                        modifier = Modifier.weight(0.55f).fillMaxHeight()
                    )
                }
            } else {
                // Compact Handheld Layout: crisp tab switching between Preview & Structured Editor panes
                when (state.activeTab) {
                    EditorTab.PREVIEW -> ExamPreviewScreen(
                        document = state.document,
                        activeModel = state.activeModel,
                        isExportingPdf = state.isExportingPdf,
                        onSwitchModel = viewModel::switchModel,
                        onShuffleB = viewModel::shuffleModelB,
                        onReverseB = viewModel::reverseModelB,
                        onResetOrder = viewModel::resetToOriginalOrder,
                        onToggleShuffleMcqOptions = { enabled ->
                            viewModel.updateModelBConfig { it.copy(shuffleMcqOptions = enabled) }
                        },
                        onSavePdf = saveExamPdf,
                        onSharePdf = { viewModel.sharePdf(context, state.activeModel, showAnswerKey = false) },
                        onPrint = { viewModel.printCurrent(context, state.activeModel, showAnswerKey = false) }
                    )
                    else -> EditorTabContent(
                        tab = state.activeTab,
                        state = state,
                        savedCount = savedExams.size,
                        viewModel = viewModel,
                        onPickLogo = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        onPickWatermark = { watermarkPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        onPickFont = { fontPicker.launch(arrayOf("*/*")) },
                        onExportJson = { jsonExportLauncher.launch("raqeem_exam_${state.document.metadata.subject}.raq.json") },
                        onImportJson = { jsonImportLauncher.launch(arrayOf("application/json", "*/*")) },
                        onSaveAnswerKeyPdf = saveAnswerKeyPdf,
                        onShareAnswerKeyPdf = { viewModel.sharePdf(context, state.activeModel, showAnswerKey = true) },
                        onPrintAnswerKey = { viewModel.printCurrent(context, state.activeModel, showAnswerKey = true) }
                    )
                }
            }
        }
    }

    if (state.showToolsSheet) {
        ToolsMenuSheet(
            activeTool = state.activeTool,
            onSelectTool = viewModel::selectTool,
            onDismiss = { viewModel.setToolsSheetVisible(false) }
        )
    }

    if (state.showSavedExamsDialog) {
        SavedExamsDialog(
            exams = savedExams,
            activeExamId = state.document.id,
            onOpenExam = viewModel::openSavedExam,
            onDeleteExam = viewModel::deleteSavedExam,
            onCreateNewCopy = viewModel::createNewExamCopy,
            onDismiss = { viewModel.setSavedExamsDialogVisible(false) }
        )
    }
}

@Composable
private fun EditorTabContent(
    tab: EditorTab,
    state: RaqeemUiState,
    savedCount: Int,
    viewModel: RaqeemViewModel,
    onPickLogo: () -> Unit,
    onPickWatermark: () -> Unit,
    onPickFont: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onSaveAnswerKeyPdf: () -> Unit,
    onShareAnswerKeyPdf: () -> Unit,
    onPrintAnswerKey: () -> Unit
) {
    when (tab) {
        EditorTab.QUESTIONS -> QuestionsEditorScreen(
            document = state.document,
            onAddQuestion = viewModel::addQuestion,
            onUpdateQuestion = viewModel::updateQuestion,
            onDeleteQuestion = viewModel::deleteQuestion,
            onDuplicateQuestion = viewModel::duplicateQuestion,
            onMoveQuestion = viewModel::moveQuestion,
            onAddTfItem = viewModel::addTfItem,
            onAddMcqItem = viewModel::addMcqItem,
            onAddSubQuestion = viewModel::addSubQuestion
        )
        EditorTab.METADATA -> MetadataEditorScreen(
            metadata = state.document.metadata,
            onUpdateMetadata = viewModel::updateMetadata
        )
        EditorTab.ANSWER_KEY -> AnswerKeyScreen(
            document = state.document,
            activeModel = state.activeModel,
            isExportingPdf = state.isExportingPdf,
            onSwitchModel = viewModel::switchModel,
            onSaveAnswerKeyPdf = onSaveAnswerKeyPdf,
            onShareAnswerKeyPdf = onShareAnswerKeyPdf,
            onPrintAnswerKey = onPrintAnswerKey
        )
        EditorTab.STYLE -> StyleAndIdentityScreen(
            document = state.document,
            activeModel = state.activeModel,
            savedCount = savedCount,
            onSelectTheme = viewModel::selectTheme,
            onUpdateStyle = viewModel::updateStyle,
            onPickLogo = onPickLogo,
            onClearLogo = viewModel::clearSchoolLogo,
            onPickWatermark = onPickWatermark,
            onClearWatermark = viewModel::clearWatermark,
            onPickCustomFont = onPickFont,
            onExportJson = onExportJson,
            onImportJson = onImportJson,
            onOpenSavedExams = { viewModel.setSavedExamsDialogVisible(true) },
            onResetDefault = viewModel::resetToDefaultYarmoukExam
        )
        EditorTab.PREVIEW -> Unit
    }
}

@Composable
private fun RaqeemTopBar(
    activeTool: RaqeemTool,
    saveStatus: SaveStatus,
    onOpenTools: () -> Unit,
    onOpenSaved: () -> Unit
) {
    Surface(
        color = StudioNavy,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenTools,
                        modifier = Modifier.testTag("open_tools_menu_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Apps,
                            contentDescription = "أدوات الرقيم التربوي",
                            tint = StudioGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "محرر الرَّقيم التربوي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = activeTool.titleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioGold
                            )
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                            Icon(
                                imageVector = if (saveStatus == SaveStatus.SAVED) Icons.Outlined.CheckCircle else Icons.Outlined.Save,
                                contentDescription = null,
                                tint = if (saveStatus == SaveStatus.SAVED) StudioTeal else Color(0xFFCBD5E1),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = saveStatus.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onOpenSaved,
                    modifier = Modifier.testTag("top_saved_exams_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FolderOpen,
                        contentDescription = "مكتبة الامتحانات المحفوظة",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioGold)
                    .padding(vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun RaqeemBottomNav(
    activeTab: EditorTab,
    onSelectTab: (EditorTab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple(EditorTab.PREVIEW, Icons.Filled.Preview, Icons.Outlined.Preview),
            Triple(EditorTab.QUESTIONS, Icons.Filled.FormatListBulleted, Icons.Outlined.FormatListBulleted),
            Triple(EditorTab.METADATA, Icons.Filled.Tune, Icons.Outlined.Tune),
            Triple(EditorTab.ANSWER_KEY, Icons.Filled.FactCheck, Icons.Outlined.FactCheck),
            Triple(EditorTab.STYLE, Icons.Filled.Palette, Icons.Outlined.Palette)
        )
        items.forEach { (tab, activeIcon, inactiveIcon) ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) activeIcon else inactiveIcon,
                        contentDescription = tab.labelAr
                    )
                },
                label = {
                    Text(
                        text = tab.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StudioNavy,
                    selectedTextColor = StudioNavy,
                    indicatorColor = StudioGold.copy(alpha = 0.28f),
                    unselectedIconColor = Color(0xFF64748B),
                    unselectedTextColor = Color(0xFF64748B)
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
            )
        }
    }
}
