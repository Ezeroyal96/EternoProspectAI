package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface Sprint8Dao {
    // Snapshots
    @Query("SELECT * FROM analytics_snapshots ORDER BY id DESC")
    fun getAllSnapshots(): Flow<List<AnalyticsSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: AnalyticsSnapshotEntity): Long

    // Forecasts
    @Query("SELECT * FROM executive_revenue_forecasts ORDER BY id DESC")
    fun getAllForecasts(): Flow<List<Sprint8RevenueForecastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForecast(forecast: Sprint8RevenueForecastEntity): Long

    // Goals
    @Query("SELECT * FROM executive_goals ORDER BY id ASC")
    fun getAllGoals(): Flow<List<ExecutiveGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: ExecutiveGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: ExecutiveGoalEntity)

    @Query("DELETE FROM executive_goals WHERE id = :goalId")
    suspend fun deleteGoal(goalId: Long)

    // Reports
    @Query("SELECT * FROM executive_reports ORDER BY generatedAt DESC")
    fun getAllReports(): Flow<List<ExecutiveReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ExecutiveReportEntity): Long

    // AI Insights
    @Query("SELECT * FROM ai_executive_insights ORDER BY isPriority DESC, generatedAt DESC")
    fun getAllAiInsights(): Flow<List<AiExecutiveInsightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiInsight(insight: AiExecutiveInsightEntity): Long
}
