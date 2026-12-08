package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SalaryCalculatorEngine
import com.example.domain.YearMonthValue
import com.example.model.Multiplier
import com.example.model.PeriodType
import com.example.model.RatesConfig
import com.example.model.WorkDayRow
import com.example.ui.SalaryUiState
import com.example.ui.SalaryViewModel
import com.example.ui.components.BreakdownCard
import com.example.ui.theme.AppBackground
import com.example.ui.theme.ButtonBackground
import com.example.ui.theme.ButtonTextMint
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.GreenBright
import com.example.ui.theme.HeadingBlue
import com.example.ui.theme.HolidayRowBackground
import com.example.ui.theme.HolidayYellow
import com.example.ui.theme.InputBorderGreen
import com.example.ui.theme.MultiplierRedBackground
import com.example.ui.theme.MultiplierRedText
import com.example.ui.theme.PrimaryButtonBackground
import com.example.ui.theme.PureRed
import com.example.ui.theme.SavedDateOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CalculatorScreen(
  uiState: SalaryUiState,
  viewModel: SalaryViewModel,
  onExportClick: () -> Unit,
  onImportClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        RatesCard(
          rates = uiState.rates,
          ratesSavedMessage = uiState.ratesSavedMessage,
          onRatesChange = { transform -> viewModel.updateRates(transform) },
          onSaveRatesClick = { viewModel.saveRatesAndApplyDefaultOt() },
        )
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        WorkDaysTableCard(
          uiState = uiState,
          onSelectMonth = { viewModel.selectMonth(it) },
          onSelectPeriod = { viewModel.selectPeriod(it) },
          onDateClick = { index -> viewModel.openCalendarForRow(index) },
          onMultiplierChange = { index, mult -> viewModel.updateRowMultiplier(index, mult) },
          onOtChange = { index, text -> viewModel.updateRowOtHours(index, text) },
          onNightShiftChange = { index, checked -> viewModel.updateRowNightShift(index, checked) },
          onClearAllClick = { viewModel.requestClearAll() },
        )
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        SummaryCard(uiState = uiState)
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        SaveRecordCard(
          uiState = uiState,
          onSelectMonth = { viewModel.selectMonth(it) },
          onSelectPeriod = { viewModel.selectPeriod(it) },
          onSaveRecordClick = { viewModel.requestSaveRecord() },
        )
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        FileBackupCard(
          statusMessage = uiState.backupStatusMessage,
          isError = uiState.backupIsError,
          onExportClick = onExportClick,
          onImportClick = onImportClick,
        )
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        BreakdownCard(breakdown = uiState.breakdown)
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun RatesCard(
  rates: RatesConfig,
  ratesSavedMessage: String?,
  onRatesChange: ((RatesConfig) -> RatesConfig) -> Unit,
  onSaveRatesClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CardBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        .padding(14.dp),
  ) {
    Text(
      text = "💰 နှုန်းထားများ",
      color = HeadingBlue,
      fontSize = 17.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(12.dp))

    // 6-field 2-Column Grid
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      RateInputField(
        label = "နေ့စားခ (ဘတ်)",
        value = rates.dayRate,
        onValueChange = { text -> onRatesChange { it.copy(dayRate = text) } },
        testTag = "rate_day_input",
        modifier = Modifier.weight(1f),
      )
      RateInputField(
        label = "OT တစ်နာရီ (ဘတ်)",
        value = rates.otRate,
        onValueChange = { text -> onRatesChange { it.copy(otRate = text) } },
        testTag = "rate_ot_input",
        modifier = Modifier.weight(1f),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      RateInputField(
        label = "ပုံမှန် OT နာရီ",
        value = rates.defaultOtHours,
        onValueChange = { text -> onRatesChange { it.copy(defaultOtHours = text) } },
        testTag = "rate_default_ot_input",
        modifier = Modifier.weight(1f),
      )
      RateInputField(
        label = "ထမင်းဖိုး (ဘတ်)",
        value = rates.mealRate,
        onValueChange = { text -> onRatesChange { it.copy(mealRate = text) } },
        testTag = "rate_meal_input",
        modifier = Modifier.weight(1f),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      RateInputField(
        label = "ညဆိုင်းကြေး (ဘတ်)",
        value = rates.nightRate,
        onValueChange = { text -> onRatesChange { it.copy(nightRate = text) } },
        testTag = "rate_night_input",
        modifier = Modifier.weight(1f),
      )
      RateInputField(
        label = "ပကန်ဆံခွန် (ဘတ်)",
        value = rates.ssoRate,
        onValueChange = { text -> onRatesChange { it.copy(ssoRate = text) } },
        testTag = "rate_sso_input",
        modifier = Modifier.weight(1f),
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Bonus row: [Checkbox + Label] [1000 input] [💾 Save Icon Button]
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
          Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onRatesChange { it.copy(bonusEnabled = !it.bonusEnabled) } }
            .padding(end = 4.dp),
      ) {
        Checkbox(
          checked = rates.bonusEnabled,
          onCheckedChange = { checked -> onRatesChange { it.copy(bonusEnabled = checked) } },
          colors =
            CheckboxDefaults.colors(
              checkedColor = GreenBright,
              uncheckedColor = InputBorderGreen,
              checkmarkColor = AppBackground,
            ),
          modifier = Modifier.testTag("bonus_checkbox"),
        )
        Text(
          text = "ရက်မှန်ကြေး",
          color = TextPrimary,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Box(
        modifier =
          Modifier
            .weight(1f)
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(AppBackground)
            .border(1.dp, InputBorderGreen, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        BasicTextField(
          value = rates.bonusAmount,
          onValueChange = { text -> onRatesChange { it.copy(bonusAmount = text) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          textStyle =
            TextStyle(
              color = GreenBright,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
            ),
          cursorBrush = SolidColor(GreenBright),
          modifier = Modifier.fillMaxWidth().testTag("bonus_amount_input"),
        )
      }

      IconButton(
        onClick = onSaveRatesClick,
        modifier =
          Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(PrimaryButtonBackground)
            .border(1.dp, InputBorderGreen, RoundedCornerShape(10.dp))
            .testTag("save_rates_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Save,
          contentDescription = "နှုန်းထားများ သိမ်းမည်",
          tint = ButtonTextMint,
        )
      }
    }

    if (!ratesSavedMessage.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = ratesSavedMessage,
        color = GreenBright,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
      text =
        "နှုန်းပြောင်းရင် အကွက်မှာ ပြင်ရိုက်လိုက်တာနဲ့ အလိုအလျောက် သိမ်းတယ်။ နှုန်းထားများ အားလုံး သေချာသိမ်းဖို့ \"💾\" ကို နှိပ်ပါ — ပုံမှန် OT နာရီ ပြောင်းရင် 0 မဟုတ်တဲ့ OT အကွက်အားလုံး ပုံမှန်အသစ် ဖြစ်သွားမယ် (0 ရိုက်ထားတဲ့ OT မဆင်းတဲ့ ရက်တွေက 0 အတိုင်း ကျန်မယ်)။ တစ်လလုံး ရက်ပြည့်ဆင်းရင် ရက်မှန်ကြေး (Box) ကို အမှန်ခြစ်ပါ။",
      color = TextSecondary,
      fontSize = 12.sp,
      lineHeight = 18.sp,
    )
  }
}

@Composable
private fun RateInputField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(
      text = label,
      color = TextSecondary,
      fontSize = 12.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(44.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(AppBackground)
          .border(1.dp, InputBorderGreen, RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle =
          TextStyle(
            color = GreenBright,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
          ),
        cursorBrush = SolidColor(GreenBright),
        modifier = Modifier.fillMaxWidth().testTag(testTag),
      )
    }
  }
}

@Composable
private fun WorkDaysTableCard(
  uiState: SalaryUiState,
  onSelectMonth: (String) -> Unit,
  onSelectPeriod: (PeriodType) -> Unit,
  onDateClick: (Int) -> Unit,
  onMultiplierChange: (Int, Multiplier) -> Unit,
  onOtChange: (Int, String) -> Unit,
  onNightShiftChange: (Int, Boolean) -> Unit,
  onClearAllClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CardBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        .padding(14.dp),
  ) {
    Text(
      text = "📆 ဆင်းရက်များ",
      color = HeadingBlue,
      fontSize = 17.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Synced Month + Period selector bar right above table
    MonthAndPeriodSelectors(
      availableMonths = uiState.availableMonths,
      selectedYearMonth = uiState.selectedYearMonth,
      selectedPeriod = uiState.selectedPeriod,
      onSelectMonth = onSelectMonth,
      onSelectPeriod = onSelectPeriod,
      tagPrefix = "table",
    )

    Spacer(modifier = Modifier.height(10.dp))

    val hScroll = rememberScrollState()
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .horizontalScroll(hScroll)
          .clip(RoundedCornerShape(10.dp))
          .border(1.dp, CardBorder, RoundedCornerShape(10.dp)),
    ) {
      // Table Header
      Row(
        modifier =
          Modifier
            .background(ButtonBackground)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TableHeaderCell("ရက်စွဲ", 118.dp)
        TableHeaderCell("နေ့", 52.dp)
        TableHeaderCell("×နှုန်း", 78.dp)
        TableHeaderCell("OT နာရီ", 72.dp)
        TableHeaderCell("ညဆိုင်း", 64.dp)
        TableHeaderCell("စုစုပေါင်း", 96.dp)
      }

      // Rows
      uiState.visibleRows.forEachIndexed { index, row ->
        WorkDayTableRow(
          row = row,
          rates = uiState.rates,
          onDateClick = { onDateClick(index) },
          onMultiplierChange = { mult -> onMultiplierChange(index, mult) },
          onOtChange = { ot -> onOtChange(index, ot) },
          onNightShiftChange = { checked -> onNightShiftChange(index, checked) },
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text =
        "×နှုန်း: 1 = ရိုးရိုးရက်၊ 2 = စနေ/တနင်္ဂနွေ/ပိတ်ရက် → 714 + OT နာရီ × 133.8 (OT ကို 2ဆနှုန်းပေး)၊ 3 = ၃ဆရက် → 1071 + OT နာရီ × 133.8 (Day က 3ဆ၊ OT က 2ဆနှုန်း)၊ H = Holiday — အလုပ်ပိတ်ရက် (0 ဘတ်၊ တစ်လိုင်းလုံးအဝါရောင်)\nOT နာရီ auto = အပေါ်က ပုံမှန် OT နာရီ — မတူရင်/OT မဆင်းရင် ပြင်ရိုက်ပါ (OT မဆင်းတဲ့ ရက် 0 ရိုက်ပါ)။ ထမင်းဖိုး 30 က OT ရှိမှသာ အလိုအလျောက်ပေါင်းပါတယ်။\nညဆိုင်းဆင်းတဲ့ရက်ဆို \"ညဆိုင်း\" (Box) ကို အမှန်ခြစ်ပါ (+130)။ ရက်စွဲရွေးလိုက်တာနဲ့ ဘေးမှာ Mon–Sun အလိုအလျောက်ပေါ်မယ်။",
      color = TextSecondary,
      fontSize = 12.sp,
      lineHeight = 18.sp,
    )

    Spacer(modifier = Modifier.height(14.dp))

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
      Button(
        onClick = onClearAllClick,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MultiplierRedBackground,
            contentColor = MultiplierRedText,
          ),
        shape = RoundedCornerShape(10.dp),
        modifier =
          Modifier
            .sizeIn(minHeight = 48.dp)
            .border(1.dp, PureRed, RoundedCornerShape(10.dp))
            .testTag("clear_all_button"),
      ) {
        Text(
          text = "အားလုံးရှင်းလင်းမည်",
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
      }
    }
  }
}

@Composable
private fun TableHeaderCell(text: String, width: Dp) {
  Text(
    text = text,
    color = HeadingBlue,
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center,
    modifier = Modifier.width(width).padding(horizontal = 2.dp),
  )
}

@Composable
private fun WorkDayTableRow(
  row: WorkDayRow,
  rates: RatesConfig,
  onDateClick: () -> Unit,
  onMultiplierChange: (Multiplier) -> Unit,
  onOtChange: (String) -> Unit,
  onNightShiftChange: (Boolean) -> Unit,
) {
  val mult = row.multiplier
  val isRedRow = mult == Multiplier.TWO || mult == Multiplier.THREE
  val isHolidayRow = mult == Multiplier.HOLIDAY

  val rowBg =
    when {
      isRedRow -> MultiplierRedBackground
      isHolidayRow -> HolidayRowBackground
      else -> AppBackground
    }

  val rowTextColor =
    when {
      isRedRow -> MultiplierRedText
      isHolidayRow -> HolidayYellow
      else -> TextPrimary
    }

  val rowBorderColor =
    when {
      isRedRow -> PureRed
      isHolidayRow -> HolidayYellow.copy(alpha = 0.6f)
      else -> CardBorder
    }

  val totalColor =
    when {
      isRedRow -> PureRed
      isHolidayRow -> HolidayYellow
      mult == Multiplier.NONE -> TextMuted
      else -> GreenBright
    }

  val dayTotal = SalaryCalculatorEngine.calculateDayTotal(row, rates)
  val totalDisplay =
    when (dayTotal) {
      null -> "–"
      else -> SalaryCalculatorEngine.formatMoney(dayTotal)
    }

  var multMenuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier =
      Modifier
        .background(rowBg)
        .border(0.5.dp, rowBorderColor)
        .padding(vertical = 5.dp, horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // 1. Date picker trigger
    Row(
      modifier =
        Modifier
          .width(118.dp)
          .height(40.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(if (isRedRow || isHolidayRow) rowBg else CardBackground)
          .border(1.dp, if (isRedRow) PureRed else if (isHolidayRow) HolidayYellow else InputBorderGreen, RoundedCornerShape(6.dp))
          .clickable(onClick = onDateClick)
          .padding(horizontal = 6.dp)
          .testTag("row_date_${row.id}"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = row.date.ifBlank { "ရက်စွဲ" },
        color = if (row.date.isBlank()) TextMuted else rowTextColor,
        fontSize = 12.sp,
        fontWeight = if (row.date.isBlank()) FontWeight.Normal else FontWeight.SemiBold,
        maxLines = 1,
      )
      Icon(
        imageVector = Icons.Filled.CalendarMonth,
        contentDescription = "ရက်စွဲရွေးမည်",
        tint = if (isRedRow) MultiplierRedText else if (isHolidayRow) HolidayYellow else GreenBright,
        modifier = Modifier.size(15.dp),
      )
    }

    // 2. Day of Week (Mon..Sun)
    Text(
      text = row.dayOfWeek,
      color = rowTextColor,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.Center,
      modifier = Modifier.width(52.dp),
    )

    // 3. Multiplier Dropdown (–, 1, 2, 3, Holiday)
    Box(modifier = Modifier.width(78.dp).padding(horizontal = 2.dp)) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isRedRow || isHolidayRow) rowBg else CardBackground)
            .border(1.dp, if (isRedRow) PureRed else if (isHolidayRow) HolidayYellow else InputBorderGreen, RoundedCornerShape(6.dp))
            .clickable { multMenuExpanded = true }
            .padding(horizontal = 6.dp)
            .testTag("row_mult_${row.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (mult == Multiplier.HOLIDAY) "H" else mult.label,
          color = rowTextColor,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
        )
        Icon(
          imageVector = Icons.Filled.ArrowDropDown,
          contentDescription = "နှုန်းရွေးမည်",
          tint = rowTextColor,
          modifier = Modifier.size(18.dp),
        )
      }

      DropdownMenu(
        expanded = multMenuExpanded,
        onDismissRequest = { multMenuExpanded = false },
        modifier = Modifier.background(CardBackground),
      ) {
        Multiplier.entries.forEach { option ->
          DropdownMenuItem(
            text = {
              Text(
                text = option.label,
                color =
                  when (option) {
                    Multiplier.TWO, Multiplier.THREE -> MultiplierRedText
                    Multiplier.HOLIDAY -> HolidayYellow
                    else -> TextPrimary
                  },
                fontWeight = FontWeight.Bold,
              )
            },
            onClick = {
              multMenuExpanded = false
              onMultiplierChange(option)
            },
          )
        }
      }
    }

    // 4. OT Hours input (locked "–" on Holiday)
    Box(
      modifier =
        Modifier
          .width(72.dp)
          .padding(horizontal = 3.dp)
          .height(40.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(if (isHolidayRow) HolidayRowBackground else if (isRedRow) rowBg else CardBackground)
          .border(
            width = 1.dp,
            color =
              when {
                isRedRow -> PureRed
                isHolidayRow -> HolidayYellow.copy(alpha = 0.7f)
                else -> InputBorderGreen
              },
            shape = RoundedCornerShape(6.dp),
          )
          .padding(horizontal = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (isHolidayRow) {
        Text(
          text = "–",
          color = HolidayYellow,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("row_ot_${row.id}"),
        )
      } else {
        BasicTextField(
          value = row.otHours,
          onValueChange = onOtChange,
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          textStyle =
            TextStyle(
              color = if (isRedRow) MultiplierRedText else GreenBright,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            ),
          cursorBrush = SolidColor(if (isRedRow) MultiplierRedText else GreenBright),
          modifier = Modifier.fillMaxWidth().testTag("row_ot_${row.id}"),
        )
      }
    }

    // 5. Night Shift Checkbox
    Box(
      modifier = Modifier.width(64.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (isHolidayRow) {
        Text(
          text = "–",
          color = HolidayYellow,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
        )
      } else {
        Checkbox(
          checked = row.nightShift,
          onCheckedChange = onNightShiftChange,
          colors =
            CheckboxDefaults.colors(
              checkedColor = if (isRedRow) PureRed else GreenBright,
              uncheckedColor = if (isRedRow) MultiplierRedText else InputBorderGreen,
              checkmarkColor = AppBackground,
            ),
          modifier = Modifier.testTag("row_night_${row.id}"),
        )
      }
    }

    // 6. Row Total
    Text(
      text = totalDisplay,
      color = totalColor,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.End,
      modifier = Modifier.width(96.dp).padding(horizontal = 4.dp),
    )
  }
}

@Composable
private fun SummaryCard(uiState: SalaryUiState) {
  val b = uiState.breakdown
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CardBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    SummaryLine(
      label = "စုစုပေါင်း:",
      amount = "${SalaryCalculatorEngine.formatMoney(b.gross)} ဘတ်",
      labelColor = TextSecondary,
      amountColor = TextPrimary,
    )
    SummaryLine(
      label = "ရက်မှန်ကြေး:",
      amount = "${SalaryCalculatorEngine.formatMoney(b.bonus)} ဘတ်",
      labelColor = TextSecondary,
      amountColor = TextPrimary,
    )
    SummaryLine(
      label = "ပကန်ဆံခွန် (−):",
      amount = if (b.sso > 0.0) "−${SalaryCalculatorEngine.formatMoney(b.sso)} ဘတ်" else "0 ဘတ်",
      labelColor = PureRed,
      amountColor = PureRed,
      bold = true,
    )
    HorizontalDivider(color = DividerSubtle, thickness = 1.dp)
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "လက်ငင်းရငွေ:",
        color = GreenBright,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "${SalaryCalculatorEngine.formatMoney(b.net)} ဘတ်",
        color = GreenBright,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.testTag("summary_net_pay"),
      )
    }
  }
}

@Composable
private fun SummaryLine(
  label: String,
  amount: String,
  labelColor: Color,
  amountColor: Color,
  bold: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      color = labelColor,
      fontSize = 14.sp,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    )
    Text(
      text = amount,
      color = amountColor,
      fontSize = 15.sp,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
    )
  }
}

