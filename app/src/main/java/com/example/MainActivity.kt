package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.SalaryUiState
import com.example.ui.SalaryViewModel
import com.example.ui.components.CalendarPickerDialog
import com.example.ui.components.PinchZoomContainer
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.RecordDetailScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.ButtonBackground
import com.example.ui.theme.ButtonTextMint
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.GreenBright
import com.example.ui.theme.HaierSalaryTheme
import com.example.ui.theme.HeadingBlue
import com.example.ui.theme.InputBorderGreen
import com.example.ui.theme.MultiplierRedBackground
import com.example.ui.theme.MultiplierRedText
import com.example.ui.theme.PrimaryButtonBackground
import com.example.ui.theme.PureRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AppBackground.toArgb()),
      navigationBarStyle = SystemBarStyle.dark(AppBackground.toArgb()),
    )
    setContent {
      HaierSalaryTheme {
        val viewModel: SalaryViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        HaierSalaryRoot(uiState = uiState, viewModel = viewModel)
      }
    }
  }
}

@Composable
fun HaierSalaryRoot(
  uiState: SalaryUiState,
  viewModel: SalaryViewModel,
) {
  val createDocumentLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
      uri?.let { viewModel.exportToUri(it) }
    }

  val openDocumentLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
      uri?.let { viewModel.prepareImportFromUri(it) }
    }

  Scaffold(
    containerColor = AppBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
    modifier = Modifier.fillMaxSize().background(AppBackground),
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .navigationBarsPadding(),
    ) {
      // App Header
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(CardBackground)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "🧮 လစာတွက်စက် (Haier • ၁၅ ရက်စာ)",
          color = HeadingBlue,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "💰 1–15 ရက်ဆင်းတာ → 25 ရက်နေ့ထွက် • 16–လကုန်ဆင်းတာ → နောက်လ 10 ရက်နေ့ထွက်",
          color = GreenBright,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Medium,
          textAlign = TextAlign.Center,
          lineHeight = 16.sp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2 Tabs: 🧮 တွက်စက် | 📋 မှတ်တမ်းများ
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TabPill(
            title = "🧮 တွက်စက်",
            selected = uiState.activeTab == MainTab.CALCULATOR,
            onClick = { viewModel.selectTab(MainTab.CALCULATOR) },
            testTag = "tab_calculator",
            modifier = Modifier.weight(1f),
          )
          TabPill(
            title = "📋 မှတ်တမ်းများ",
            selected = uiState.activeTab == MainTab.RECORDS,
            onClick = { viewModel.selectTab(MainTab.RECORDS) },
            testTag = "tab_records",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Main Pinch-Zoomable Content
      PinchZoomContainer(modifier = Modifier.weight(1f).fillMaxWidth()) {
        when (uiState.activeTab) {
          MainTab.CALCULATOR -> {
            CalculatorScreen(
              uiState = uiState,
              viewModel = viewModel,
              onExportClick = {
                viewModel.exportToDownloads {
                  createDocumentLauncher.launch("haierpay_backup.json")
                }
              },
              onImportClick = {
                openDocumentLauncher.launch(arrayOf("application/json", "*/*"))
              },
            )
          }

          MainTab.RECORDS -> {
            val detailRecord = uiState.selectedDetailKey?.let { uiState.records[it] }
            if (detailRecord != null) {
              RecordDetailScreen(
                record = detailRecord,
                onBack = { viewModel.closeRecordDetail() },
                onReopenInCalculator = { viewModel.requestReopenRecord(detailRecord.recordKey) },
                onDeleteRecord = { viewModel.requestDeleteRecord(detailRecord.recordKey) },
              )
            } else {
              RecordsScreen(
                uiState = uiState,
                onOpenRecordDetail = { key -> viewModel.openRecordDetail(key) },
              )
            }
          }
        }
      }
    }
  }

  // Calendar Picker Popup
  val calendarRowIndex = uiState.activeCalendarRowIndex
  if (calendarRowIndex != null) {
    val row = uiState.visibleRows.getOrNull(calendarRowIndex)
    CalendarPickerDialog(
      initialDateDdMmYyyy = row?.date.orEmpty(),
      fallbackYearMonth = uiState.selectedYearMonth,
      onSelectDate = { dateStr ->
        viewModel.updateRowDate(calendarRowIndex, dateStr)
        viewModel.dismissCalendar()
      },
      onClearDate = {
        viewModel.updateRowDate(calendarRowIndex, "")
        viewModel.dismissCalendar()
      },
      onDismiss = { viewModel.dismissCalendar() },
    )
  }

  // Confirm Dialogs
  if (uiState.showClearAllDialog) {
    HaierConfirmDialog(
      title = "သတိပေးချက်",
      message = "အားလုံးဖျက်မှာလား?",
      confirmText = "ဖျက်မည်",
      isDestructive = true,
      onConfirm = { viewModel.confirmClearAll() },
      onDismiss = { viewModel.dismissClearAll() },
    )
  }

  uiState.periodMismatchPrompt?.let { prompt ->
    HaierConfirmDialog(
      title = "သတိ",
      message =
        "သတိ — ရိုက်ထည့်ထားတဲ့ ရက်စွဲတွေက ${prompt.actualPeriod.label} ထဲမှာ ရှိနေတယ်။ ဒါပေမဲ့ ${prompt.selectedPeriod.label} အဖြစ် သိမ်းတော့မယ်။ ဆက်သိမ်းမလား?",
      confirmText = "ဆက်သိမ်းမည်",
      isDestructive = false,
      onConfirm = { viewModel.confirmPeriodMismatchAndSave() },
      onDismiss = { viewModel.dismissPeriodMismatch() },
    )
  }

  if (uiState.pendingImportPayload != null) {
    HaierConfirmDialog(
      title = "Backup ပြန်သွင်းမည်",
      message = "Backup File က Data နဲ့ အစားထိုးမယ် — လက်ရှိ Data ပျက်သွားမယ်။ ဆက်လုပ်မလား?",
      confirmText = "ဆက်လုပ်မည်",
      isDestructive = true,
      onConfirm = { viewModel.confirmImportAndReload() },
      onDismiss = { viewModel.dismissImportConfirm() },
    )
  }

  if (uiState.pendingReopenRecordKey != null) {
    HaierConfirmDialog(
      title = "တွက်စက်မှာ ပြန်ဖွင့်မည်",
      message = "တွက်စက်မှာ ရှိနေတာတွေ ပျောက်သွားမယ်။ ဆက်လုပ်မလား?",
      confirmText = "ဆက်လုပ်မည်",
      isDestructive = false,
      onConfirm = { viewModel.confirmReopenRecord() },
      onDismiss = { viewModel.dismissReopenRecord() },
    )
  }

  if (uiState.pendingDeleteRecordKey != null) {
    HaierConfirmDialog(
      title = "မှတ်တမ်းဖျက်မည်",
      message = "ဒီမှတ်တမ်းကို ဖျက်မှာလား?",
      confirmText = "ဖျက်မည်",
      isDestructive = true,
      onConfirm = { viewModel.confirmDeleteRecord() },
      onDismiss = { viewModel.dismissDeleteRecord() },
    )
  }
}

