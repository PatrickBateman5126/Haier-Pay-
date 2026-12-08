package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SalaryCalculatorEngine
import com.example.model.SalaryBreakdown
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.GreenBright
import com.example.ui.theme.HeadingBlue
import com.example.ui.theme.PureRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BreakdownCard(
  breakdown: SalaryBreakdown,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CardBackground)
        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        .padding(16.dp),
  ) {
    Text(
      text = "📊 အကျဉ်းချုပ်",
      color = HeadingBlue,
      fontSize = 17.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(12.dp))

    if (breakdown.day1Count > 0) {
      BreakdownLine(
        label = "1ဆ: ${breakdown.day1Count} ရက် × ${SalaryCalculatorEngine.formatNumber(breakdown.day1Rate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.day1Total)} ဘတ်",
      )
    }
    if (breakdown.day2Count > 0) {
      BreakdownLine(
        label = "2ဆ: ${breakdown.day2Count} ရက် × ${SalaryCalculatorEngine.formatNumber(breakdown.day2Rate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.day2Total)} ဘတ်",
      )
    }
    if (breakdown.day3Count > 0) {
      BreakdownLine(
        label = "3ဆ: ${breakdown.day3Count} ရက် × ${SalaryCalculatorEngine.formatNumber(breakdown.day3Rate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.day3Total)} ဘတ်",
      )
    }
    if (breakdown.ot1Hours > 0.0) {
      BreakdownLine(
        label = "OT: ${SalaryCalculatorEngine.formatNumber(breakdown.ot1Hours)} နာရီ × ${SalaryCalculatorEngine.formatNumber(breakdown.ot1Rate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.ot1Total)} ဘတ်",
      )
    }
    if (breakdown.ot2Hours > 0.0) {
      BreakdownLine(
        label = "2ဆ OT: ${SalaryCalculatorEngine.formatNumber(breakdown.ot2Hours)} နာရီ × ${SalaryCalculatorEngine.formatNumber(breakdown.ot2Rate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.ot2Total)} ဘတ်",
      )
    }
    if (breakdown.ot3Hours > 0.0) {
      BreakdownLine(
        label = "3ဆ OT: ${SalaryCalculatorEngine.formatNumber(breakdown.ot3Hours)} နာရီ × ${SalaryCalculatorEngine.formatNumber(breakdown.ot3Rate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.ot3Total)} ဘတ်",
      )
    }
    if (breakdown.mealCount > 0) {
      BreakdownLine(
        label = "ထမင်းကြေး: ${breakdown.mealCount} × ${SalaryCalculatorEngine.formatNumber(breakdown.mealRate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.mealTotal)} ဘတ်",
      )
    }
    if (breakdown.nightCount > 0) {
      BreakdownLine(
        label = "ညဆိုင်းကြေး: ${breakdown.nightCount} × ${SalaryCalculatorEngine.formatNumber(breakdown.nightRate)}",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.nightTotal)} ဘတ်",
      )
    }
    if (breakdown.bonus > 0.0) {
      BreakdownLine(
        label = "ရက်မှန်ကြေး:",
        amount = "${SalaryCalculatorEngine.formatMoney(breakdown.bonus)} ဘတ်",
      )
    }

    HorizontalDivider(
      color = DividerSubtle,
      thickness = 1.dp,
      modifier = Modifier.padding(vertical = 8.dp),
    )

    BreakdownLine(
      label = "စုစုပေါင်း:",
      amount = "${SalaryCalculatorEngine.formatMoney(breakdown.grossPlusBonus)} ဘတ်",
      labelColor = TextPrimary,
      amountColor = TextPrimary,
      bold = true,
    )

    BreakdownLine(
      label = "ပကန်ဆံခွန်:",
      amount = if (breakdown.sso > 0.0) "−${SalaryCalculatorEngine.formatMoney(breakdown.sso)} ဘတ်" else "0 ဘတ်",
      labelColor = PureRed,
      amountColor = PureRed,
      bold = true,
    )

    HorizontalDivider(
      color = GreenBright.copy(alpha = 0.45f),
      thickness = 1.dp,
      modifier = Modifier.padding(vertical = 8.dp),
    )

    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Final Total:",
        color = GreenBright,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "${SalaryCalculatorEngine.formatMoney(breakdown.net)} ဘတ်",
        color = GreenBright,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun BreakdownLine(
  label: String,
  amount: String,
  labelColor: Color = TextSecondary,
  amountColor: Color = TextPrimary,
  bold: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      color = labelColor,
      fontSize = 13.sp,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
      modifier = Modifier.weight(1f).padding(end = 8.dp),
    )
    Text(
      text = amount,
      color = amountColor,
      fontSize = 13.sp,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
      textAlign = TextAlign.End,
    )
  }
}
