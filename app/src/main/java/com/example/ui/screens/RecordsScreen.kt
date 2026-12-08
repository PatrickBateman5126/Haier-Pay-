package com.example.ui.screens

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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SalaryCalculatorEngine
import com.example.domain.YearMonthValue
import com.example.model.PeriodType
import com.example.model.SavedSalaryRecord
import com.example.ui.SalaryUiState
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.GreenBright
import com.example.ui.theme.HeadingBlue
import com.example.ui.theme.SavedDateOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RecordsScreen(
  uiState: SalaryUiState,
  onOpenRecordDetail: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val months = uiState.availableMonths // Oldest first (October 2026 .. current)
  val totalSavedCount = uiState.records.size
  val totalNetSum = uiState.records.values.sumOf { it.netPay }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    items(months, key = { it.toKey() }) { ym ->
      Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
        MonthRecordCard(
          yearMonth = ym,
          firstHalfRecord =
            uiState.records[SalaryCalculatorEngine.makeRecordKey(ym.toKey(), PeriodType.FIRST_HALF.code)],
          secondHalfRecord =
            uiState.records[SalaryCalculatorEngine.makeRecordKey(ym.toKey(), PeriodType.SECOND_HALF.code)],
          onOpenRecordDetail = onOpenRecordDetail,
        )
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
        ) {
          HorizontalDivider(color = GreenBright, thickness = 1.5.dp)
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "စုစုပေါင်းရရှိငွေ",
              color = TextPrimary,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${SalaryCalculatorEngine.formatMoney(totalNetSum)} ဘတ်",
              color = GreenBright,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.testTag("records_grand_total"),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "မှတ်တမ်းရှိတဲ့ ကာလ $totalSavedCount ခု စုစုပေါင်း — မှတ်တမ်း သိမ်းလိုက်တိုင်း အလိုအလျောက် ပေါင်းသွားမယ်။",
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
          )
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun MonthRecordCard(
  yearMonth: YearMonthValue,
  firstHalfRecord: SavedSalaryRecord?,
  secondHalfRecord: SavedSalaryRecord?,
  onOpenRecordDetail: (String) -> Unit,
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
      text = yearMonth.displayTitle(),
      color = HeadingBlue,
      fontSize = 17.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(10.dp))

    PeriodRecordRow(
      period = PeriodType.FIRST_HALF,
      record = firstHalfRecord,
      onClick = { firstHalfRecord?.let { onOpenRecordDetail(it.recordKey) } },
    )

    Spacer(modifier = Modifier.height(8.dp))

    PeriodRecordRow(
      period = PeriodType.SECOND_HALF,
      record = secondHalfRecord,
      onClick = { secondHalfRecord?.let { onOpenRecordDetail(it.recordKey) } },
    )
  }
}

@Composable
private fun PeriodRecordRow(
  period: PeriodType,
  record: SavedSalaryRecord?,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .sizeIn(minHeight = 52.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(AppBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
        .then(
          if (record != null) {
            Modifier.clickable(onClick = onClick).testTag("record_row_${record.recordKey}")
          } else {
            Modifier
          }
        )
        .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = period.label,
        color = TextPrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
      )
      if (record != null) {
        Text(
          text = record.savedDateDisplay,
          color = SavedDateOrange,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    if (record != null) {
      Text(
        text = "${SalaryCalculatorEngine.formatMoney(record.netPay)} ဘတ်",
        color = GreenBright,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
      )
    } else {
      Text(
        text = "မှတ်တမ်းမရှိသေးပါ",
        color = TextMuted,
        fontSize = 13.sp,
      )
    }
  }
}