@Composable
private fun TabPill(
  title: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .sizeIn(minHeight = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(if (selected) PrimaryButtonBackground else ButtonBackground)
        .border(
          width = if (selected) 1.5.dp else 1.dp,
          color = if (selected) InputBorderGreen else CardBorder,
          shape = RoundedCornerShape(10.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = title,
      color = if (selected) GreenBright else ButtonTextMint,
      fontSize = 14.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun HaierConfirmDialog(
  title: String,
  message: String,
  confirmText: String,
  isDestructive: Boolean,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CardBackground,
    titleContentColor = HeadingBlue,
    textContentColor = TextPrimary,
    title = {
      Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    text = {
      Text(
        text = message,
        color = TextPrimary,
        fontSize = 14.sp,
        lineHeight = 20.sp,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = if (isDestructive) MultiplierRedBackground else PrimaryButtonBackground,
            contentColor = if (isDestructive) MultiplierRedText else ButtonTextMint,
          ),
        shape = RoundedCornerShape(8.dp),
        modifier =
          Modifier.border(
            1.dp,
            if (isDestructive) PureRed else InputBorderGreen,
            RoundedCornerShape(8.dp),
          ),
      ) {
        Text(text = confirmText, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = "မလုပ်တော့ပါ", color = TextSecondary)
      }
    },
  )
}
