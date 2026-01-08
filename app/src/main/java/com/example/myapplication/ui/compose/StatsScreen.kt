package com.example.myapplication.ui.compose

import android.app.DatePickerDialog
import android.widget.NumberPicker
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.ui.viewmodel.WaterViewModel
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import java.text.SimpleDateFormat
import java.util.Calendar
import kotlin.math.roundToInt
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(viewModel: WaterViewModel) {
    var showWeekly by remember { mutableStateOf(true) }
    var showYearPicker by remember { mutableStateOf(false) }

    val weeklyData by viewModel.weeklyChartData.collectAsState()
    val monthlyData by viewModel.monthlyChartData.collectAsState()
    val weekLabel by viewModel.selectedWeekLabel.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()

    val context = LocalContext.current

    // ---------- Datos para la gráfica ----------
    val entries: List<Pair<String, Double>> = if (showWeekly) {
        val formatter = remember { SimpleDateFormat("dd", Locale.getDefault()) } // solo día
        weeklyData.entries
            .sortedBy { it.key }
            .map { (date, value) -> formatter.format(date) to value }
    } else {
        monthlyData.entries
            .sortedBy { it.key } // "2025-10", "2025-11", ...
            .map { (monthKey, value) ->
                val parts = monthKey.split("-")
                val label = if (parts.size == 2) "${parts[1]}/${parts[0]}" else monthKey
                label to value
            }
    }

    val chartEntries = entries.mapIndexed { index, pair ->
        entryOf(index.toFloat(), pair.second.toFloat())
    }

    val chartEntryModelProducer = remember(chartEntries) {
        ChartEntryModelProducer(chartEntries)
    }

    // Eje X: muestra etiquetas semanales/mes
    val bottomAxisValueFormatter =
        AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
            val idx = value.toInt().coerceIn(0, entries.lastIndex.coerceAtLeast(0))
            if (entries.isNotEmpty()) entries[idx].first else ""
        }

    // Eje Y: solo enteros (números redondos)
    val startAxisValueFormatter = AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
        value.toInt().toString()
    }

    val startAxis = rememberStartAxis(
        valueFormatter = startAxisValueFormatter
    )

    // ---------- UI ----------
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Estadísticas de Consumo", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        // Tabs Semanal / Mensual
        Row {
            Button(
                onClick = { showWeekly = true },
                enabled = !showWeekly
            ) { Text("Semanal") }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { showWeekly = false },
                enabled = showWeekly
            ) { Text("Mensual") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Controles superiores según el modo
        if (showWeekly) {
            // --- Controles para SEMANAL ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = { viewModel.previousWeek() }) {
                    Text("< Anterior")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = weekLabel,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(
                        onClick = {
                            // Seleccionar fecha con calendario
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    cal.set(year, month, dayOfMonth, 0, 0, 0)
                                    cal.set(Calendar.MILLISECOND, 0)
                                    viewModel.setWeekFromDate(cal.time)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Elegir semana"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Elegir semana")
                    }
                }

                OutlinedButton(onClick = { viewModel.nextWeek() }) {
                    Text(" Siguiente >")
                }
            }
        } else {
            // --- Controles para MENSUAL ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(onClick = { showYearPicker = true }) {
                    Text("Año: $selectedYear")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (entries.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Chart(
                    chart = columnChart(),
                    chartModelProducer = chartEntryModelProducer,
                    startAxis = startAxis,
                    bottomAxis = rememberBottomAxis(
                        valueFormatter = bottomAxisValueFormatter
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        } else {
            Text(
                "Aún no hay datos suficientes para mostrar la gráfica.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    // ---------- Year Picker estilo "picker view" para la vista mensual ----------
    if (showYearPicker) {
        val currentYear = remember {
            Calendar.getInstance().get(Calendar.YEAR)
        }
        var tempYear by remember { mutableStateOf(selectedYear) }

        AlertDialog(
            onDismissRequest = { showYearPicker = false },
            title = { Text("Selecciona el año") },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),                // alto fijo del cuadro
                    contentAlignment = Alignment.Center // centra el NumberPicker
                ) {
                    AndroidView(
                        factory = { ctx ->
                            NumberPicker(ctx).apply {
                                minValue = currentYear - 10
                                maxValue = currentYear
                                value = tempYear
                                setOnValueChangedListener { _, _, newVal ->
                                    tempYear = newVal
                                }
                            }
                        }
                    )
                }
            },

            confirmButton = {
                TextButton(onClick = {
                    viewModel.setYear(tempYear)
                    showYearPicker = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showYearPicker = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
