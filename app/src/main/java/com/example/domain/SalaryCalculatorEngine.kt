package com.example.domain

import com.example.model.Multiplier
import com.example.model.PeriodType
import com.example.model.RatesConfig
import com.example.model.SalaryBreakdown
import com.example.model.WorkDayRow
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class YearMonthValue(val year: Int, val month: Int) : Comparable<YearMonthValue> {
  init {
    require(month in 1..12) { "Month must be 1..12, got $month" }
  }

  fun toKey(): String = String.format(Locale.US, "%04d-%02d", year, month)

  fun daysInMonth(): Int {
    val cal = GregorianCalendar(year, month - 1, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  }

  fun rowCountForPeriod(period: PeriodType): Int =
    when (period) {
      PeriodType.FIRST_HALF -> 15
      PeriodType.SECOND_HALF -> daysInMonth() - 15
    }

  fun displayTitle(): String = "${MONTH_NAMES[month - 1]} $year"

  fun plusMonths(delta: Int): YearMonthValue {
    val totalMonths = year * 12 + (month - 1) + delta
    val newYear = Math.floorDiv(totalMonths, 12)
    val newMonth = Math.floorMod(totalMonths, 12) + 1
    return YearMonthValue(newYear, newMonth)
  }

  override fun compareTo(other: YearMonthValue): Int {
    val yearDiff = year.compareTo(other.year)
    return if (yearDiff != 0) yearDiff else month.compareTo(other.month)
  }

  companion object {
    private val MONTH_NAMES =
      listOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )

    val START_MONTH = YearMonthValue(2026, 10) // October 2026

    fun fromKey(key: String?): YearMonthValue? {
      if (key.isNullOrBlank()) return null
      val parts = key.split("-")
      if (parts.size != 2) return null
      val y = parts[0].toIntOrNull() ?: return null
      val m = parts[1].toIntOrNull() ?: return null
      if (m !in 1..12) return null
      return YearMonthValue(y, m)
    }

    fun current(now: Calendar = Calendar.getInstance()): YearMonthValue {
      val currentYm = YearMonthValue(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1)
      return if (currentYm < START_MONTH) START_MONTH else currentYm
    }
  }
}

