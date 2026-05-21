package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.delay

class ExpenseRepository(private val db: ExpenseDatabase) {
    val expenseDao = db.expenseDao()
    val budgetDao = db.budgetDao()
    val reminderDao = db.reminderDao()
    val userDao = db.userDao()

    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
    val allReminders: Flow<List<RecurringReminder>> = reminderDao.getAllReminders()
    val allUsers: Flow<List<CollaborativeUser>> = userDao.getAllUsers()

    fun getBudgetForMonth(monthKey: String): Flow<Budget?> = budgetDao.getBudgetForMonth(monthKey)

    suspend fun insertExpense(expense: Expense) = expenseDao.insertExpense(expense)
    suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)
    suspend fun deleteExpenseById(id: Int) = expenseDao.deleteExpenseById(id)

    suspend fun insertBudget(budget: Budget) = budgetDao.insertBudget(budget)

    suspend fun insertReminder(reminder: RecurringReminder) = reminderDao.insertReminder(reminder)
    suspend fun deleteReminder(reminder: RecurringReminder) = reminderDao.deleteReminder(reminder)

    suspend fun insertUser(user: CollaborativeUser) = userDao.insertUser(user)
    suspend fun deleteUser(user: CollaborativeUser) = userDao.deleteUser(user)

    /**
     * Sincronização na Nuvem (Cloud Sync)
     * Simula comunicação com servidor Web para enviar registros locais
     * e os marca como sincronizados ('synced = true') no banco de dados offline.
     */
    suspend fun syncWithCloud(): Boolean {
        delay(1500) // Simula atraso da rede real
        val expenses = expenseDao.getAllExpensesDirect()
        val unsynced = expenses.filter { !it.synced }
        for (item in unsynced) {
            expenseDao.insertExpense(item.copy(synced = true))
        }
        return true
    }
}
