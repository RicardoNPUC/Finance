package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ExpenseDatabase.getDatabase(application)
    val repository = ExpenseRepository(db)

    // State flows representing core structures
    val expensesState: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val remindersState: StateFlow<List<RecurringReminder>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val usersState: StateFlow<List<CollaborativeUser>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Month filter (Default to "yyyy-MM")
    private val _currentMonthKey = MutableStateFlow(getCurrentMonthString())
    val currentMonthKey: StateFlow<String> = _currentMonthKey.asStateFlow()

    // Active User Role simulation for permission controls: "Administrador", "Editor", "Leitor"
    private val _activeUserRole = MutableStateFlow("Administrador")
    val activeUserRole: StateFlow<String> = _activeUserRole.asStateFlow()

    // Dark Mode controls: "system", "light", "dark"
    private val _themeSetting = MutableStateFlow("system")
    val themeSetting: StateFlow<String> = _themeSetting.asStateFlow()

    // Auth screen guard status
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    // Cloud syncing indicator
    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing.asStateFlow()

    // Reactive current budget stream based on selected month key
    val budgetState: StateFlow<Budget?> = currentMonthKey.flatMapLatest { key ->
        repository.getBudgetForMonth(key)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Pre-propulate some typical Brazilian/Portuguese records if database is fresh
        viewModelScope.launch {
            val list = repository.expenseDao.getAllExpensesDirect()
            if (list.isEmpty()) {
                prePopulateDatabase()
            }
        }
    }

    private suspend fun prePopulateDatabase() {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        // Standard sample users for collaborative management
        repository.insertUser(CollaborativeUser(name = "Ricardo Nunes", email = "ricardo.nunes1@pucpr.br", role = "Administrador"))
        repository.insertUser(CollaborativeUser(name = "Ana Souza", email = "ana.souza@gmail.com", role = "Editor"))
        repository.insertUser(CollaborativeUser(name = "Pedro Lima", email = "pedro.lima@yahoo.com", role = "Leitor"))

        // Selected month budget target
        repository.insertBudget(Budget(monthKey = getCurrentMonthString(), limitAmount = 3000.0))

        // Example mock records (keeps UI from looking empty and dry)
        repository.insertExpense(Expense(amount = 265.80, description = "Supermercado Carrefour", category = "Alimentação", dateTimestamp = now - oneDayMs, tags = "rancho,alimentação,carrefour", synced = true))
        repository.insertExpense(Expense(amount = 120.00, description = "Gasolina Posto Shell", category = "Transporte", dateTimestamp = now - 2 * oneDayMs, tags = "shell,viagem", synced = true))
        repository.insertExpense(Expense(amount = 45.90, description = "Fármacia Pague Menos", category = "Saúde", dateTimestamp = now - 3 * oneDayMs, tags = "remedio", synced = false))
        repository.insertExpense(Expense(amount = 199.90, description = "Energia Coelba", category = "Moradia", dateTimestamp = now - 4 * oneDayMs, tags = "luz,casa", isRecurring = true, synced = true))
        repository.insertExpense(Expense(amount = 89.90, description = "Internet Vivo Fibra", category = "Moradia", dateTimestamp = now - 5 * oneDayMs, tags = "internet,casa", isRecurring = true, synced = false))
        repository.insertExpense(Expense(amount = 150.00, description = "Cinema & Jantar", category = "Lazer", dateTimestamp = now - 6 * oneDayMs, tags = "cinema,pizza", synced = false))

        // Recurrent reminders
        repository.insertReminder(RecurringReminder(title = "Aluguel Apartamento", amount = 1400.0, category = "Moradia", dayOfMonth = 5))
        repository.insertReminder(RecurringReminder(title = "Mensalidade Academia", amount = 119.0, category = "Saúde", dayOfMonth = 10))
        repository.insertReminder(RecurringReminder(title = "Assinatura Netflix Premium", amount = 55.90, category = "Lazer", dayOfMonth = 15))
    }

    fun getCurrentMonthString(): String {
        return SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    }

    fun selectMonth(monthKey: String) {
        _currentMonthKey.value = monthKey
    }

    fun changeActiveRole(role: String) {
        _activeUserRole.value = role
    }

    fun setTheme(theme: String) {
        _themeSetting.value = theme
    }

    fun authenticate() {
        _isAuthenticated.value = true
    }

    fun logout() {
        _isAuthenticated.value = false
    }

    fun triggerSync() {
        viewModelScope.launch {
            _syncing.value = true
            repository.syncWithCloud()
            _syncing.value = false
        }
    }

    fun addExpense(description: String, amount: Double, category: String, tags: String, dateTimestamp: Long, isRecurring: Boolean) {
        if (activeUserRole.value == "Leitor") return
        viewModelScope.launch {
            repository.insertExpense(
                Expense(
                    description = description,
                    amount = amount,
                    category = category,
                    tags = tags,
                    dateTimestamp = dateTimestamp,
                    isRecurring = isRecurring,
                    synced = false
                )
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        if (activeUserRole.value == "Leitor") return
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun setBudgetLimit(amount: Double) {
        if (activeUserRole.value == "Leitor") return
        viewModelScope.launch {
            repository.insertBudget(Budget(monthKey = currentMonthKey.value, limitAmount = amount))
        }
    }

    fun addReminder(title: String, amount: Double, category: String, day: Int) {
        if (activeUserRole.value == "Leitor") return
        viewModelScope.launch {
            repository.insertReminder(RecurringReminder(title = title, amount = amount, category = category, dayOfMonth = day))
        }
    }

    fun deleteReminder(reminder: RecurringReminder) {
        if (activeUserRole.value == "Leitor") return
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun addUser(name: String, email: String, role: String) {
        if (activeUserRole.value != "Administrador") return
        viewModelScope.launch {
            repository.insertUser(CollaborativeUser(name = name, email = email, role = role))
        }
    }

    fun deleteUser(user: CollaborativeUser) {
        if (activeUserRole.value != "Administrador") return
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }
}
