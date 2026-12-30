package com.example.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "businesses")
data class Business(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val industry: String,
    val location: String,
    val website: String,
    val techStack: String,
    val leadScore: Int, // 0 to 100
    val status: String, // "New", "Analyzed", "Qualified", "Contacted"
    val recommendedService: String,
    val estimatedRevenue: String,
    val notes: String,
    val dateFound: Long = System.currentTimeMillis()
)

@Entity(tableName = "opportunities")
data class Opportunity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val businessName: String,
    val contactPerson: String,
    val serviceRequested: String,
    val estimatedValue: Double,
    val qualificationScore: Int,
    val stage: String, // "Discovery", "Qualified", "Proposal Sent", "Negotiation", "Closed Won"
    val probability: Int, // Percentage 0 - 100
    val nextAction: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "followups")
data class FollowUp(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prospectName: String,
    val title: String,
    val category: String, // "Call", "Email", "Demo", "Proposal Review"
    val priority: String, // "High", "Medium", "Low"
    val dueDate: String,
    val completed: Boolean = false,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "nova_memory")
data class NovaMemory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val detail: String,
    val category: String, // "Client Preference", "Objection Note", "Pricing Rule", "Strategy"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "proposals")
data class Proposal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientName: String,
    val projectTitle: String,
    val serviceCategory: String,
    val totalAmount: Double,
    val summary: String,
    val deliverables: String,
    val timelineWeeks: Int,
    val status: String = "Draft", // "Draft", "Sent", "Accepted"
    val dateGenerated: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "Anthony", "Nova"
    val text: String,
    val relatesToTopic: String = "General",
    val timestamp: Long = System.currentTimeMillis()
)

data class EternoServiceOffer(
    val title: String,
    val category: String,
    val priceRange: String,
    val description: String,
    val targetAudience: String
)