object SalaryCalculatorEngine {
  private val moneyFormat =
    DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US)).apply {
      isGroupingUsed = true
    }

  private val weekdayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

  fun availableMonths(now: Calendar = Calendar.getInstance()): List<YearMonthValue> {
    val end = YearMonthValue.current(now)
    val list = mutableListOf<YearMonthValue>()
    var cursor = YearMonthValue.START_MONTH
    while (cursor <= end) {
      list.add(cursor)
      cursor = cursor.plusMonths(1)
    }
    return list
  }

  fun defaultPeriodForToday(now: Calendar = Calendar.getInstance()): PeriodType {
    val day = now.get(Calendar.DAY_OF_MONTH)
    return if (day <= 15) PeriodType.FIRST_HALF else PeriodType.SECOND_HALF
  }

  fun ensureRowsForPeriod(
    existingRows: List<WorkDayRow>,
    defaultOtHours: String,
    targetCount: Int,
  ): List<WorkDayRow> {
    // Keep up to 16 rows internally so switching 16 -> 15 -> 16 never discards row 16 data
    val maxRows = maxOf(16, targetCount, existingRows.size)
    return (0 until maxRows).map { index ->
      existingRows.getOrNull(index)?.copy(id = index)
        ?: WorkDayRow(
          id = index,
          otHours = defaultOtHours,
          previousOtHours = defaultOtHours,
        )
    }
  }

  fun parseNumber(text: String): Double =
    text.trim().replace(",", "").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

  fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0

  fun formatMoney(value: Double): String = moneyFormat.format(round2(value))

  fun formatNumber(value: Double): String = moneyFormat.format(round2(value))

  fun parseDateParts(ddMmYyyy: String): Triple<Int, Int, Int>? {
    val trimmed = ddMmYyyy.trim()
    val parts = trimmed.split("-")
    if (parts.size != 3) return null
    val d = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val y = parts[2].toIntOrNull() ?: return null
    if (m !in 1..12 || y < 1900 || y > 2200) return null
    val maxDays = YearMonthValue(y, m).daysInMonth()
    if (d !in 1..maxDays) return null
    return Triple(d, m, y)
  }

  fun formatDateDdMmYyyy(day: Int, month: Int, year: Int): String =
    String.format(Locale.US, "%02d-%02d-%04d", day, month, year)

  fun dayOfWeekFromDate(ddMmYyyy: String): String {
    val (d, m, y) = parseDateParts(ddMmYyyy) ?: return "–"
    val cal = GregorianCalendar(y, m - 1, d)
    val dow = cal.get(Calendar.DAY_OF_WEEK) // 1 = Sun .. 7 = Sat
    return weekdayLabels.getOrElse(dow - 1) { "–" }
  }

  fun formatSavedDateDisplay(cal: Calendar = Calendar.getInstance()): String {
    val d = cal.get(Calendar.DAY_OF_MONTH)
    val m = cal.get(Calendar.MONTH) + 1
    val y = cal.get(Calendar.YEAR)
    return String.format(Locale.US, "%d.%02d.%04d", d, m, y)
  }

  fun formatIsoTimestamp(cal: Calendar = Calendar.getInstance()): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(cal.time)
  }

  fun calculateDayTotal(row: WorkDayRow, rates: RatesConfig): Double? {
    val dayRate = parseNumber(rates.dayRate)
    val otRate = parseNumber(rates.otRate)
    val mealRate = parseNumber(rates.mealRate)
    val nightRate = parseNumber(rates.nightRate)
    val ot = parseNumber(row.otHours)

    return when (row.multiplier) {
      Multiplier.NONE -> null
      Multiplier.HOLIDAY -> 0.0
      Multiplier.ONE -> {
        val meal = if (ot > 0.0) mealRate else 0.0
        val night = if (row.nightShift) nightRate else 0.0
        round2(dayRate + (ot * otRate) + meal + night)
      }
      Multiplier.TWO -> {
        val meal = if (ot > 0.0) mealRate else 0.0
        val night = if (row.nightShift) nightRate else 0.0
        round2((dayRate * 2.0) + (ot * otRate * 2.0) + meal + night)
      }
      Multiplier.THREE -> {
        val meal = if (ot > 0.0) mealRate else 0.0
        val night = if (row.nightShift) nightRate else 0.0
        round2((dayRate * 3.0) + (ot * otRate * 2.0) + meal + night)
      }
    }
  }

  fun calculateBreakdown(visibleRows: List<WorkDayRow>, rates: RatesConfig): SalaryBreakdown {
    val dayRate = parseNumber(rates.dayRate)
    val otRate = parseNumber(rates.otRate)
    val mealRate = parseNumber(rates.mealRate)
    val nightRate = parseNumber(rates.nightRate)
    val ssoRate = parseNumber(rates.ssoRate)
    val bonusAmount = parseNumber(rates.bonusAmount)

    var day1Count = 0
    var day2Count = 0
    var day3Count = 0
    var holidayCount = 0
    var ot1Hours = 0.0
    var ot2Hours = 0.0
    var ot3Hours = 0.0
    var mealCount = 0
    var nightCount = 0
    var gross = 0.0

    visibleRows.forEach { row ->
      val ot = parseNumber(row.otHours)
      when (row.multiplier) {
        Multiplier.NONE -> Unit
        Multiplier.HOLIDAY -> {
          holidayCount++
        }
        Multiplier.ONE -> {
          day1Count++
          ot1Hours += ot
          if (ot > 0.0) mealCount++
          if (row.nightShift) nightCount++
          gross += calculateDayTotal(row, rates) ?: 0.0
        }
        Multiplier.TWO -> {
          day2Count++
          ot2Hours += ot
          if (ot > 0.0) mealCount++
          if (row.nightShift) nightCount++
          gross += calculateDayTotal(row, rates) ?: 0.0
        }
        Multiplier.THREE -> {
          day3Count++
          ot3Hours += ot
          if (ot > 0.0) mealCount++
          if (row.nightShift) nightCount++
          gross += calculateDayTotal(row, rates) ?: 0.0
        }
      }
    }

    val enteredDaysCount = day1Count + day2Count + day3Count + holidayCount
    val hasEnteredDay = enteredDaysCount > 0

    val bonus = if (hasEnteredDay && rates.bonusEnabled) round2(bonusAmount) else 0.0
    val sso = if (hasEnteredDay) round2(ssoRate) else 0.0
    val grossRounded = round2(gross)
    val net = round2(grossRounded + bonus - sso)

    val day1Rate = round2(dayRate)
    val day2Rate = round2(dayRate * 2.0)
    val day3Rate = round2(dayRate * 3.0)
    val ot1Rate = round2(otRate)
    val ot2Rate = round2(otRate * 2.0)

    return SalaryBreakdown(
      day1Count = day1Count,
      day1Rate = day1Rate,
      day1Total = round2(day1Count * day1Rate),
      day2Count = day2Count,
      day2Rate = day2Rate,
      day2Total = round2(day2Count * day2Rate),
      day3Count = day3Count,
      day3Rate = day3Rate,
      day3Total = round2(day3Count * day3Rate),
      holidayCount = holidayCount,
      ot1Hours = round2(ot1Hours),
      ot1Rate = ot1Rate,
      ot1Total = round2(ot1Hours * ot1Rate),
      ot2Hours = round2(ot2Hours),
      ot2Rate = ot2Rate,
      ot2Total = round2(ot2Hours * ot2Rate),
      ot3Hours = round2(ot3Hours),
      ot3Rate = ot2Rate,
      ot3Total = round2(ot3Hours * ot2Rate),
      mealCount = mealCount,
      mealRate = round2(mealRate),
      mealTotal = round2(mealCount * mealRate),
      nightCount = nightCount,
      nightRate = round2(nightRate),
      nightTotal = round2(nightCount * nightRate),
      enteredDaysCount = enteredDaysCount,
      gross = grossRounded,
      bonus = bonus,
      sso = sso,
      net = net,
    )
  }

  fun detectPeriodMismatch(
    visibleRows: List<WorkDayRow>,
    selectedPeriod: PeriodType,
  ): PeriodType? {
    val activeRowsWithDates =
      visibleRows.filter { it.multiplier != Multiplier.NONE && parseDateParts(it.date) != null }
    val targetRows =
      if (activeRowsWithDates.isNotEmpty()) {
        activeRowsWithDates
      } else {
        visibleRows.filter { parseDateParts(it.date) != null }
      }

    if (targetRows.isEmpty()) return null
    val days = targetRows.mapNotNull { parseDateParts(it.date)?.first }
    if (days.isEmpty()) return null

    return when (selectedPeriod) {
      PeriodType.FIRST_HALF -> if (days.all { it >= 16 }) PeriodType.SECOND_HALF else null
      PeriodType.SECOND_HALF -> if (days.all { it in 1..15 }) PeriodType.FIRST_HALF else null
    }
  }

  fun makeRecordKey(yearMonth: String, periodCode: String): String = "${yearMonth}_${periodCode}"
}
