package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.SalaryCalculatorEngine
import com.example.domain.YearMonthValue
import com.example.model.CurrentCalculatorState
import com.example.model.HaierBackupPayload
import com.example.model.PeriodType
import com.example.model.RatesConfig
import com.example.model.SavedSalaryRecord
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.salaryDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "haier_salary_prefs"
)

data class StoredAppState(
  val current: CurrentCalculatorState,
  val records: Map<String, SavedSalaryRecord>,
)

class SalaryRepository(private val context: Context) {

  private val moshi: Moshi =
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()

  private val currentAdapter = moshi.adapter(CurrentCalculatorState::class.java)
  private val recordsMapType =
    Types.newParameterizedType(Map::class.java, String::class.java, SavedSalaryRecord::class.java)
  private val recordsAdapter = moshi.adapter<Map<String, SavedSalaryRecord>>(recordsMapType)
  private val backupAdapter = moshi.adapter(HaierBackupPayload::class.java).indent("  ")

  private object Keys {
    val CURRENT_JSON = stringPreferencesKey("current_calculator_json")
    val RECORDS_JSON = stringPreferencesKey("saved_records_json")
  }

  private fun defaultCurrentState(): CurrentCalculatorState {
    val ym = YearMonthValue.current()
    val period = SalaryCalculatorEngine.defaultPeriodForToday()
    val rates = RatesConfig()
    val rows =
      SalaryCalculatorEngine.ensureRowsForPeriod(
        existingRows = emptyList(),
        defaultOtHours = rates.defaultOtHours,
        targetCount = ym.rowCountForPeriod(period),
      )
    return CurrentCalculatorState(
      rates = rates,
      selectedYearMonth = ym.toKey(),
      selectedPeriodCode = period.code,
      rows = rows,
    )
  }

  val appStateFlow: Flow<StoredAppState> =
    context.salaryDataStore.data.map { prefs ->
      val currentJson = prefs[Keys.CURRENT_JSON]
      val recordsJson = prefs[Keys.RECORDS_JSON]

      val current =
        currentJson?.let { runCatching { currentAdapter.fromJson(it) }.getOrNull() }
          ?: defaultCurrentState()

      val normalizedCurrent = normalizeCurrentState(current)

      val records =
        recordsJson?.let { runCatching { recordsAdapter.fromJson(it) }.getOrNull() }
          ?: emptyMap()

      StoredAppState(current = normalizedCurrent, records = records)
    }

  private fun normalizeCurrentState(state: CurrentCalculatorState): CurrentCalculatorState {
    val ym = YearMonthValue.fromKey(state.selectedYearMonth) ?: YearMonthValue.current()
    val period = PeriodType.fromCode(state.selectedPeriodCode)
    val rows =
      SalaryCalculatorEngine.ensureRowsForPeriod(
        existingRows = state.rows,
        defaultOtHours = state.rates.defaultOtHours,
        targetCount = ym.rowCountForPeriod(period),
      )
    return state.copy(
      selectedYearMonth = ym.toKey(),
      selectedPeriodCode = period.code,
      rows = rows,
    )
  }

  suspend fun saveCurrentState(state: CurrentCalculatorState) {
    val json = currentAdapter.toJson(state)
    context.salaryDataStore.edit { prefs ->
      prefs[Keys.CURRENT_JSON] = json
    }
  }

  suspend fun saveRecord(record: SavedSalaryRecord) {
    context.salaryDataStore.edit { prefs ->
      val existing =
        prefs[Keys.RECORDS_JSON]?.let {
          runCatching { recordsAdapter.fromJson(it) }.getOrNull()
        } ?: emptyMap()
      val updated = existing.toMutableMap().apply { put(record.recordKey, record) }
      prefs[Keys.RECORDS_JSON] = recordsAdapter.toJson(updated)
    }
  }

  suspend fun deleteRecord(recordKey: String) {
    context.salaryDataStore.edit { prefs ->
      val existing =
        prefs[Keys.RECORDS_JSON]?.let {
          runCatching { recordsAdapter.fromJson(it) }.getOrNull()
        } ?: emptyMap()
      val updated = existing.toMutableMap().apply { remove(recordKey) }
      prefs[Keys.RECORDS_JSON] = recordsAdapter.toJson(updated)
    }
  }

  suspend fun exportBackupJson(): String {
    val state = appStateFlow.first()
    val payload =
      HaierBackupPayload(
        app = "haierpay-backup",
        v = 1,
        exportedAt = SalaryCalculatorEngine.formatIsoTimestamp(),
        records = state.records,
        current = state.current,
      )
    return backupAdapter.toJson(payload)
  }

  fun parseBackupJson(json: String): Result<HaierBackupPayload> = runCatching {
    val payload =
      backupAdapter.fromJson(json)
        ?: throw IllegalArgumentException("Backup JSON ဖတ်၍မရပါ။")
    if (payload.app != "haierpay-backup") {
      throw IllegalArgumentException("haierpay-backup File မဟုတ်ပါ။")
    }
    payload
  }

  suspend fun restoreBackup(payload: HaierBackupPayload) {
    val normalizedCurrent = normalizeCurrentState(payload.current)
    val currentJson = currentAdapter.toJson(normalizedCurrent)
    val recordsJson = recordsAdapter.toJson(payload.records)
    context.salaryDataStore.edit { prefs ->
      prefs[Keys.CURRENT_JSON] = currentJson
      prefs[Keys.RECORDS_JSON] = recordsJson
    }
  }
}
