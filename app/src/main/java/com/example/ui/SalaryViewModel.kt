package com.example.ui

import android.app.Application
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SalaryRepository
import com.example.domain.SalaryCalculatorEngine
import com.example.domain.YearMonthValue
import com.example.model.CurrentCalculatorState
import com.example.model.HaierBackupPayload
import com.example.model.Multiplier
import com.example.model.PeriodType
import com.example.model.RatesConfig
import com.example.model.SalaryBreakdown
import com.example.model.SavedSalaryRecord
import com.example.model.WorkDayRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

enum class MainTab {
  CALCULATOR,
  RECORDS,
}

data class PeriodMismatchPrompt(
  val actualPeriod: PeriodType,
  val selectedPeriod: PeriodType,
)

data class SalaryUiState(
  val isLoaded: Boolean = false,
  val activeTab: MainTab = MainTab.CALCULATOR,
  val selectedDetailKey: String? = null,
  val rates: RatesConfig = RatesConfig(),
  val selectedYearMonth: String = YearMonthValue.current().toKey(),
  val selectedPeriod: PeriodType = SalaryCalculatorEngine.defaultPeriodForToday(),
  val allRows: List<WorkDayRow> = emptyList(),
  val visibleRows: List<WorkDayRow> = emptyList(),
  val breakdown: SalaryBreakdown = SalaryBreakdown(),
  val records: Map<String, SavedSalaryRecord> = emptyMap(),
  val availableMonths: List<YearMonthValue> = SalaryCalculatorEngine.availableMonths(),
  val ratesSavedMessage: String? = null,
  val saveRecordStatusMessage: String? = null,
  val saveRecordIsError: Boolean = false,
  val backupStatusMessage: String? = null,
  val backupIsError: Boolean = false,
  val showClearAllDialog: Boolean = false,
  val periodMismatchPrompt: PeriodMismatchPrompt? = null,
  val pendingImportPayload: HaierBackupPayload? = null,
  val pendingReopenRecordKey: String? = null,
  val pendingDeleteRecordKey: String? = null,
  val activeCalendarRowIndex: Int? = null,
)

class SalaryViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = SalaryRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(SalaryUiState())
  val uiState: StateFlow<SalaryUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val initial = repository.appStateFlow.first()
      applyStoredState(initial.current, initial.records)

      repository.appStateFlow.collect { stored ->
        _uiState.update { state ->
          state.copy(
            records = stored.records,
            availableMonths = SalaryCalculatorEngine.availableMonths(),
          )
        }
      }
    }
  }

  private fun applyStoredState(
    current: CurrentCalculatorState,
    records: Map<String, SavedSalaryRecord>,
  ) {
    val ym = YearMonthValue.fromKey(current.selectedYearMonth) ?: YearMonthValue.current()
    val period = PeriodType.fromCode(current.selectedPeriodCode)
    val targetCount = ym.rowCountForPeriod(period)
    val allRows =
      SalaryCalculatorEngine.ensureRowsForPeriod(
        existingRows = current.rows,
        defaultOtHours = current.rates.defaultOtHours,
        targetCount = targetCount,
      )
    val visibleRows = allRows.take(targetCount)
    val breakdown = SalaryCalculatorEngine.calculateBreakdown(visibleRows, current.rates)

    _uiState.update { state ->
      state.copy(
        isLoaded = true,
        rates = current.rates,
        selectedYearMonth = ym.toKey(),
        selectedPeriod = period,
        allRows = allRows,
        visibleRows = visibleRows,
        breakdown = breakdown,
        records = records,
        availableMonths = SalaryCalculatorEngine.availableMonths(),
      )
    }
  }

  private fun updateCalculatorAndPersist(
    rates: RatesConfig = _uiState.value.rates,
    yearMonthKey: String = _uiState.value.selectedYearMonth,
    period: PeriodType = _uiState.value.selectedPeriod,
    rows: List<WorkDayRow> = _uiState.value.allRows,
  ) {
    val ym = YearMonthValue.fromKey(yearMonthKey) ?: YearMonthValue.current()
    val targetCount = ym.rowCountForPeriod(period)
    val normalizedRows =
      SalaryCalculatorEngine.ensureRowsForPeriod(
        existingRows = rows,
        defaultOtHours = rates.defaultOtHours,
        targetCount = targetCount,
      )
    val visibleRows = normalizedRows.take(targetCount)
    val breakdown = SalaryCalculatorEngine.calculateBreakdown(visibleRows, rates)

    _uiState.update { state ->
      state.copy(
        rates = rates,
        selectedYearMonth = ym.toKey(),
        selectedPeriod = period,
        allRows = normalizedRows,
        visibleRows = visibleRows,
        breakdown = breakdown,
      )
    }

    val snapshot =
      CurrentCalculatorState(
        rates = rates,
        selectedYearMonth = ym.toKey(),
        selectedPeriodCode = period.code,
        rows = normalizedRows,
      )
    viewModelScope.launch { repository.saveCurrentState(snapshot) }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update {
      it.copy(
        activeTab = tab,
        selectedDetailKey = if (tab == MainTab.CALCULATOR) null else it.selectedDetailKey,
      )
    }
  }

  fun openRecordDetail(recordKey: String) {
    _uiState.update { it.copy(activeTab = MainTab.RECORDS, selectedDetailKey = recordKey) }
  }

  fun closeRecordDetail() {
    _uiState.update { it.copy(selectedDetailKey = null) }
  }

  fun updateRates(transform: (RatesConfig) -> RatesConfig) {
    val updated = transform(_uiState.value.rates)
    _uiState.update { it.copy(ratesSavedMessage = null) }
    updateCalculatorAndPersist(rates = updated)
  }

  fun saveRatesAndApplyDefaultOt() {
    val currentRates = _uiState.value.rates
    val newDefaultOt = currentRates.defaultOtHours.trim().ifEmpty { "0" }
    val updatedRates = currentRates.copy(defaultOtHours = newDefaultOt)

    val updatedRows =
      _uiState.value.allRows.map { row ->
        val isZeroOt =
          if (row.multiplier == Multiplier.HOLIDAY) {
            SalaryCalculatorEngine.parseNumber(row.previousOtHours) == 0.0
          } else {
            SalaryCalculatorEngine.parseNumber(row.otHours) == 0.0
          }

        if (isZeroOt) {
          row
        } else if (row.multiplier == Multiplier.HOLIDAY) {
          row.copy(previousOtHours = newDefaultOt)
        } else {
          row.copy(otHours = newDefaultOt, previousOtHours = newDefaultOt)
        }
      }

    updateCalculatorAndPersist(rates = updatedRates, rows = updatedRows)
    _uiState.update { it.copy(ratesSavedMessage = "✓ နှုန်းထားများ သိမ်းပြီးပြီ") }
  }

  fun selectMonth(yearMonthKey: String) {
    _uiState.update { it.copy(saveRecordStatusMessage = null) }
    updateCalculatorAndPersist(yearMonthKey = yearMonthKey)
  }

  fun selectPeriod(period: PeriodType) {
    _uiState.update { it.copy(saveRecordStatusMessage = null) }
    updateCalculatorAndPersist(period = period)
  }

  fun openCalendarForRow(rowIndex: Int) {
    _uiState.update { it.copy(activeCalendarRowIndex = rowIndex) }
  }

  fun dismissCalendar() {
    _uiState.update { it.copy(activeCalendarRowIndex = null) }
  }

  fun updateRowDate(rowIndex: Int, newDateDdMmYyyy: String) {
    val dow =
      if (newDateDdMmYyyy.isBlank()) "–"
      else SalaryCalculatorEngine.dayOfWeekFromDate(newDateDdMmYyyy)
    val updatedRows =
      _uiState.value.allRows.mapIndexed { idx, row ->
        if (idx == rowIndex) row.copy(date = newDateDdMmYyyy, dayOfWeek = dow) else row
      }
    updateCalculatorAndPersist(rows = updatedRows)
  }

  fun updateRowMultiplier(rowIndex: Int, newMultiplier: Multiplier) {
    val updatedRows =
      _uiState.value.allRows.mapIndexed { idx, row ->
        if (idx != rowIndex) {
          row
        } else {
          val oldMult = row.multiplier
          when {
            newMultiplier == Multiplier.HOLIDAY && oldMult != Multiplier.HOLIDAY -> {
              row.copy(
                multiplierCode = newMultiplier.code,
                previousOtHours = row.otHours,
                otHours = "–",
                nightShift = false,
              )
            }
            newMultiplier != Multiplier.HOLIDAY && oldMult == Multiplier.HOLIDAY -> {
              row.copy(
                multiplierCode = newMultiplier.code,
                otHours = row.previousOtHours,
              )
            }
            else -> {
              row.copy(multiplierCode = newMultiplier.code)
            }
          }
        }
      }
    _uiState.update { it.copy(saveRecordStatusMessage = null) }
    updateCalculatorAndPersist(rows = updatedRows)
  }

  fun updateRowOtHours(rowIndex: Int, otText: String) {
    val updatedRows =
      _uiState.value.allRows.mapIndexed { idx, row ->
        if (idx == rowIndex && row.multiplier != Multiplier.HOLIDAY) {
          row.copy(otHours = otText, previousOtHours = otText)
        } else {
          row
        }
      }
    updateCalculatorAndPersist(rows = updatedRows)
  }

  fun updateRowNightShift(rowIndex: Int, enabled: Boolean) {
    val updatedRows =
      _uiState.value.allRows.mapIndexed { idx, row ->
        if (idx == rowIndex && row.multiplier != Multiplier.HOLIDAY) {
          row.copy(nightShift = enabled)
        } else {
          row
        }
      }
    updateCalculatorAndPersist(rows = updatedRows)
  }

  fun requestClearAll() {
    _uiState.update { it.copy(showClearAllDialog = true) }
  }

  fun dismissClearAll() {
    _uiState.update { it.copy(showClearAllDialog = false) }
  }

  fun confirmClearAll() {
    val state = _uiState.value
    val defaultOt = state.rates.defaultOtHours
    val clearedRows =
      state.allRows.mapIndexed { index, _ ->
        WorkDayRow(
          id = index,
          otHours = defaultOt,
          previousOtHours = defaultOt,
        )
      }
    val updatedRates = state.rates.copy(bonusEnabled = false)
    _uiState.update {
      it.copy(
        showClearAllDialog = false,
        saveRecordStatusMessage = null,
        ratesSavedMessage = null,
      )
    }
    updateCalculatorAndPersist(rates = updatedRates, rows = clearedRows)
  }

  fun requestSaveRecord() {
    val state = _uiState.value
    if (state.breakdown.enteredDaysCount == 0) {
      _uiState.update {
        it.copy(
          saveRecordStatusMessage = "ရက်တွေ အရင်ရိုက်ထည့်ပါ။",
          saveRecordIsError = true,
        )
      }
      return
    }

    val mismatch =
      SalaryCalculatorEngine.detectPeriodMismatch(state.visibleRows, state.selectedPeriod)
    if (mismatch != null) {
      _uiState.update {
        it.copy(
          periodMismatchPrompt =
            PeriodMismatchPrompt(
              actualPeriod = mismatch,
              selectedPeriod = state.selectedPeriod,
            )
        )
      }
    } else {
      performSaveRecord()
    }
  }

  fun dismissPeriodMismatch() {
    _uiState.update { it.copy(periodMismatchPrompt = null) }
  }

  fun confirmPeriodMismatchAndSave() {
    _uiState.update { it.copy(periodMismatchPrompt = null) }
    performSaveRecord()
  }

  private fun performSaveRecord() {
    val state = _uiState.value
    val ym = YearMonthValue.fromKey(state.selectedYearMonth) ?: YearMonthValue.current()
    val period = state.selectedPeriod
    val key = SalaryCalculatorEngine.makeRecordKey(ym.toKey(), period.code)
    val savedDate = SalaryCalculatorEngine.formatSavedDateDisplay()
    val savedIso = SalaryCalculatorEngine.formatIsoTimestamp()
    val enteredRows =
      state.visibleRows.filter { it.multiplier != Multiplier.NONE || it.date.isNotBlank() }

    val record =
      SavedSalaryRecord(
        recordKey = key,
        yearMonth = ym.toKey(),
        periodCode = period.code,
        savedAtIso = savedIso,
        savedDateDisplay = savedDate,
        rates = state.rates,
        rows = enteredRows,
        netPay = state.breakdown.net,
      )

    viewModelScope.launch {
      repository.saveRecord(record)
      _uiState.update {
        it.copy(
          saveRecordStatusMessage = "✓ သိမ်းပြီးပြီ — ${ym.displayTitle()} • ${period.label}",
          saveRecordIsError = false,
        )
      }
    }
  }

  fun exportToDownloads(onNeedCreateDocumentFallback: () -> Unit) {
    viewModelScope.launch {
      val json = repository.exportBackupJson()
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val result = writeBackupToMediaStoreDownloads(json)
        if (result.isSuccess) {
          _uiState.update {
            it.copy(
              backupStatusMessage = "✓ Downloads ထဲမှာ haierpay_backup.json သိမ်းပြီးပြီ",
              backupIsError = false,
            )
          }
        } else {
          onNeedCreateDocumentFallback()
        }
      } else {
        onNeedCreateDocumentFallback()
      }
    }
  }

  fun exportToUri(uri: Uri) {
    viewModelScope.launch {
      val json = repository.exportBackupJson()
      val result = writeTextToUri(uri, json)
      _uiState.update {
        if (result.isSuccess) {
          it.copy(
            backupStatusMessage = "✓ haierpay_backup.json သိမ်းပြီးပြီ",
            backupIsError = false,
          )
        } else {
          it.copy(
            backupStatusMessage = "File သိမ်း၍မရပါ။ ထပ်စမ်းကြည့်ပါ။",
            backupIsError = true,
          )
        }
      }
    }
  }

  fun prepareImportFromUri(uri: Uri) {
    viewModelScope.launch {
      val readResult = readTextFromUri(uri)
      readResult.fold(
        onSuccess = { json ->
          val parsed = repository.parseBackupJson(json)
          parsed.fold(
            onSuccess = { payload ->
              _uiState.update {
                it.copy(
                  pendingImportPayload = payload,
                  backupStatusMessage = null,
                  backupIsError = false,
                )
              }
            },
            onFailure = {
              _uiState.update {
                it.copy(
                  backupStatusMessage = "Backup File ပုံစံ မှားနေပါသည်။",
                  backupIsError = true,
                )
              }
            },
          )
        },
        onFailure = {
          _uiState.update {
            it.copy(
              backupStatusMessage = "Backup File ဖတ်၍မရပါ။",
              backupIsError = true,
            )
          }
        },
      )
    }
  }

  fun dismissImportConfirm() {
    _uiState.update { it.copy(pendingImportPayload = null) }
  }

  fun confirmImportAndReload() {
    val payload = _uiState.value.pendingImportPayload ?: return
    viewModelScope.launch {
      repository.restoreBackup(payload)
      val reloaded = repository.appStateFlow.first()
      applyStoredState(reloaded.current, reloaded.records)
      _uiState.update {
        it.copy(
          pendingImportPayload = null,
          selectedDetailKey = null,
          activeTab = MainTab.CALCULATOR,
          backupStatusMessage = "✓ Backup File မှ Data ပြန်သွင်းပြီးပြီ",
          backupIsError = false,
          ratesSavedMessage = null,
          saveRecordStatusMessage = null,
        )
      }
    }
  }

  fun requestReopenRecord(recordKey: String) {
    _uiState.update { it.copy(pendingReopenRecordKey = recordKey) }
  }

  fun dismissReopenRecord() {
    _uiState.update { it.copy(pendingReopenRecordKey = null) }
  }

  fun confirmReopenRecord() {
    val key = _uiState.value.pendingReopenRecordKey ?: return
    val record = _uiState.value.records[key] ?: return
    val ym = YearMonthValue.fromKey(record.yearMonth) ?: YearMonthValue.current()
    val period = PeriodType.fromCode(record.periodCode)
    val targetCount = ym.rowCountForPeriod(period)
    val restoredRows =
      SalaryCalculatorEngine.ensureRowsForPeriod(
        existingRows = record.rows,
        defaultOtHours = record.rates.defaultOtHours,
        targetCount = targetCount,
      )

    _uiState.update {
      it.copy(
        pendingReopenRecordKey = null,
        selectedDetailKey = null,
        activeTab = MainTab.CALCULATOR,
        ratesSavedMessage = null,
        saveRecordStatusMessage = null,
      )
    }

    updateCalculatorAndPersist(
      rates = record.rates,
      yearMonthKey = ym.toKey(),
      period = period,
      rows = restoredRows,
    )
  }

  fun requestDeleteRecord(recordKey: String) {
    _uiState.update { it.copy(pendingDeleteRecordKey = recordKey) }
  }

  fun dismissDeleteRecord() {
    _uiState.update { it.copy(pendingDeleteRecordKey = null) }
  }

  fun confirmDeleteRecord() {
    val key = _uiState.value.pendingDeleteRecordKey ?: return
    viewModelScope.launch {
      repository.deleteRecord(key)
      _uiState.update {
        it.copy(
          pendingDeleteRecordKey = null,
          selectedDetailKey = null,
          activeTab = MainTab.RECORDS,
        )
      }
    }
  }

  private suspend fun writeBackupToMediaStoreDownloads(json: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val resolver = getApplication<Application>().contentResolver
        val fileName = "haierpay_backup.json"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
          val selectionArgs = arrayOf(fileName)
          resolver.delete(MediaStore.Downloads.EXTERNAL_CONTENT_URI, selection, selectionArgs)

          val values =
            ContentValues().apply {
              put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
              put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
              put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
              put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
          val uri =
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
              ?: throw IOException("Cannot create Downloads entry")
          resolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
            out.flush()
          } ?: throw IOException("Cannot open output stream")

          val publishValues = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
          resolver.update(uri, publishValues, null, null)
          Unit
        } else {
          throw UnsupportedOperationException("MediaStore.Downloads requires API 29+")
        }
      }
    }

  private suspend fun writeTextToUri(uri: Uri, text: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val resolver = getApplication<Application>().contentResolver
        resolver.openOutputStream(uri, "wt")?.use { out ->
          out.write(text.toByteArray(Charsets.UTF_8))
          out.flush()
        } ?: throw IOException("Cannot open output stream")
      }
    }

  private suspend fun readTextFromUri(uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val resolver = getApplication<Application>().contentResolver
        resolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
          ?: throw IOException("Cannot open input stream")
      }
    }
}
