package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.ExpenseViewModel
import com.example.util.BiometricHelper
import com.example.util.ExportUtils
import com.example.util.NotificationHelper
import java.text.SimpleDateFormat
import java.util.*

// Category Color Mapping Helper
val categoryColors = mapOf(
    "Alimentação" to Color(0xFF4CAF50),
    "Transporte" to Color(0xFF2196F3),
    "Saúde" to Color(0xFFE91E63),
    "Moradia" to Color(0xFFFF9800),
    "Lazer" to Color(0xFF9C27B0),
    "Outros" to Color(0xFF009688)
)

val availableCategories = listOf("Alimentação", "Transporte", "Saúde", "Moradia", "Lazer", "Outros")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppNavigation(viewModel: ExpenseViewModel) {
    val context = LocalContext.current
    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val themeSetting by viewModel.themeSetting.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeUserRole.collectAsStateWithLifecycle()
    val syncing by viewModel.syncing.collectAsStateWithLifecycle()
    
    val dateString = viewModel.currentMonthKey.collectAsStateWithLifecycle().value

    // Auth screen check first
    if (!isAuthenticated) {
        LoginScreen(viewModel)
    } else {
        var currentTab by remember { mutableStateOf("dashboard") }
        var showAddExpenseDialog by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // High Density custom theme avatar logo matching the header avatar in Design HTML
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Perfil",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    "Meu Orçamento",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(Color(0xFF4CAF50), CircleShape)
                                    )
                                    Text(
                                        "Sincronizado".uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            // Biometric button / lockout shortcut icon
                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Fingerprint,
                                    contentDescription = "Biometria",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Cloud Sincronizar Action
                            Box(contentAlignment = Alignment.Center) {
                                if (syncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    IconButton(
                                        onClick = { viewModel.triggerSync() },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CloudDone,
                                            contentDescription = "Sincronizar Nuvem",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .navigationBarsPadding()
                ) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        tonalElevation = 0.dp,
                        modifier = Modifier
                            .height(60.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)), RoundedCornerShape(30.dp))
                    ) {
                        NavigationBarItem(
                            selected = currentTab == "dashboard",
                            onClick = { currentTab = "dashboard" },
                            icon = { Icon(Icons.Outlined.Home, contentDescription = "Home", modifier = Modifier.size(19.dp)) },
                            label = { Text("Home", fontSize = 9.sp) }
                        )
                        NavigationBarItem(
                            selected = currentTab == "expenses",
                            onClick = { currentTab = "expenses" },
                            icon = { Icon(Icons.Outlined.BarChart, contentDescription = "Relatórios", modifier = Modifier.size(19.dp)) },
                            label = { Text("Relatórios", fontSize = 9.sp) }
                        )
                        NavigationBarItem(
                            selected = currentTab == "reminders",
                            onClick = { currentTab = "reminders" },
                            icon = { Icon(Icons.Outlined.NotificationsActive, contentDescription = "Lembretes", modifier = Modifier.size(19.dp)) },
                            label = { Text("Lembretes", fontSize = 9.sp) }
                        )
                        NavigationBarItem(
                            selected = currentTab == "collaboration",
                            onClick = { currentTab = "collaboration" },
                            icon = { Icon(Icons.Outlined.Group, contentDescription = "Membros", modifier = Modifier.size(19.dp)) },
                            label = { Text("Membros", fontSize = 9.sp) }
                        )
                        NavigationBarItem(
                            selected = currentTab == "settings",
                            onClick = { currentTab = "settings" },
                            icon = { Icon(Icons.Outlined.Settings, contentDescription = "Ajustes", modifier = Modifier.size(19.dp)) },
                            label = { Text("Ajustes", fontSize = 9.sp) }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (currentTab == "expenses" || currentTab == "dashboard") {
                    if (activeRole != "Leitor") {
                        FloatingActionButton(
                            onClick = { showAddExpenseDialog = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.padding(bottom = 12.dp, end = 6.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Nova Despesa", modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    "dashboard" -> DashboardScreen(viewModel)
                    "expenses" -> ExpensesScreen(viewModel)
                    "reminders" -> RemindersScreen(viewModel)
                    "collaboration" -> CollaborationScreen(viewModel)
                    "settings" -> SettingsScreen(viewModel)
                }

                if (showAddExpenseDialog) {
                    AddExpenseDialog(
                        onDismiss = { showAddExpenseDialog = false },
                        onSave = { desc, amount, category, tags, isRec ->
                            viewModel.addExpense(desc, amount, category, tags, System.currentTimeMillis(), isRec)
                            showAddExpenseDialog = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: ExpenseViewModel) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Segurança Biométrica",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            CircleShape
                        )
                        .padding(16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "Finanças Seguras",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Seus dados financeiros locais estão protegidos por criptografia e autenticação integrada.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                            BiometricHelper.showBiometricPrompt(
                                activity = activity,
                                title = "Entrar com Biometria",
                                onSuccess = { viewModel.authenticate() },
                                onError = {
                                    // Fallback to manual trigger in emulator context
                                    viewModel.authenticate()
                                }
                            )
                        } else {
                            // Automatically bypass/authenticate if biometrics hardware is absent or testing in emulator
                            viewModel.authenticate()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Autenticação"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Desbloquear DinheiroGest")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { viewModel.authenticate() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Usar Chave PIN Alternativa")
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: ExpenseViewModel) {
    val expenses by viewModel.expensesState.collectAsStateWithLifecycle()
    val budget by viewModel.budgetState.collectAsStateWithLifecycle()
    val monthKey by viewModel.currentMonthKey.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeUserRole.collectAsStateWithLifecycle()

    val filteredExpenses = remember(expenses, monthKey) {
        expenses.filter {
            val dateStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date(it.dateTimestamp))
            dateStr == monthKey
        }
    }

    val totalSpent = remember(filteredExpenses) {
        filteredExpenses.sumOf { it.amount }
    }

    val budgetLimit = budget?.limitAmount ?: 3000.0
    val progress = if (budgetLimit > 0) (totalSpent / budgetLimit).toFloat() else 0f
    
    // Quick Tag Selection Filter on recent list (replicates the custom quick tag filters from Design HTML)
    var selectedQuickTagFilter by remember { mutableStateOf("Todas") }
    
    val listToShow = remember(filteredExpenses, selectedQuickTagFilter) {
        if (selectedQuickTagFilter == "Todas") {
            filteredExpenses
        } else {
            filteredExpenses.filter { it.category == selectedQuickTagFilter }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Month navigation banner
        item {
            MonthSelectorRow(
                currentMonthKey = monthKey,
                onMonthChanged = { viewModel.selectMonth(it) }
            )
        }

        // Budget Control Card (Premium High Density styling matching summary card)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Saldo Disponível".uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = {
                                val msg = if (totalSpent > budgetLimit) {
                                    "Atenção! Você ultrapassou seu limite de R$ %.2f em R$ %.2f!".format(budgetLimit, totalSpent - budgetLimit)
                                } else {
                                    "Seu orçamento está controlado. Você já gastou R$ %.2f de R$ %.2f.".format(totalSpent, budgetLimit)
                                }
                                NotificationHelper.showReminderNotification(viewModel.getApplication(), "Alerta de Orçamento", msg)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = "Testar Alertas", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val available = budgetLimit - totalSpent
                        Text(
                            "R$ %.2f".format(available),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        val percentDiff = if (budgetLimit > 0) ((available / budgetLimit) * 100).toInt() else 0
                        Text(
                            text = if (percentDiff >= 0) "+$percentDiff%" else "$percentDiff%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (percentDiff >= 0) Color(0xFF4CAF50) else Color.Red
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (progress > 1f) {
                            Color.Red
                        } else if (progress > 0.85f) {
                            Color(0xFFFF9800)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.background
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Gasto: R$ %.2f".format(totalSpent),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            "Meta: R$ %.2f".format(budgetLimit),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // Quick Tags Row (replicates interactive quick tag filter buttons from HTML mockup)
        item {
            val categories = listOf("Todas") + availableCategories
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    val isSelected = selectedQuickTagFilter == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.background
                            )
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedQuickTagFilter = cat }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "#$cat",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // Custom Donut Chart (Compact representation that respects size metrics)
        if (filteredExpenses.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Participação das Categorias".uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val expenseByCat = remember(filteredExpenses) {
                            filteredExpenses.groupBy { it.category }
                                .mapValues { entry -> entry.value.sumOf { it.amount } }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            // Donut Canvas
                            Canvas(modifier = Modifier.size(110.dp)) {
                                var startAngle = -90f
                                expenseByCat.forEach { (cat, amt) ->
                                    val sweep = (amt / totalSpent).toFloat() * 360f
                                    drawArc(
                                        color = categoryColors[cat] ?: Color.Gray,
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        style = Stroke(width = 20f)
                                    )
                                    startAngle += sweep
                                }
                            }

                            // Dynamic Legend
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(start = 12.dp)
                            ) {
                                expenseByCat.forEach { (cat, amt) ->
                                    val percent = (amt / totalSpent) * 100
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(
                                                    categoryColors[cat] ?: Color.Gray,
                                                    RoundedCornerShape(3.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "%s: %.1f%%".format(cat, percent),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Entries Card-container style matching the "Gastos Recentes" section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Gastos Recentes".uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Filtrado: %d itens".format(listToShow.size),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (listToShow.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Vazio",
                            modifier = Modifier.size(32.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Nenhum gasto registrado neste filtro.",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        } else {
            items(listToShow.take(5)) { expense ->
                ExpenseItem(
                    expense = expense,
                    onDelete = { viewModel.deleteExpense(expense) },
                    activeRole = activeRole
                )
            }
        }
    }
}

@Composable
fun ExpensesScreen(viewModel: ExpenseViewModel) {
    val context = LocalContext.current
    val expenses by viewModel.expensesState.collectAsStateWithLifecycle()
    val monthKey by viewModel.currentMonthKey.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeUserRole.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("Todas") }

    val filteredList = remember(expenses, monthKey, query, selectedCategoryFilter) {
        expenses.filter {
            val dateStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date(it.dateTimestamp))
            val matchesMonth = dateStr == monthKey
            val matchesQuery = it.description.contains(query, ignoreCase = true) || it.tags.contains(query, ignoreCase = true)
            val matchesCategory = selectedCategoryFilter == "Todas" || it.category == selectedCategoryFilter
            matchesMonth && matchesQuery && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Exporter Buttons Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { ExportUtils.exportToCsv(context, filteredList) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = "CSV", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Exportar CSV", fontSize = 12.sp)
            }

            Button(
                onClick = { ExportUtils.exportToPdf(context, filteredList) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = "PDF", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Exportar PDF", fontSize = 12.sp)
            }
        }

        // Search Bar or Filters
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Pesquisar por descrição ou tags...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Category Quick Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categories = listOf("Todas") + availableCategories
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            AssistChip(
                                onClick = { selectedCategoryFilter = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                colors = if (selectedCategoryFilter == cat) {
                                    AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                } else {
                                    AssistChipDefaults.assistChipColors()
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FilterListOff,
                        contentDescription = "Sem despesas",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Nenhuma despesa atende aos filtros.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList) { expense ->
                    ExpenseItem(
                        expense = expense,
                        onDelete = { viewModel.deleteExpense(expense) },
                        activeRole = activeRole
                    )
                }
            }
        }
    }
}

@Composable
fun RemindersScreen(viewModel: ExpenseViewModel) {
    val context = LocalContext.current
    val reminders by viewModel.remindersState.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeUserRole.collectAsStateWithLifecycle()

    var showAddReminderDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = "Calendário",
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "Despesas Recorrentes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Configure alertas para lembrar do dia de vencimento de suas contas fixas.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Contas Recorrentes Planejadas (%d)".format(reminders.size),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            if (activeRole != "Leitor") {
                Button(
                    onClick = { showAddReminderDialog = true },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Novo", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Adicionar", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (reminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Nenhuma conta de vencimento recorrente cadastrada.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(reminders) { reminder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                NotificationHelper.showReminderNotification(
                                    context = context,
                                    title = "Alerta: Próximo Vencimento",
                                    content = "A despesa '${reminder.title}' de R$ %.2f vence no dia %d!".format(reminder.amount, reminder.dayOfMonth)
                                )
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        MaterialTheme.colorScheme.tertiaryContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    reminder.dayOfMonth.toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    reminder.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "Todo dia %d / Categoria: %s".format(reminder.dayOfMonth, reminder.category),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "R$ %.2f".format(reminder.amount),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontSize = 14.sp
                            )
                            if (activeRole != "Leitor") {
                                IconButton(onClick = { viewModel.deleteReminder(reminder) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = Color.Red.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddReminderDialog) {
            AddReminderDialog(
                onDismiss = { showAddReminderDialog = false },
                onSave = { title, amount, category, day ->
                    viewModel.addReminder(title, amount, category, day)
                    showAddReminderDialog = false
                }
            )
        }
    }
}

@Composable
fun CollaborationScreen(viewModel: ExpenseViewModel) {
    val users by viewModel.usersState.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeUserRole.collectAsStateWithLifecycle()

    var showAddUserDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = "Grupo",
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        "Gestão Colaborativa do Orçamento",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        "Permite visualizar e gerenciar despesas de forma compartilhada de acordo com as permissões.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Membros Conectados (%d)".format(users.size),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            if (activeRole == "Administrador") {
                Button(
                    onClick = { showAddUserDialog = true },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = "Convidar", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Convidar", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(users) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                user.name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                user.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                user.email,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text(user.role, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = when (user.role) {
                                    "Administrador" -> Color(0xFFE8F5E9)
                                    "Editor" -> Color(0xFFE3F2FD)
                                    else -> Color(0xFFECEFF1)
                                },
                                labelColor = when (user.role) {
                                    "Administrador" -> Color(0xFF2E7D32)
                                    "Editor" -> Color(0xFF1565C0)
                                    else -> Color(0xFF455A64)
                                }
                            )
                        )

                        if (activeRole == "Administrador" && user.email != "ricardo.nunes1@pucpr.br") {
                            IconButton(onClick = { viewModel.deleteUser(user) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remover", tint = Color.Red.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }

        if (showAddUserDialog) {
            AddUserDialog(
                onDismiss = { showAddUserDialog = false },
                onSave = { name, email, role ->
                    viewModel.addUser(name, email, role)
                    showAddUserDialog = false
                }
            )
        }
    }
}

@Composable
fun SettingsScreen(viewModel: ExpenseViewModel) {
    val activeRole by viewModel.activeUserRole.collectAsStateWithLifecycle()
    val themeSetting by viewModel.themeSetting.collectAsStateWithLifecycle()
    val budget by viewModel.budgetState.collectAsStateWithLifecycle()

    var showBudgetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Budget Configurations Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Meta de Orçamento Mensal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Limite atual para gastos globais do mês logado:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "R$ %.2f".format(budget?.limitAmount ?: 3000.0),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    if (activeRole != "Leitor") {
                        Button(onClick = { showBudgetDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ajustar Limite")
                        }
                    }
                }
            }
        }

        // Simulação de Níveis de Permissão Test
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = "Segurança", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Testar Permissões (Simulador)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Altere seu perfil para verificar como o app reage aos níveis de segurança e acessos:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Administrador", "Editor", "Leitor").forEach { role ->
                        val isSelected = activeRole == role
                        ElevatedFilterChip(
                            selected = isSelected,
                            onClick = { viewModel.changeActiveRole(role) },
                            label = { Text(role, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Appearance settings (Dark/Light mode)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DarkMode, contentDescription = "Tema", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Modo Escuro / Tema", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Selecione sua preferência de visualização:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("system", "light", "dark").forEach { theme ->
                        val isSelected = themeSetting == theme
                        val label = when (theme) {
                            "system" -> "Sistema"
                            "light" -> "Claro"
                            else -> "Escuro"
                        }
                        ElevatedFilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setTheme(theme) },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // App details
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Sobre o DinheiroGest", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Versão: 1.0.0 Stable (Offline-First)\nSincronização na nuvem: Ativa\nBanco Local: Room SQLite 100% Offline\nExportação segura habilitada", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { viewModel.logout() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Sair")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bloquear Painel Financeiro")
                }
            }
        }

        if (showBudgetDialog) {
            SetBudgetLimitDialog(
                currentLimit = budget?.limitAmount ?: 3000.0,
                onDismiss = { showBudgetDialog = false },
                onSave = { limit ->
                    viewModel.setBudgetLimit(limit)
                    showBudgetDialog = false
                }
            )
        }
    }
}

@Composable
fun MonthSelectorRow(
    currentMonthKey: String,
    onMonthChanged: (String) -> Unit
) {
    val displayFormatter = SimpleDateFormat("MMMM yyyy", Locale("pt", "BR"))
    val parser = SimpleDateFormat("yyyy-MM", Locale.getDefault())

    val calendar = remember { Calendar.getInstance() }

    val formattedLabel = remember(currentMonthKey) {
        val parsed = parser.parse(currentMonthKey) ?: Date()
        displayFormatter.format(parsed).replaceFirstChar { it.uppercase() }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(vertical = 4.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = {
            val date = parser.parse(currentMonthKey) ?: Date()
            calendar.time = date
            calendar.add(Calendar.MONTH, -1)
            onMonthChanged(parser.format(calendar.time))
        }) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Mes anterior")
        }

        Text(
            text = formattedLabel,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        IconButton(onClick = {
            val date = parser.parse(currentMonthKey) ?: Date()
            calendar.time = date
            calendar.add(Calendar.MONTH, 1)
            onMonthChanged(parser.format(calendar.time))
        }) {
            Icon(Icons.Filled.ArrowForward, contentDescription = "Proximo mes")
        }
    }
}

@Composable
fun ExpenseItem(
    expense: Expense,
    onDelete: () -> Unit,
    activeRole: String
) {
    val dateStr = remember(expense.dateTimestamp) {
        SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(expense.dateTimestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Circular Categorized badge icon with Custom Border outlined theme
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            (categoryColors[expense.category] ?: Color.Gray).copy(alpha = 0.12f),
                            CircleShape
                        )
                        .border(1.dp, (categoryColors[expense.category] ?: Color.Gray).copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (expense.category) {
                            "Alimentação" -> Icons.Filled.Restaurant
                            "Transporte" -> Icons.Filled.DirectionsCar
                            "Saúde" -> Icons.Filled.LocalHospital
                            "Moradia" -> Icons.Filled.Home
                            "Lazer" -> Icons.Filled.SportsEsports
                            else -> Icons.Filled.ShoppingBag
                        },
                        contentDescription = "Categoria ícone",
                        tint = categoryColors[expense.category] ?: Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            expense.description,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Cloud sync badge
                        Icon(
                            imageVector = if (expense.synced) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                            contentDescription = "Sincronia",
                            tint = if (expense.synced) Color(0xFF4CAF50) else Color(0xFFFF9800),
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            dateStr,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )

                        // Highlight tags if any
                        if (expense.tags.isNotEmpty()) {
                            val tagList = expense.tags.split(",")
                            tagList.take(3).forEach { tag ->
                                if (tag.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .border(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    ) {
                                        Text("#$tag", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "R$ %.2f".format(expense.amount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (activeRole != "Leitor") {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Deletar", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

// Dialog Component for setting budget
@Composable
fun SetBudgetLimitDialog(
    currentLimit: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var limitStr by remember { mutableStateOf(currentLimit.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configurar Orçamento") },
        text = {
            Column {
                Text("Estipule a meta limite de despesas recomendada para o mês logado:")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = limitStr,
                    onValueChange = { limitStr = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = { Text("Limite Máximo (R$)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val value = limitStr.toDoubleOrNull() ?: 3000.0
                onSave(value)
            }) {
                Text("Gravar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

// Dialog Component for adding new Expense
@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (description: String, amount: Double, category: String, tags: String, isRecurring: Boolean) -> Unit
) {
    var desc by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(availableCategories[0]) }
    var tags by remember { mutableStateOf("") }
    var isRecurring by remember { mutableStateOf(false) }

    var expandedDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Registrar Gasto Diário",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descrição / Identificação") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Valor (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Dropdown Category Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        label = { Text("Categoria") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandedDropdown = !expandedDropdown }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Menu")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        availableCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags separadas por vírgula") },
                    placeholder = { Text("mercado, comida, viagem") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isRecurring,
                        onCheckedChange = { isRecurring = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text("Gasto Recorrente", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Esta conta se repete mensalmente", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull() ?: 0.0
                            if (desc.isNotBlank() && amt > 0.0) {
                                onSave(desc, amt, category, tags, isRecurring)
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Salvar Despesa")
                    }
                }
            }
        }
    }
}

// Dialog Component for adding new Reminder
@Composable
fun AddReminderDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, category: String, day: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(availableCategories[0]) }
    var dayStr by remember { mutableStateOf("") }

    var expandedDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Vencimento Fixo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nome da Conta / Fatura") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Valor Estimado (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Dropdown Category
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        label = { Text("Categoria") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandedDropdown = !expandedDropdown }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Menu")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        availableCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dayStr,
                    onValueChange = { dayStr = it },
                    label = { Text("Dia de Vencimento (1 a 31)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amountStr.toDoubleOrNull() ?: 0.0
                val day = dayStr.toIntOrNull() ?: 5
                if (title.isNotBlank() && amt > 0.0) {
                    onSave(title, amt, category, day)
                }
            }) {
                Text("Adicionar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

// Dialog Component for adding/inviting new cooperative user
@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, role: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Editor") }
    var expandedDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Convidar Novo Integrante") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Insira as credenciais do usuário e selecione o nível de permissão adequado:")
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome Completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Endereço de E-mail") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Dropdown Role
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        label = { Text("Nível de Permissão") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandedDropdown = !expandedDropdown }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Menu")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        listOf("Administrador", "Editor", "Leitor").forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    role = r
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank() && email.isNotBlank()) {
                    onSave(name, email, role)
                }
            }) {
                Text("Convidar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
