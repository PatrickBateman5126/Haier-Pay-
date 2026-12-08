package com.example.model

import com.squareup.moshi.JsonClass

enum class Multiplier(val code: String, val label: String) {
  NONE("", "–"),
  ONE("1", "1"),
  TWO("2", "2"),
  THREE("3", "3"),
  HOLIDAY("H", "Holiday");

  companion object {
    fun fromCode(code: String?): Multiplier =
      entries.firstOrNull { it.code == code } ?: NONE
  }
}

enum class PeriodType(val code: String, val label: String) {
  FIRST_HALF("1-15", "1–15"),
  SECOND_HALF("16-end", "16–လကုန်");

  companion object {
    fun fromCode(code: String?): PeriodType =
      entries.firstOrNull { it.code == code } ?: FIRST_HALF
  }
}

@JsonClass(generateAdapter = true)
data class RatesConfig(
  val dayRate: String = "357",
  val otRate: String = "66.9",
  val defaultOtHours: String = "2.5",
  val mealRate: String = "30",
  val nightRate: String = "130",
  val ssoRate: String = "196",
  val bonusAmount: String = "1000",
  val bonusEnabled: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class WorkDayRow(
  val id: Int,
  val date: String = "", // DD-MM-YYYY
  val dayOfWeek: String = "–", // Mon..Sun or –
  val multiplierCode: String = "", // "", "1", "2", "3", "H"
  val otHours: String = "2.5",
  val previousOtHours: String = "2.5",
  val nightShift: Boolean = false,
) {
  val multiplier: Multiplier
    get() = Multiplier.fromCode(multiplierCode)
}

@JsonClass(generateAdapter = true)
data class CurrentCalculatorState(
  val rates: RatesConfig = RatesConfig(),
  val selectedYearMonth: String = "2026-10", // YYYY-MM
  val selectedPeriodCode: String = PeriodType.FIRST_HALF.code,
  val rows: List<WorkDayRow> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SavedSalaryRecord(
  val recordKey: String, // e.g. "2026-10_1-15"
  val yearMonth: String, // e.g. "2026-10"
  val periodCode: String, // "1-15" or "16-end"
  val savedAtIso: String, // ISO-8601 timestamp
  val savedDateDisplay: String, // D.MM.YYYY
  val rates: RatesConfig,
  val rows: List<WorkDayRow>, // entered rows snapshot
  val netPay: Double,
)

@JsonClass(generateAdapter = true)
data class HaierBackupPayload(
  val app: String = "haierpay-backup",
  val v: Int = 1,
  val exportedAt: String,
  val records: Map<String, SavedSalaryRecord> = emptyMap(),
  val current: CurrentCalculatorState = CurrentCalculatorState(),
)

data class SalaryBreakdown(
  val day1Count: Int = 0,
  val day1Rate: Double = 0.0,
  val day1Total: Double = 0.0,
  val day2Count: Int = 0,
  val day2Rate: Double = 0.0,
  val day2Total: Double = 0.0,
  val day3Count: Int = 0,
  val day3Rate: Double = 0.0,
  val day3Total: Double = 0.0,
  val holidayCount: Int = 0,
  val ot1Hours: Double = 0.0,
  val ot1Rate: Double = 0.0,
  val ot1Total: Double = 0.0,
  val ot2Hours: Double = 0.0,
  val ot2Rate: Double = 0.0,
  val ot2Total: Double = 0.0,
  val ot3Hours: Double = 0.0,
  val ot3Rate: Double = 0.0,
  val ot3Total: Double = 0.0,
  val mealCount: Int = 0,
  val mealRate: Double = 0.0,
  val mealTotal: Double = 0.0,
  val nightCount: Int = 0,
  val nightRate: Double = 0.0,
  val nightTotal: Double = 0.0,
  val enteredDaysCount: Int = 0,
  val gross: Double = 0.0,
  val bonus: Double = 0.0,
  val sso: Double = 0.0,
  val net: Double = 0.0,
) {
  val grossPlusBonus: Double
    get() = gross + bonus
}
