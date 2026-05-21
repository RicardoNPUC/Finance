package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val description: String,
    val category: String,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val tags: String = "", // Comma-separated
    val isRecurring: Boolean = false,
    val synced: Boolean = false
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey val monthKey: String, // Format: "YYYY-MM"
    val limitAmount: Double
)

@Entity(tableName = "recurring_reminders")
data class RecurringReminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val dayOfMonth: Int,
    val isEnabled: Boolean = true
)

@Entity(tableName = "collaborative_users")
data class CollaborativeUser(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val role: String // "Administrador" (Full access), "Editor" (Can view/add despesas), "Leitor" (Can only view/export)
)