@Composable
private fun SaveRecordCard(
  uiState: SalaryUiState,
  onSelectMonth: (String) -> Unit,
  onSelectPeriod: (PeriodType) -> Unit,
  onSaveRecordClick: () -> Unit,
) {
  val currentKey =
    SalaryCalculatorEngine.makeRecordKey(uiState.selectedYearMonth, uiState.selectedPeriod.code)
  val existingRecord = uiState.records[currentKey]

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CardBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = "💾 မှတ်တမ်း",
      color = HeadingBlue,
      fontSize = 17.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(12.dp))

    MonthAndPeriodSelectors(
      availableMonths = uiState.availableMonths,
      selectedYearMonth = uiState.selectedYearMonth,
      selectedPeriod = uiState.selectedPeriod,
      onSelectMonth = onSelectMonth,
      onSelectPeriod = onSelectPeriod,
      tagPrefix = "save",
    )

    if (existingRecord != null) {
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "သိမ်းထားသည့်ရက်စွဲ: ${existingRecord.savedDateDisplay}",
        color = SavedDateOrange,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Button(
      onClick = onSaveRecordClick,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = PrimaryButtonBackground,
          contentColor = ButtonTextMint,
        ),
      shape = RoundedCornerShape(10.dp),
      modifier =
        Modifier
          .fillMaxWidth()
          .sizeIn(minHeight = 48.dp)
          .border(1.dp, InputBorderGreen, RoundedCornerShape(10.dp))
          .testTag("save_record_button"),
    ) {
      Text(
        text = "မှတ်တမ်းသိမ်းမည်",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
      )
    }

    if (!uiState.saveRecordStatusMessage.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = uiState.saveRecordStatusMessage,
        color = if (uiState.saveRecordIsError) MultiplierRedText else GreenBright,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun MonthAndPeriodSelectors(
  availableMonths: List<YearMonthValue>,
  selectedYearMonth: String,
  selectedPeriod: PeriodType,
  onSelectMonth: (String) -> Unit,
  onSelectPeriod: (PeriodType) -> Unit,
  tagPrefix: String,
) {
  var monthMenuExpanded by remember { mutableStateOf(false) }
  var periodMenuExpanded by remember { mutableStateOf(false) }

  val selectedMonthDisplay =
    (YearMonthValue.fromKey(selectedYearMonth) ?: YearMonthValue.current()).displayTitle()

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Month Dropdown
    Box(modifier = Modifier.weight(1.3f)) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(AppBackground)
            .border(1.dp, InputBorderGreen, RoundedCornerShape(8.dp))
            .clickable { monthMenuExpanded = true }
            .padding(horizontal = 12.dp)
            .testTag("${tagPrefix}_month_dropdown"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = selectedMonthDisplay,
          color = TextPrimary,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Icon(
          imageVector = Icons.Filled.ArrowDropDown,
          contentDescription = "လရွေးမည်",
          tint = GreenBright,
        )
      }

      DropdownMenu(
        expanded = monthMenuExpanded,
        onDismissRequest = { monthMenuExpanded = false },
        modifier = Modifier.background(CardBackground),
      ) {
        availableMonths.forEach { ym ->
          DropdownMenuItem(
            text = {
              Text(
                text = ym.displayTitle(),
                color = if (ym.toKey() == selectedYearMonth) GreenBright else TextPrimary,
                fontWeight =
                  if (ym.toKey() == selectedYearMonth) FontWeight.Bold else FontWeight.Normal,
              )
            },
            onClick = {
              monthMenuExpanded = false
              onSelectMonth(ym.toKey())
            },
          )
        }
      }
    }

    // Period Dropdown
    Box(modifier = Modifier.weight(1f)) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(AppBackground)
            .border(1.dp, InputBorderGreen, RoundedCornerShape(8.dp))
            .clickable { periodMenuExpanded = true }
            .padding(horizontal = 12.dp)
            .testTag("${tagPrefix}_period_dropdown"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = selectedPeriod.label,
          color = TextPrimary,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
        )
        Icon(
          imageVector = Icons.Filled.ArrowDropDown,
          contentDescription = "ကာလရွေးမည်",
          tint = GreenBright,
        )
      }

      DropdownMenu(
        expanded = periodMenuExpanded,
        onDismissRequest = { periodMenuExpanded = false },
        modifier = Modifier.background(CardBackground),
      ) {
        PeriodType.entries.forEach { period ->
          DropdownMenuItem(
            text = {
              Text(
                text = period.label,
                color = if (period == selectedPeriod) GreenBright else TextPrimary,
                fontWeight = if (period == selectedPeriod) FontWeight.Bold else FontWeight.Normal,
              )
            },
            onClick = {
              periodMenuExpanded = false
              onSelectPeriod(period)
            },
          )
        }
      }
    }
  }
}

