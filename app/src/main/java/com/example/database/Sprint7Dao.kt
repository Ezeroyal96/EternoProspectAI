package com.example.database

import androidx.room.*
import com.example.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface Sprint7Dao {

    // 1. Mission Action Items (Today's Mission)
    @Query("SELECT * FROM mission_action_items ORDER BY priorityScore DESC, id DESC")
    fun getTodayActionItems(): Flow<List<MissionActionItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActionItems(items: List<MissionActionItemEntity>)

    @Update
    suspend fun updateActionItem(item: MissionActionItemEntity)

    @Query("DELETE FROM mission_action_items")
    suspend fun clearActionItems()

    // 2. Daily Briefings
    @Query("SELECT * FROM daily_executive_briefings ORDER BY id DESC LIMIT 1")
    fun getLatestBriefing(): Flow<DailyBriefingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBriefing(briefing: DailyBriefingEntity): Long

    // 3. Mission Timeline
    @Query("SELECT * FROM mission_timeline_events WHERE scheduledDate = :dateIso ORDER BY id ASC")
    fun getTodayTimelineEvents(dateIso: String): Flow<List<MissionTimelineEventEntity>>

    @Query("SELECT * FROM mission_timeline_events ORDER BY id DESC")
    fun getAllTimelineEvents(): Flow<List<MissionTimelineEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEvent(event: MissionTimelineEventEntity): Long

    @Update
    suspend fun updateTimelineEvent(event: MissionTimelineEventEntity)

    // 4. Smart Notifications
    @Query("SELECT * FROM smart_notifications ORDER BY isRead ASC, id DESC")
    fun getAllSmartNotifications(): Flow<List<SmartNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: SmartNotificationEntity): Long

    @Query("UPDATE smart_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Long)

    // 5. Productivity Metrics
    @Query("SELECT * FROM productivity_metrics ORDER BY id DESC LIMIT 1")
    fun getLatestProductivityMetrics(): Flow<ProductivityMetricsEntity?>

    @Query("SELECT * FROM productivity_metrics ORDER BY id DESC LIMIT 30")
    fun getProductivityMetricsHistory(): Flow<List<ProductivityMetricsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProductivity(metrics: ProductivityMetricsEntity)

    // 6. Weekly/Monthly Reflections
    @Query("SELECT * FROM reflections_history WHERE type = :type ORDER BY id DESC LIMIT 1")
    fun getLatestReflection(type: String): Flow<WeeklyMonthlyReflectionEntity?>

    @Query("SELECT * FROM reflections_history ORDER BY id DESC")
    fun getAllReflections(): Flow<List<WeeklyMonthlyReflectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflection(reflection: WeeklyMonthlyReflectionEntity): Long

    // 7. Settings
    @Query("SELECT * FROM mission_control_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<MissionControlSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: MissionControlSettingsEntity)
}
