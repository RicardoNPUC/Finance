package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateTimestamp DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY dateTimestamp DESC")
    suspend fun getAllExpensesDirect(): List<Expense>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Int)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE monthKey = :monthKey")
    fun getBudgetForMonth(monthKey: String): Flow<Budget?>

    @Query("SELECT * FROM budgets")
    suspend fun getAllBudgetsDirect(): List<Budget>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM recurring_reminders ORDER BY dayOfMonth ASC")
    fun getAllReminders(): Flow<List<RecurringReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: RecurringReminder)

    @Delete
    suspend fun deleteReminder(reminder: RecurringReminder)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM collaborative_users")
    fun getAllUsers(): Flow<List<CollaborativeUser>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: CollaborativeUser)

    @Delete
    suspend fun deleteUser(user: CollaborativeUser)
}