@Composable
private fun FileBackupCard(
  statusMessage: String?,
  isError: Boolean,
  onExportClick: () -> Unit,
  onImportClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CardBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        .padding(16.dp),
  ) {
    Text(
      text = "📂 File Backup",
      color = HeadingBlue,
      fontSize = 17.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Button(
        onClick = onExportClick,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = PrimaryButtonBackground,
            contentColor = ButtonTextMint,
          ),
        shape = RoundedCornerShape(10.dp),
        modifier =
          Modifier
            .weight(1f)
            .sizeIn(minHeight = 48.dp)
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            .testTag("export_file_button"),
      ) {
        Text(
          text = "📤 Export File",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
      }

      Button(
        onClick = onImportClick,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = ButtonBackground,
            contentColor = ButtonTextMint,
          ),
        shape = RoundedCornerShape(10.dp),
        modifier =
          Modifier
            .weight(1f)
            .sizeIn(minHeight = 48.dp)
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            .testTag("import_file_button"),
      ) {
        Text(
          text = "📥 Import File",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
      }
    }

    if (!statusMessage.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = statusMessage,
        color = if (isError) MultiplierRedText else GreenBright,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
      text =
        "Export = မှတ်တမ်းအကုန်ကို haierpay_backup.json File အဖြစ် Downloads ထဲ သိမ်းတယ်။ ဖုန်းပြောင်းရင်/အကောင့်ပြောင်းရင် အဲ့ File ကို Import ပြန်သွင်းရုံနဲ့ Data အကုန် ပြန်ရမယ်။",
      color = TextSecondary,
      fontSize = 12.sp,
      lineHeight = 18.sp,
    )
  }
}
