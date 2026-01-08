package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import java.util.Date

class WaterRepository(
    private val waterIntakeDao: WaterIntakeDao
) {
    fun getIntakesForDay(startOfDay: Date, endOfDay: Date): Flow<List<WaterIntake>> =
        waterIntakeDao.getIntakesForDay(startOfDay, endOfDay)

//    fun getTodayIntakes(startOfDay: Date): Flow<List<WaterIntake>> =
//        waterIntakeDao.getTodayIntakes(startOfDay)

    fun getWeekIntakes(startDate: Date, endDate: Date): Flow<List<WaterIntake>> =
        waterIntakeDao.getEntriesForDateRange(startDate, endDate)

    fun getTotalForDay(startOfDay: Date, endOfDay: Date): Flow<Double?> =
        waterIntakeDao.getTotalForDay(startOfDay, endOfDay)

    fun getDailyTotals(startDate: Date, endDate: Date): Flow<List<DailyTotal>> =
        waterIntakeDao.getDailyTotals(startDate, endDate)

    fun getMonthlyTotals(): Flow<List<MonthlyTotal>> =
        waterIntakeDao.getMonthlyTotals()

    suspend fun insert(waterIntake: WaterIntake) =
        waterIntakeDao.insert(waterIntake)

    suspend fun delete(waterIntake: WaterIntake) =
        waterIntakeDao.delete(waterIntake)
}
