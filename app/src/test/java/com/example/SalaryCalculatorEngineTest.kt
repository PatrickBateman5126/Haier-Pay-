package com.example

import com.example.domain.SalaryCalculatorEngine
import com.example.domain.YearMonthValue
import com.example.model.Multiplier
import com.example.model.PeriodType
import com.example.model.RatesConfig
import com.example.model.WorkDayRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.GregorianCalendar

class SalaryCalculatorEngineTest {

  private val defaultRates = RatesConfig()

  @Test
  fun dayCalculation_normal2x3xHoliday_matchesExactSpec() {
    // 1x with 2.5 OT + meal 30 + no night = 357 + 167.25 + 30 = 554.25
    val row1 = WorkDayRow(id = 0, multiplierCode = "1", otHours = "2.5", nightShift = false)
    assertEquals(554.25, SalaryCalculatorEngine.calculateDayTotal(row1, defaultRates)!!, 0.001)

    // 1x with 0 OT = 357 + 0 + 0 (no meal when OT == 0)
    val row1NoOt = WorkDayRow(id = 1, multiplierCode = "1", otHours = "0", nightShift = false)
    assertEquals(357.0, SalaryCalculatorEngine.calculateDayTotal(row1NoOt, defaultRates)!!, 0.001)

    // 2x with 2.5 OT + meal 30 + night 130 = 714 + 334.5 + 30 + 130 = 1208.5
    val row2 = WorkDayRow(id = 2, multiplierCode = "2", otHours = "2.5", nightShift = true)
    assertEquals(1208.5, SalaryCalculatorEngine.calculateDayTotal(row2, defaultRates)!!, 0.001)

    // 3x with 2.5 OT (OT is 2x = 133.8!) + meal 30 = 1071 + 334.5 + 30 = 1435.5
    val row3 = WorkDayRow(id = 3, multiplierCode = "3", otHours = "2.5", nightShift = false)
    assertEquals(1435.5, SalaryCalculatorEngine.calculateDayTotal(row3, defaultRates)!!, 0.001)

    // Holiday = 0
    val rowH = WorkDayRow(id = 4, multiplierCode = "H", otHours = "–", nightShift = false)
    assertEquals(0.0, SalaryCalculatorEngine.calculateDayTotal(rowH, defaultRates)!!, 0.001)

    // Unselected = null
    val rowNone = WorkDayRow(id = 5, multiplierCode = "", otHours = "2.5", nightShift = false)
    assertNull(SalaryCalculatorEngine.calculateDayTotal(rowNone, defaultRates))
  }

  @Test
  fun breakdown_bonusAndSsoOnlyApplyWhenDaysEntered() {
    val emptyRows = List(15) { WorkDayRow(id = it) }
    val emptyBreakdown =
      SalaryCalculatorEngine.calculateBreakdown(
        emptyRows,
        defaultRates.copy(bonusEnabled = true),
      )
    assertEquals(0.0, emptyBreakdown.gross, 0.001)
    assertEquals(0.0, emptyBreakdown.bonus, 0.001)
    assertEquals(0.0, emptyBreakdown.sso, 0.001)
    assertEquals(0.0, emptyBreakdown.net, 0.001)

    val withWork =
      listOf(
        WorkDayRow(id = 0, multiplierCode = "1", otHours = "2.5", nightShift = false),
        WorkDayRow(id = 1, multiplierCode = "3", otHours = "2.5", nightShift = true),
      )
    val breakdown =
      SalaryCalculatorEngine.calculateBreakdown(
        withWork,
        defaultRates.copy(bonusEnabled = true),
      )
    // Day0 = 554.25, Day1 = 1435.5 + 130 = 1565.5 => Gross = 2119.75
    // Bonus = 1000, SSO = 196 => Net = 2923.75
    assertEquals(2119.75, breakdown.gross, 0.001)
    assertEquals(1000.0, breakdown.bonus, 0.001)
    assertEquals(196.0, breakdown.sso, 0.001)
    assertEquals(2923.75, breakdown.net, 0.001)
  }

  @Test
  fun rowCountForPeriod_matchesMonthLengths() {
    assertEquals(15, YearMonthValue(2026, 10).rowCountForPeriod(PeriodType.FIRST_HALF))
    assertEquals(16, YearMonthValue(2026, 10).rowCountForPeriod(PeriodType.SECOND_HALF))
    assertEquals(15, YearMonthValue(2026, 11).rowCountForPeriod(PeriodType.SECOND_HALF))
    assertEquals(13, YearMonthValue(2027, 2).rowCountForPeriod(PeriodType.SECOND_HALF))
    assertEquals(14, YearMonthValue(2028, 2).rowCountForPeriod(PeriodType.SECOND_HALF))
  }

  @Test
  fun dateFormatting_andPeriodMismatch_workCorrectly() {
    assertEquals("Sat", SalaryCalculatorEngine.dayOfWeekFromDate("05-12-2026"))
    assertEquals("1.09.2026", SalaryCalculatorEngine.formatSavedDateDisplay(GregorianCalendar(2026, 8, 1)))

    val firstHalfRows =
      listOf(
        WorkDayRow(id = 0, date = "02-12-2026", multiplierCode = "1"),
        WorkDayRow(id = 1, date = "10-12-2026", multiplierCode = "1"),
      )
    assertEquals(
      PeriodType.FIRST_HALF,
      SalaryCalculatorEngine.detectPeriodMismatch(firstHalfRows, PeriodType.SECOND_HALF),
    )
    assertNull(
      SalaryCalculatorEngine.detectPeriodMismatch(firstHalfRows, PeriodType.FIRST_HALF),
    )
  }
}
