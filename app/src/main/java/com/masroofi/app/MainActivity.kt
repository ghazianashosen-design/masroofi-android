package com.masroofi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.keyboard.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.lifecycleScope
import com.masroofi.app.data.MasroofiDatabase
import com.masroofi.app.data.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

private val Green = Color(0xFF059669)
private val DarkGreen = Color(0xFF0F766E)
private val Red = Color(0xFFE11D48)
private val Page = Color(0xFFF1F5F9)
private const val INCOME = "income"
private const val EXPENSE = "expense"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = MasroofiDatabase.getInstance(this).transactionDao()
        setContent {
            MaterialTheme {
                androidx.compose CompositionRoot@Composable
                {
                    androidx.compose CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        val transactions by dao.observeAll().collectAsState(initial = emptyList())
                        MasroofiHome(
                            transactions = transactions,
                            onSave = { item -> lifecycleScope.launch { withContext(Dispatchers.IO) { dao.insert(item) } } }
                        )
                    }
                }
            }
        }
    }
}

private data class CategoryOption(val key: String, val label: String)
private val categories = listOf(
    CategoryOption("food", "الطعام والمطاعم"),
    CategoryOption("shopping", "التسوق"),
    CategoryOption("transport", "المواصلات"),
    CategoryOption("bills", "الفواتير"),
    CategoryOption("salary", "الراتب / الدخل"),
    CategoryOption("other", "أخرى")
)

@Composable
private fun MasroofiHome(transactions: List<TransactionEntity>, onSave: (TransactionEntity) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var transactionType by remember { mutableStateOf(EXPENSE) }
    val income = transactions.filter { it.type == INCOME }.sumOf { it.amountHalalas }
    val expense = transactions.filter { it.type == EXPENSE }.sumOf { it.amountHalalas }
    val balance = income - expense

    Scaffold(
        containerColor = Page,
        floatingActionButton = {
            FloatingActionButton(onClick = { transactionType = EXPENSE; showDialog = true }, containerColor = Green, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "إضافة معاملة")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = CircleShape, color = Color(0xFFD1FAE5), modifier = Modifier.size(46.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text("أ", color = Green, fontWeight = FontWeight.Bold, fontSize = 19.sp) }
                        }
                        Column {
                            Text("مرحباً بك 👋", color = Color.Gray, fontSize = 12.sp)
                            Text("أحمد محمد", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }
                    }
                    IconButton(onClick = {}) { Icon(Icons.Default.Notifications, contentDescription = "الإشعارات", tint = Color(0xFF475569)) }
                }
            }
            item { BalanceCard(balance, income, expense) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction("إضافة مصروف", "−", Color(0xFFFFE4E6), Red, Modifier.weight(1f)) { transactionType = EXPENSE; showDialog = true }
                    QuickAction("إضافة دخل", "+", Color(0xFFD1FAE5), Green, Modifier.weight(1f)) { transactionType = INCOME; showDialog = true }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("آخر المعاملات", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), fontSize = 17.sp)
                        if (transactions.isEmpty()) {
                            Text("لا توجد معاملات بعد. أضف أول مصروف أو دخل.", color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(vertical = 14.dp))
                        } else {
                            transactions.take(30).forEach { TransactionRow(it) }
                        }
                    }
                }
            }
        }
    }
    if (showDialog) {
        TransactionDialog(type = transactionType, onDismiss = { showDialog = false }, onSave = { item -> onSave(item); showDialog = false })
    }
}

@Composable
private fun BalanceCard(balance: Long, income: Long, expense: Long) {
    Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Green)) {
        Column(
            Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Green, DarkGreen))).padding(22.dp)
        ) {
            Text("الرصيد المتاح", color = Color(0xFFD1FAE5), fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text("${money(balance)} ر.س", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 29.sp)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryAmount("الدخل", income, true)
                SummaryAmount("المصاريف", expense, false)
            }
        }
    }
}

@Composable
private fun SummaryAmount(label: String, amount: Long, isIncome: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f), modifier = Modifier.size(34.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        Column {
            Text(label, color = Color(0xFFD1FAE5), fontSize = 11.sp)
            Text("${money(amount)} ر.س", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun QuickAction(label: String, symbol: String, background: Color, foreground: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(76.dp), shape = RoundedCornerShape(18.dp), colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = background, contentColor = foreground)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(symbol, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TransactionRow(item: TransactionEntity) {
    val isIncome = item.type == INCOME
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(shape = RoundedCornerShape(13.dp), color = if (isIncome) Color(0xFFD1FAE5) else Color(0xFFFFE4E6), modifier = Modifier.size(43.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = if (isIncome) Green else Red) }
            }
            Column {
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                Text("${categoryLabel(item.category)} · ${dateLabel(item.createdAt)}", fontSize = 10.sp, color = Color.Gray)
            }
        }
        Text("${if (isIncome) "+" else "−"} ${money(item.amountHalalas)} ر.س", color = if (isIncome) Green else Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun TransactionDialog(type: String, onDismiss: () -> Unit, onSave: (TransactionEntity) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(if (type == INCOME) "salary" else "food") }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (type == INCOME) "إضافة دخل جديد" else "إضافة مصروف جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = amount, onValueChange = { amount = it; error = false }, label = { Text("المبلغ (ر.س)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان / الوصف") }, singleLine = true)
                Box {
                    OutlinedTextField(value = categoryLabel(category), onValueChange = {}, readOnly = true, label = { Text("الفئة") }, modifier = Modifier.fillMaxWidth())
                    Box(Modifier.matchParentSize().padding(top = 8.dp)) { TextButton(onClick = { expanded = true }, modifier = Modifier.fillMaxSize()) { } }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { option -> DropdownMenuItem(text = { Text(option.label) }, onClick = { category = option.key; expanded = false }) }
                    }
                }
                if (error) Text("أدخل عنواناً ومبلغاً صحيحاً أكبر من صفر.", color = Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = amount.trim().replace(',', '.').toDoubleOrNull()
                if (title.isBlank() || parsed == null || !parsed.isFinite() || parsed <= 0 || parsed > Long.MAX_VALUE / 100.0) {
                    error = true
                } else {
                    onSave(TransactionEntity(title = title.trim(), amountHalalas = (parsed * 100).toLong(), type = type, category = category))
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private fun money(halalas: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "US"))
    formatter.minimumFractionDigits = 2
    formatter.maximumFractionDigits = 2
    return formatter.format(halalas / 100.0)
}

private fun categoryLabel(key: String): String = categories.firstOrNull { it.key == key }?.label ?: "أخرى"

private fun dateLabel(timestamp: Long): String = java.text.SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale("ar")).format(java.util.Date(timestamp))
