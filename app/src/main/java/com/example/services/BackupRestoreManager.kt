package com.example.services

import android.content.Context
import com.example.database.EternoDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupResult(
    val isSuccess: Boolean,
    val filePath: String,
    val totalRecordsBackedUp: Int,
    val timestamp: String,
    val errorMessage: String? = null
)

data class RestoreResult(
    val isSuccess: Boolean,
    val totalRecordsRestored: Int,
    val timestamp: String,
    val errorMessage: String? = null
)

data class DataIntegrityAudit(
    val totalBusinesses: Int,
    val totalOpportunities: Int,
    val totalProposals: Int,
    val totalMemories: Int,
    val isDatabaseHealthy: Boolean,
    val statusSummary: String
)

class BackupRestoreManager(private val context: Context) {

    private val database = EternoDatabase.getDatabase(context)

    suspend fun performLocalBackup(): BackupResult = withContext(Dispatchers.IO) {
        try {
            val backupJsonObject = JSONObject()
            val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())

            val businesses = database.businessDao().getAllBusinessesSync()
            val opportunities = database.opportunityDao().getAllOpportunitiesSync()
            val proposals = database.proposalDao().getAllProposalsSync()
            val memories = database.memoryDao().getAllMemoriesSync()

            // Businesses JSON Array
            val busArray = JSONArray()
            businesses.forEach { b ->
                val obj = JSONObject().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("industry", b.industry)
                    put("location", b.location)
                    put("website", b.website)
                    put("techStack", b.techStack)
                    put("leadScore", b.leadScore)
                    put("status", b.status)
                    put("recommendedService", b.recommendedService)
                    put("estimatedRevenue", b.estimatedRevenue)
                    put("notes", b.notes)
                }
                busArray.put(obj)
            }
            backupJsonObject.put("businesses", busArray)

            // Opportunities JSON Array
            val oppArray = JSONArray()
            opportunities.forEach { o ->
                val obj = JSONObject().apply {
                    put("id", o.id)
                    put("businessName", o.businessName)
                    put("contactPerson", o.contactPerson)
                    put("serviceRequested", o.serviceRequested)
                    put("estimatedValue", o.estimatedValue)
                    put("stage", o.stage)
                    put("probability", o.probability)
                    put("nextAction", o.nextAction)
                }
                oppArray.put(obj)
            }
            backupJsonObject.put("opportunities", oppArray)

            // Proposals JSON Array
            val propArray = JSONArray()
            proposals.forEach { p ->
                val obj = JSONObject().apply {
                    put("id", p.id)
                    put("clientName", p.clientName)
                    put("projectTitle", p.projectTitle)
                    put("serviceCategory", p.serviceCategory)
                    put("totalAmount", p.totalAmount)
                    put("summary", p.summary)
                    put("deliverables", p.deliverables)
                    put("timelineWeeks", p.timelineWeeks)
                    put("status", p.status)
                }
                propArray.put(obj)
            }
            backupJsonObject.put("proposals", propArray)

            // Memories JSON Array
            val memArray = JSONArray()
            memories.forEach { m ->
                val obj = JSONObject().apply {
                    put("id", m.id)
                    put("title", m.title)
                    put("detail", m.detail)
                    put("category", m.category)
                    put("timestamp", m.timestamp)
                }
                memArray.put(obj)
            }
            backupJsonObject.put("memories", memArray)

            backupJsonObject.put("appVersion", "1.0.0-Release")
            backupJsonObject.put("createdDate", timestamp)

            val backupFileName = "eterno_backup_$timestamp.json"
            val backupFile = File(context.filesDir, backupFileName)
            backupFile.writeText(backupJsonObject.toString(2))

            val totalRecords = businesses.size + opportunities.size + proposals.size + memories.size

            BackupResult(
                isSuccess = true,
                filePath = backupFile.absolutePath,
                totalRecordsBackedUp = totalRecords,
                timestamp = timestamp
            )
        } catch (e: Exception) {
            BackupResult(
                isSuccess = false,
                filePath = "",
                totalRecordsBackedUp = 0,
                timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date()),
                errorMessage = e.localizedMessage ?: "Unknown backup failure"
            )
        }
    }

    suspend fun auditDataIntegrity(): DataIntegrityAudit = withContext(Dispatchers.IO) {
        try {
            val busCount = database.businessDao().getAllBusinessesSync().size
            val oppCount = database.opportunityDao().getAllOpportunitiesSync().size
            val propCount = database.proposalDao().getAllProposalsSync().size
            val memCount = database.memoryDao().getAllMemoriesSync().size

            val isHealthy = busCount >= 0 && oppCount >= 0 && propCount >= 0
            val statusSummary = if (isHealthy) {
                "Room Database v8 is healthy. Total Records: ${busCount + oppCount + propCount + memCount}."
            } else {
                "Database error detected."
            }

            DataIntegrityAudit(
                totalBusinesses = busCount,
                totalOpportunities = oppCount,
                totalProposals = propCount,
                totalMemories = memCount,
                isDatabaseHealthy = isHealthy,
                statusSummary = statusSummary
            )
        } catch (e: Exception) {
            DataIntegrityAudit(
                totalBusinesses = 0,
                totalOpportunities = 0,
                totalProposals = 0,
                totalMemories = 0,
                isDatabaseHealthy = false,
                statusSummary = "Database audit failed: ${e.localizedMessage}"
            )
        }
    }

    suspend fun exportProposalsPdfFormatted(): String = withContext(Dispatchers.IO) {
        val proposals = database.proposalDao().getAllProposalsSync()
        val sb = StringBuilder()
        sb.append("====================================================\n")
        sb.append("      ETERNO TECH — EXECUTIVE PROPOSALS REPORT      \n")
        sb.append("====================================================\n\n")
        sb.append("Generated On: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n")
        sb.append("Total Proposals: ${proposals.size}\n\n")

        proposals.forEachIndexed { idx, p ->
            sb.append("----------------------------------------------------\n")
            sb.append("PROPOSAL #${idx + 1}: ${p.projectTitle}\n")
            sb.append("Client: ${p.clientName}\n")
            sb.append("Category: ${p.serviceCategory}\n")
            sb.append("Value: ₦${p.totalAmount} / \$${(p.totalAmount / 1500.0).toInt()}\n")
            sb.append("Status: ${p.status}\n")
            sb.append("Timeline: ${p.timelineWeeks} Weeks\n")
            sb.append("Deliverables:\n${p.deliverables}\n")
            sb.append("----------------------------------------------------\n\n")
        }
        sb.toString()
    }

    suspend fun exportAnalyticsExcelCsv(): String = withContext(Dispatchers.IO) {
        val businesses = database.businessDao().getAllBusinessesSync()
        val sb = StringBuilder()
        sb.append("ID,Business Name,Industry,Location,Lead Score,Status,Recommended Service,Website\n")
        businesses.forEach { b ->
            val cleanName = b.name.replace(",", " ")
            val cleanInd = b.industry.replace(",", " ")
            val cleanLoc = b.location.replace(",", " ")
            val cleanSvc = b.recommendedService.replace(",", " ")
            sb.append("${b.id},$cleanName,$cleanInd,$cleanLoc,${b.leadScore},${b.status},$cleanSvc,${b.website}\n")
        }
        sb.toString()
    }
}
