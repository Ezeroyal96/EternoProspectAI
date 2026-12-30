package com.example.services

import android.content.Context
import com.example.database.EternoDatabase
import com.example.discovery.hub.NovaAnalyticsEngine
import com.example.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class Sprint8Repository(context: Context) {
    private val db = EternoDatabase.getDatabase(context)
    private val dao = db.sprint8Dao()

    fun getAllSnapshots(): Flow<List<AnalyticsSnapshotEntity>> = dao.getAllSnapshots()
    fun getAllForecasts(): Flow<List<Sprint8RevenueForecastEntity>> = dao.getAllForecasts()
    fun getAllGoals(): Flow<List<ExecutiveGoalEntity>> = dao.getAllGoals()
    fun getAllReports(): Flow<List<ExecutiveReportEntity>> = dao.getAllReports()
    fun getAllAiInsights(): Flow<List<AiExecutiveInsightEntity>> = dao.getAllAiInsights()

    suspend fun initializeSprint8DataIfNeeded() {
        val existingGoals = dao.getAllGoals().first()
        if (existingGoals.isEmpty()) {
            val goals = NovaAnalyticsEngine.getDefaultGoals()
            goals.forEach { dao.insertGoal(it) }
        }

        val existingInsights = dao.getAllAiInsights().first()
        if (existingInsights.isEmpty()) {
            val insights = NovaAnalyticsEngine.generateEvidenceBasedInsights()
            insights.forEach { dao.insertAiInsight(it) }
        }

    }

    suspend fun saveNewGoal(goal: ExecutiveGoalEntity): Long {
        return dao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: ExecutiveGoalEntity) {
        dao.updateGoal(goal)
    }

    suspend fun deleteGoal(goalId: Long) {
        dao.deleteGoal(goalId)
    }

    suspend fun saveGeneratedReport(report: ExecutiveReportEntity): Long {
        return dao.insertReport(report)
    }
}
