package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.SalaryCalculatorEngine
import com.example.domain.YearMonthValue
import com.example.ui.theme.AppBackground
import com.example.ui.theme.ButtonBackground
import com.example.ui.theme.ButtonTextMint
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.GreenBright
import com.example.ui.theme.HeadingBlue
import com.example.ui.theme.HolidayYellow
import com.example.ui.theme.PrimaryButtonBackground
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Calendar
import java.util.GregorianCalendar

@Composable
fun CalendarPickerDialog(
  initialDateDdMmYyyy: String,
  fallbackYearMonth: String,
  onSelectDate: (String) -> Unit,
  onClearDate: () -> Unit,
  onDismiss: () -> Unit,
) {
  val todayCal = remember { Calendar.getInstance() }
  val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
  val todayMonth = todayCal.get(Calendar.MONTH) + 1
  val todayYear = todayCal.get(Calendar.YEAR)

  val selectedParts = remember(initialDateDdMmYyyy) {
    SalaryCalculatorEngine.parseDateParts(initialDateDdMmYyyy)
  }

  val initialMonth =
    remember(selectedParts, fallbackYearMonth) {
      if (selectedParts != null) {
        YearMonthValue(selectedParts.third, selectedParts.second)
      } else {
        YearMonthValue.fromKey(fallbackYearMonth) ?: YearMonthValue.current(todayCal)
      }
    }

  var displayedMonth by remember { mutableStateOf(initialMonth) }

  val calendarCells =
    remember(displayedMonth) {
      buildMonthGrid(displayedMonth)
    }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = CardBackground,
      modifier =
        Modifier
          .fillMaxWidth()
          .border(1.5.dp, CardBorder, RoundedCornerShape(16.dp))
          .testTag("calendar_picker_dialog"),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Month navigation header: ‹ | Month Year | ›
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ButtonBackground)
                .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                .clickable { displayedMonth = displayedMonth.plusMonths(-1) }
                .testTag("calendar_prev_month"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "‹",
              color = ButtonTextMint,
              fontSize = 22.sp,
              fontWeight = FontWeight.Bold,
            )
          }

          Text(
            text = displayedMonth.displayTitle(),
            color = HeadingBlue,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )

          Box(
            modifier =
              Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ButtonBackground)
                .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                .clickable { displayedMonth = displayedMonth.plusMonths(1) }
                .testTag("calendar_next_month"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "›",
              color = ButtonTextMint,
              fontSize = 22.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Weekday headers: Su Mo Tu We Th Fr Sa
        val headers = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
        Row(modifier = Modifier.fillMaxWidth()) {
          headers.forEach { dayName ->
            Text(
              text = dayName,
              color = TextSecondary,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 6-week day grid
        calendarCells.chunked(7).forEach { week ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            week.forEach { cell ->
              val isCurrentMonth = cell.isCurrentMonth
              val isToday =
                isCurrentMonth &&
                  cell.day == todayDay &&
                  displayedMonth.month == todayMonth &&
                  displayedMonth.year == todayYear
              val isSelected =
                isCurrentMonth &&
                  selectedParts != null &&
                  cell.day == selectedParts.first &&
                  displayedMonth.month == selectedParts.second &&
                  displayedMonth.year == selectedParts.third

              val bgColor =
                when {
                  isSelected -> GreenBright
                  isCurrentMonth -> AppBackground
                  else -> Color.Transparent
                }

              val borderColor =
                when {
                  isSelected -> GreenBright
                  isToday -> HolidayYellow
                  isCurrentMonth -> CardBorder
                  else -> Color.Transparent
                }

              val textColor =
                when {
                  isSelected -> AppBackground
                  isCurrentMonth -> TextPrimary
                  else -> TextMuted.copy(alpha = 0.4f)
                }

              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .then(
                      if (borderColor != Color.Transparent) {
                        Modifier.border(
                          width = if (isToday) 1.5.dp else 1.dp,
                          color = borderColor,
                          shape = RoundedCornerShape(8.dp),
                        )
                      } else {
                        Modifier
                      }
                    )
                    .then(
                      if (isCurrentMonth) {
                        Modifier.clickable {
                          onSelectDate(
                            SalaryCalculatorEngine.formatDateDdMmYyyy(
                              cell.day,
                              displayedMonth.month,
                              displayedMonth.year,
                            )
                          )
                        }
                      } else {
                        Modifier
                      }
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = cell.day.toString(),
                  color = textColor,
                  fontSize = 13.sp,
                  fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom 3 buttons: Today | Clear | Close
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = {
              onSelectDate(
                SalaryCalculatorEngine.formatDateDdMmYyyy(todayDay, todayMonth, todayYear)
              )
            },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = PrimaryButtonBackground,
                contentColor = ButtonTextMint,
              ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).testTag("calendar_today_button"),
          ) {
            Text(text = "Today", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = onClearDate,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ButtonBackground,
                contentColor = ButtonTextMint,
              ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).testTag("calendar_clear_button"),
          ) {
            Text(text = "Clear", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = onDismiss,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ButtonBackground,
                contentColor = ButtonTextMint,
              ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).testTag("calendar_close_button"),
          ) {
            Text(text = "Close", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

private data class CalendarGridCell(
  val day: Int,
  val isCurrentMonth: Boolean,
)

private fun buildMonthGrid(ym: YearMonthValue): List<CalendarGridCell> {
  val firstCal = GregorianCalendar(ym.year, ym.month - 1, 1)
  val firstDayOfWeek = firstCal.get(Calendar.DAY_OF_WEEK) // 1 = Sun .. 7 = Sat
  val leadingDays = firstDayOfWeek - Calendar.SUNDAY

  val prevMonth = ym.plusMonths(-1)
  val prevDays = prevMonth.daysInMonth()
  val currDays = ym.daysInMonth()

  val cells = mutableListOf<CalendarGridCell>()

  for (i in leadingDays downTo 1) {
    cells.add(CalendarGridCell(day = prevDays - i + 1, isCurrentMonth = false))
  }
  for (d in 1..currDays) {
    cells.add(CalendarGridCell(day = d, isCurrentMonth = true))
  }
  val totalCells = if (cells.size <= 35) 35 else 42
  var nextDay = 1
  while (cells.size < totalCells) {
    cells.add(CalendarGridCell(day = nextDay++, isCurrentMonth = false))
  }
  return cells
}
