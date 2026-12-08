package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SalaryCalculatorEngine
import com.example.domain.YearMonthValue
import com.example.model.Multiplier
import com.example.model.PeriodType
import com.example.model.SavedSalaryRecord
import com.example.model.WorkDayRow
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RecordDetailScreen(
  record: SavedSalaryRecord,
  onBack: () -> Unit,
  onReopenInCalculator: () -> Unit,
  onDeleteRecord: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val ym = YearMonthValue.fromKey(record.yearMonth)
  val period = PeriodType.fromCode(record.periodCode)
  val titlePrefix = "${ym?.displayTitle() ?: record.yearMonth} • ${period.label}"

  val breakdown =
    remember(record) {
      SalaryCalculatorEngine.calculateBreakdown(record.rows, record.rates)
    }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = onBack,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ButtonBackground,
                contentColor = ButtonTextMint,
              ),
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier
                .sizeIn(minHeight = 48.dp)
                .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                .testTag("detail_back_button"),
          ) {
            Text(text = "‹ နောက်သို့", fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text =
              buildAnnotatedString {
                withStyle(SpanStyle(color = HeadingBlue, fontWeight = FontWeight.Bold)) {
                  append("$titlePrefix (")
                }
                withStyle(SpanStyle(color = SavedDateOrange, fontWeight = FontWeight.Bold)) {
                  append(record.savedDateDisplay)
                }
                withStyle(SpanStyle(color = HeadingBlue, fontWeight = FontWeight.Bold)) {
                  append(" သိမ်း)")
                }
              },
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        DetailTableCard(record = record)
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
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
          DetailSummaryRow(
            label = "စုစုပေါင်း (${record.rows.size} ရက်)",
            amount = "${SalaryCalculatorEngine.formatMoney(breakdown.gross)} ဘတ်",
            textColor = TextPrimary,
          )
          DetailSummaryRow(
            label = "ရက်မှန်ကြေး",
            amount = "${SalaryCalculatorEngine.formatMoney(breakdown.bonus)} ဘတ်",
            textColor = TextPrimary,
          )
          DetailSummaryRow(
            label = "ပကန်ဆံခွန် (−)",
            amount =
              if (breakdown.sso > 0.0) "−${SalaryCalculatorEngine.formatMoney(breakdown.sso)} ဘတ်"
              else "0 ဘတ်",
            textColor = PureRed,
            bold = true,
          )
          HorizontalDivider(color = DividerSubtle, thickness = 1.dp)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "လက်ငင်းရငွေ",
              color = GreenBright,
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${SalaryCalculatorEngine.formatMoney(breakdown.net)} ဘတ်",
              color = GreenBright,
              fontSize = 19.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        BreakdownCard(breakdown = breakdown)
      }
    }

    item {
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onReopenInCalculator,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = PrimaryButtonBackground,
                contentColor = ButtonTextMint,
              ),
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier
                .weight(1.4f)
                .sizeIn(minHeight = 48.dp)
                .border(1.dp, InputBorderGreen, RoundedCornerShape(10.dp))
                .testTag("detail_reopen_button"),
          ) {
            Text(
              text = "↩ တွက်စက်မှာ ပြန်ဖွင့်မည်",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
          }

          Button(
            onClick = onDeleteRecord,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MultiplierRedBackground,
                contentColor = MultiplierRedText,
              ),
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier
                .weight(0.8f)
                .sizeIn(minHeight = 48.dp)
                .border(1.dp, PureRed, RoundedCornerShape(10.dp))
                .testTag("detail_delete_button"),
          ) {
            Text(
              text = "ဖျက်မည်",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun DetailTableCard(record: SavedSalaryRecord) {
  val hScroll = rememberScrollState()
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CardBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        .padding(14.dp),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .horizontalScroll(hScroll)
          .clip(RoundedCornerShape(10.dp))
          .border(1.dp, CardBorder, RoundedCornerShape(10.dp)),
    ) {
      Row(
        modifier =
          Modifier
            .background(ButtonBackground)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DetailHeaderCell("ရက်စွဲ", 96.dp)
        DetailHeaderCell("နေ့", 48.dp)
        DetailHeaderCell("×", 48.dp)
        DetailHeaderCell("OT", 54.dp)
        DetailHeaderCell("ည", 44.dp)
        DetailHeaderCell("စုစုပေါင်း", 96.dp)
      }

      record.rows.forEach { row ->
        DetailTableRow(row = row, record = record)
      }
    }
  }
}

@Composable
private fun DetailHeaderCell(text: String, width: Dp) {
  Text(
    text = text,
    color = HeadingBlue,
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center,
    modifier = Modifier.width(width),
  )
}

@Composable
private fun DetailTableRow(row: WorkDayRow, record: SavedSalaryRecord) {
  val mult = row.multiplier
  val isRedRow = mult == Multiplier.TWO || mult == Multiplier.THREE
  val isHoliday = mult == Multiplier.HOLIDAY

  val rowBg =
    when {
      isRedRow -> MultiplierRedBackground
      isHoliday -> HolidayRowBackground
      else -> AppBackground
    }
  val textColor =
    when {
      isRedRow -> MultiplierRedText
      isHoliday -> HolidayYellow
      else -> TextPrimary
    }
  val borderColor =
    when {
      isRedRow -> PureRed
      isHoliday -> HolidayYellow.copy(alpha = 0.6f)
      else -> CardBorder
    }

  val totalText =
    if (isHoliday) {
      "–"
    } else {
      SalaryCalculatorEngine.calculateDayTotal(row, record.rates)?.let {
        SalaryCalculatorEngine.formatMoney(it)
      } ?: "–"
    }

  Row(
    modifier =
      Modifier
        .background(rowBg)
        .border(0.5.dp, borderColor)
        .padding(vertical = 8.dp, horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = row.date.ifBlank { "–" },
      color = textColor,
      fontSize = 12.sp,
      textAlign = TextAlign.Center,
      modifier = Modifier.width(96.dp),
    )
    Text(
      text = row.dayOfWeek,
      color = textColor,
      fontSize = 12.sp,
      textAlign = TextAlign.Center,
      modifier = Modifier.width(48.dp),
    )
    Text(
      text = if (isHoliday) "H" else mult.label,
      color = textColor,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.width(48.dp),
    )
    Text(
      text = if (isHoliday) "–" else row.otHours,
      color = textColor,
      fontSize = 12.sp,
      textAlign = TextAlign.Center,
      modifier = Modifier.width(54.dp),
    )
    Text(
      text = if (isHoliday) "–" else if (row.nightShift) "✓" else "–",
      color = textColor,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.width(44.dp),
    )
    Text(
      text = totalText,
      color = if (isRedRow) PureRed else if (isHoliday) HolidayYellow else GreenBright,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.End,
      modifier = Modifier.width(96.dp).padding(end = 4.dp),
    )
  }
}

@Composable
private fun DetailSummaryRow(
  label: String,
  amount: String,
  textColor: androidx.compose.ui.graphics.Color,
  bold: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      color = if (bold) textColor else TextSecondary,
      fontSize = 14.sp,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    )
    Text(
      text = amount,
      color = textColor,
      fontSize = 14.sp,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
    )
  }
}
