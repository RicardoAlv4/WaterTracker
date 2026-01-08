package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface WaterIntakeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(waterIntake: WaterIntake)

    @Delete
    suspend fun delete(waterIntake: WaterIntake)

    @Query(
        "SELECT * FROM water_intake " +
                "WHERE date BETWEEN :startOfDay AND :endOfDay " +
                "ORDER BY date DESC"
    )
    fun getIntakesForDay(
        startOfDay: Date,
        endOfDay: Date
    ): Flow<List<WaterIntake>>


    @Query("SELECT * FROM water_intake WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getEntriesForDateRange(
        startDate: Date,
        endDate: Date
    ): Flow<List<WaterIntake>>

    @Query("SELECT SUM(amount) FROM water_intake WHERE date BETWEEN :startOfDay AND :endOfDay")
    fun getTotalForDay(
        startOfDay: Date,
        endOfDay: Date
    ): Flow<Double?>

    @Query(
        """
        SELECT 
            SUM(amount) AS total,
            date(date/1000, 'unixepoch') AS day
        FROM water_intake
        WHERE date BETWEEN :startDate AND :endDate
        GROUP BY day
        ORDER BY day ASC
        """
    )
    fun getDailyTotals(
        startDate: Date,
        endDate: Date
    ): Flow<List<DailyTotal>>

    @Query(
        """
        SELECT 
            SUM(amount) AS total,
            strftime('%Y-%m', date/1000, 'unixepoch') AS month
        FROM water_intake
        GROUP BY month
        ORDER BY month ASC
        """
    )
    fun getMonthlyTotals(): Flow<List<MonthlyTotal>>
}
