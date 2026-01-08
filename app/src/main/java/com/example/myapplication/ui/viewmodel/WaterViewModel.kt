package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WaterViewModel(private val repository: WaterRepository) : ViewModel() {

    // ---------- FECHAS BASE ----------
    private val todayStart: Date = Date().toStartOfDay()

    // Día seleccionado para la pantalla Home
    private val _selectedDayStart = MutableStateFlow(todayStart)
    val selectedDayStart: StateFlow<Date> = _selectedDayStart.asStateFlow()

    val selectedDayLabel: StateFlow<String> =
        _selectedDayStart
            .map { date ->
                SimpleDateFormat(
                    "EEEE, dd 'de' MMMM",
                    Locale.getDefault()
                ).format(date)
            }
            .stateInViewModel("")

    // Semana seleccionada (inicio de semana)
    private val _selectedWeekStart = MutableStateFlow(getWeekStartFor(todayStart))
    val selectedWeekLabel: StateFlow<String> =
        _selectedWeekStart
            .map { weekStart ->
                val fmt = SimpleDateFormat("dd/MM", Locale.getDefault())
                val end = addDays(weekStart, 6)
                "${fmt.format(weekStart)} - ${fmt.format(end)}"
            }
            .stateInViewModel("")

    // Año seleccionado para las barras mensuales
    private val _selectedYear = MutableStateFlow(getYear(todayStart))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    // ---------- ALERTA UMBRAL ----------
    private val _showThresholdAlert = MutableStateFlow(false)
    val showThresholdAlert: StateFlow<Boolean> = _showThresholdAlert.asStateFlow()

    // ---------- DATOS DEL DÍA SELECCIONADO ----------
    val todayIntakes: StateFlow<List<WaterIntake>> =
        _selectedDayStart
            .flatMapLatest { selectedDay ->
                val start = selectedDay
                val end = addDays(selectedDay, 0, endOfDay = true)
                repository.getIntakesForDay(start, end)
            }
            .stateInViewModel(emptyList())


    val todayTotal: StateFlow<Double> =
        todayIntakes
            .map { list -> list.sumOf { it.amount } }
            .stateInViewModel(0.0)

    // ---------- GRÁFICA SEMANAL ----------
    val weeklyChartData: StateFlow<Map<Date, Double>> =
        _selectedWeekStart
            .flatMapLatest { weekStart ->
                val start = weekStart
                val end = addDays(weekStart, 6, endOfDay = true)
                repository.getWeekIntakes(start, end)
                    .map { intakes -> mapIntakesToWeekData(intakes, start) }
            }
            .stateInViewModel(emptyMap())

    // ---------- GRÁFICA MENSUAL (BARRA POR MES, FILTRADA POR AÑO) ----------
    val monthlyChartData: StateFlow<Map<String, Double>> =
        combine(repository.getMonthlyTotals(), _selectedYear) { monthlyTotals, year ->
            monthlyTotals
                .filter { it.month.startsWith("$year-") }
                .sortedBy { it.month }
                .associate { it.month to (it.total ?: 0.0) }
        }.stateInViewModel(emptyMap())

    // ---------- ACCIONES ----------
    fun addWaterIntake(amount: Double, description: String, date: Date = Date()) {
        viewModelScope.launch {
            val newIntake = WaterIntake(
                amount = amount,
                description = description,
                date = date
            )
            repository.insert(newIntake)
            // alerta solo para el día REAL de hoy
            checkThresholdForDate(date)
        }
    }

    fun deleteWaterIntake(intake: WaterIntake) {
        viewModelScope.launch {
            repository.delete(intake)
        }
    }

    fun dismissAlert() {
        _showThresholdAlert.value = false
    }

    // Seleccionar día para la pantalla Home
    fun setSelectedDay(date: Date) {
        _selectedDayStart.value = date.toStartOfDay()
    }

    // Navegación de semana
    fun previousWeek() {
        _selectedWeekStart.value = addDays(_selectedWeekStart.value, -7)
    }

    fun nextWeek() {
        val candidate = addDays(_selectedWeekStart.value, 7)
        if (!candidate.after(getWeekStartFor(todayStart))) {
            _selectedWeekStart.value = candidate
        }
    }

    // Seleccionar semana con calendario
    fun setWeekFromDate(date: Date) {
        _selectedWeekStart.value = getWeekStartFor(date)
    }

    // Navegación de año para la vista mensual
    fun previousYear() {
        _selectedYear.value = _selectedYear.value - 1
    }

    fun nextYear() {
        val currentYear = getYear(todayStart)
        if (_selectedYear.value < currentYear) {
            _selectedYear.value = _selectedYear.value + 1
        }
    }

    fun setYear(year: Int) {
        val currentYear = getYear(todayStart)
        if (year in (currentYear - 10)..currentYear) {
            _selectedYear.value = year
        }
    }

    // ---------- LÓGICA DE UMBRAL ----------
    private suspend fun checkThresholdForDate(date: Date) {
        val recordDay = date.toStartOfDay()
        val todayDay = todayStart.toStartOfDay()
        if (recordDay != todayDay) return

        val cal = Calendar.getInstance().apply {
            time = recordDay
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = cal.time
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endOfDay = cal.time

        val totalToday = repository.getTotalForDay(startOfDay, endOfDay).first() ?: 0.0
        if (totalToday >= 150.0) {
            _showThresholdAlert.value = true
        }
    }

    // ---------- HELPERS ----------
    private fun mapIntakesToWeekData(
        intakes: List<WaterIntake>,
        weekStart: Date
    ): Map<Date, Double> {
        val calendar = Calendar.getInstance()
        val weekData = linkedMapOf<Date, Double>()

        for (i in 0..6) {
            calendar.time = weekStart
            calendar.add(Calendar.DAY_OF_YEAR, i)
            weekData[calendar.time.toStartOfDay()] = 0.0
        }

        intakes.forEach { intake ->
            val day = intake.date.toStartOfDay()
            if (day in weekData.keys) {
                weekData[day] = (weekData[day] ?: 0.0) + intake.amount
            }
        }
        return weekData
    }

    private fun Date.toStartOfDay(): Date {
        val calendar = Calendar.getInstance()
        calendar.time = this
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }

    private fun getWeekStartFor(date: Date): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.add(Calendar.DAY_OF_YEAR, -6)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    private fun addDays(date: Date, days: Int, endOfDay: Boolean = false): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.add(Calendar.DAY_OF_YEAR, days)
        if (endOfDay) {
            cal.set(Calendar.HOUR_OF_DAY, 23)
            cal.set(Calendar.MINUTE, 59)
            cal.set(Calendar.SECOND, 59)
            cal.set(Calendar.MILLISECOND, 999)
        } else {
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
        }
        return cal.time
    }

    private fun getYear(date: Date): Int {
        val cal = Calendar.getInstance()
        cal.time = date
        return cal.get(Calendar.YEAR)
    }

    private fun <T> Flow<T>.stateInViewModel(initialValue: T): StateFlow<T> =
        this.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = initialValue
        )
}

class WaterViewModelFactory(private val repository: WaterRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WaterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WaterViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
