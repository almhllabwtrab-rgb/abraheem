package com.lawfirm.manager.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawfirm.manager.data.local.entity.DocumentEntity
import com.lawfirm.manager.data.local.entity.PaymentEntity
import com.lawfirm.manager.data.local.entity.SessionEntity
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.viewmodel.MainViewModel
import com.lawfirm.manager.util.PdfReportGenerator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailsScreen(
    viewModel: MainViewModel,
    caseId: Long,
    onBack: () -> Unit,
    onEditCase: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val caseEntity by viewModel.getCaseById(caseId).collectAsState(initial = null)
    val sessions by viewModel.getSessionsForCase(caseId).collectAsState(initial = emptyList())
    val payments by viewModel.getPaymentsForCase(caseId).collectAsState(initial = emptyList())
    val documents by viewModel.getDocumentsForCase(caseId).collectAsState(initial = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("بيانات القضية", "سجل الجلسات", "الأتعاب والمالية", "الأرشيف")

    var showAddSessionDialog by remember { mutableStateOf(false) }
    var showAddPaymentDialog by remember { mutableStateOf(false) }
    var showAddDocDialog by remember { mutableStateOf(false) }

    val currentCase = caseEntity ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("قضية رقم ${currentCase.caseNumber}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        PdfReportGenerator.generateAndShareCaseReport(
                            context = context,
                            officeName = settings.officeName,
                            caseEntity = currentCase,
                            sessions = sessions,
                            payments = payments,
                            currency = settings.currencySymbol
                        )
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "تصدير PDF")
                    }
                    IconButton(onClick = onEditCase) {
                        Icon(Icons.Default.Edit, contentDescription = "تعديل")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = GoldAccent
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            AnimatedContent(targetState = selectedTab, label = "tab_transition") { tab ->
                when (tab) {
                    0 -> CaseInfoTab(currentCase)
                    1 -> SessionsTab(
                        sessions = sessions,
                        onAddSession = { showAddSessionDialog = true },
                        onDeleteSession = { viewModel.deleteSession(it) }
                    )
                    2 -> FinancialLedgerTab(
                        totalFees = currentCase.totalFees,
                        payments = payments,
                        currency = settings.currencySymbol,
                        onAddPayment = { showAddPaymentDialog = true },
                        onDeletePayment = { viewModel.deletePayment(it) }
                    )
                    3 -> DocumentsArchiveTab(
                        documents = documents,
                        onAddDocument = { showAddDocDialog = true },
                        onDeleteDocument = { viewModel.deleteDocument(it) }
                    )
                }
            }
        }
    }

    if (showAddSessionDialog) {
        AddSessionDialog(
            caseId = caseId,
            onDismiss = { showAddSessionDialog = false },
            onSave = {
                viewModel.addOrUpdateSession(it)
                showAddSessionDialog = false
            }
        )
    }

    if (showAddPaymentDialog) {
        AddPaymentDialog(
            caseId = caseId,
            onDismiss = { showAddPaymentDialog = false },
            onSave = {
                viewModel.addPayment(it)
                showAddPaymentDialog = false
            }
        )
    }

    if (showAddDocDialog) {
        AddDocumentDialog(
            caseId = caseId,
            onDismiss = { showAddDocDialog = false },
            onSave = {
                viewModel.addDocument(it)
                showAddDocDialog = false
            }
        )
    }
}

@Composable
private fun CaseInfoTab(c: com.lawfirm.manager.data.local.entity.CaseEntity) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoLine("رقم القضية", c.caseNumber)
                    InfoLine("نوع القضية", c.caseType)
                    InfoLine("المحكمة", c.courtName)
                    InfoLine("الدائرة", c.circuit.ifBlank { "غير محدد" })
                    InfoLine("اسم الموكل", "${c.clientName} (${c.clientRole})")
                    InfoLine("اسم الخصم", c.opponentName.ifBlank { "غير محدد" })
                    InfoLine("موضوع الدعوى", c.subject.ifBlank { "لا يوجد وصف" })
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        HorizontalDivider(modifier = Modifier.padding(top = 6.dp), thickness = 0.5.dp)
    }
}

@Composable
private fun SessionsTab(
    sessions: List<SessionEntity>,
    onAddSession: () -> Unit,
    onDeleteSession: (SessionEntity) -> Unit
) {
    val formatter = SimpleDateFormat("EEEE dd/MM/yyyy - hh:mm a", Locale("ar"))

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onAddSession,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDark)
            ) {
                Icon(Icons.Default.EventNote, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("إضافة جلسة جديدة وتفعيل التنبيه", fontWeight = FontWeight.Bold)
            }
        }

        items(sessions, key = { it.id }) { s ->
            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatter.format(Date(s.sessionDateMillis)),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { onDeleteSession(s) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color.Red)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("ما تم في الجلسة:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(s.whatHappened.ifBlank { "لم يُدوّن بعد" }, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("المطلوب للجلسة القادمة:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                    Text(s.requiredForNext.ifBlank { "لا يوجد" }, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun FinancialLedgerTab(
    totalFees: Double,
    payments: List<PaymentEntity>,
    currency: String,
    onAddPayment: () -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit
) {
    val paid = payments.sumOf { it.amount }
    val remaining = (totalFees - paid).coerceAtLeast(0.0)
    val formatter = SimpleDateFormat("yyyy/MM/dd", Locale("ar"))

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("إجمالي الأتعاب", fontSize = 12.sp)
                        Text("$totalFees $currency", fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("المستلم", fontSize = 12.sp)
                        Text("$paid $currency", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                    Column {
                        Text("المتبقي", fontSize = 12.sp)
                        Text("$remaining $currency", fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    }
                }
            }
        }

        item {
            Button(
                onClick = onAddPayment,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDark)
            ) {
                Icon(Icons.Default.Payments, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("تسجيل دفعة مالية مستلمة", fontWeight = FontWeight.Bold)
            }
        }

        items(payments, key = { it.id }) { p ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${p.amount} $currency", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("${p.note} - ${formatter.format(Date(p.paymentDateMillis))}", fontSize = 12.sp)
                    }
                    IconButton(onClick = { onDeletePayment(p) }) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentsArchiveTab(
    documents: List<DocumentEntity>,
    onAddDocument: () -> Unit,
    onDeleteDocument: (DocumentEntity) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onAddDocument,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDark)
            ) {
                Icon(Icons.Default.AttachFile, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("إرفاق مستند أو صورة (وكالة / هوية / مذكرة)", fontWeight = FontWeight.Bold)
            }
        }

        items(documents, key = { it.id }) { doc ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.title, fontWeight = FontWeight.Bold)
                        Text("التصنيف: ${doc.category}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                    Row {
                        IconButton(onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(doc.fileUri), doc.mimeType)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                            }
                        }) {
                            Icon(Icons.Default.OpenInNew, contentDescription = "فتح")
                        }
                        IconButton(onClick = { onDeleteDocument(doc) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddSessionDialog(
    caseId: Long,
    onDismiss: () -> Unit,
    onSave: (SessionEntity) -> Unit
) {
    val context = LocalContext.current
    val cal = remember { Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7); set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0) } }
    var selectedMillis by remember { mutableLongStateOf(cal.timeInMillis) }
    var whatHappened by remember { mutableStateOf("") }
    var requiredForNext by remember { mutableStateOf("") }
    var alarmEnabled by remember { mutableStateOf(true) }

    val dateStr = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale("ar")).format(Date(selectedMillis))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("جدولة جلسة قضائية") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                cal.set(y, m, d)
                                TimePickerDialog(
                                    context,
                                    { _, h, min ->
                                        cal.set(Calendar.HOUR_OF_DAY, h)
                                        cal.set(Calendar.MINUTE, min)
                                        selectedMillis = cal.timeInMillis
                                    },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    false
                                ).show()
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("التاريخ والوقت: $dateStr")
                }

                OutlinedTextField(
                    value = whatHappened,
                    onValueChange = { whatHappened = it },
                    label = { Text("ما تم في الجلسة") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = requiredForNext,
                    onValueChange = { requiredForNext = it },
                    label = { Text("المطلوب للجلسة القادمة") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
                    Text("تفعيل منبه كامل الشاشة قبل الجلسة بيوم")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    SessionEntity(
                        caseId = caseId,
                        sessionDateMillis = selectedMillis,
                        whatHappened = whatHappened,
                        requiredForNext = requiredForNext,
                        alarmEnabled = alarmEnabled
                    )
                )
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AddPaymentDialog(
    caseId: Long,
    onDismiss: () -> Unit,
    onSave: (PaymentEntity) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("دفعة من الأتعاب") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل دفعة مالية") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("المبلغ المستلم") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("البيان / طريقة الدفع") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (amt > 0) {
                    onSave(PaymentEntity(caseId = caseId, amount = amt, note = note))
                }
            }) { Text("تسجيل") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AddDocumentDialog(
    caseId: Long,
    onDismiss: () -> Unit,
    onSave: (DocumentEntity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("وكالة شرعية") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedMime by remember { mutableStateOf("*/*") }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            pickedUri = it
            pickedMime = context.contentResolver.getType(it) ?: "*/*"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إرفاق مستند قانوني") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان المستند") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("التصنيف (هوية / وكالة / مذكرة / حكم)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { launcher.launch(arrayOf("application/pdf", "image/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (pickedUri != null) "تم اختيار الملف بنجاح ✓" else "اختر ملف PDF أو صورة")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank() && pickedUri != null) {
                    onSave(
                        DocumentEntity(
                            caseId = caseId,
                            title = title,
                            category = category,
                            fileUri = pickedUri.toString(),
                            mimeType = pickedMime
                        )
                    )
                }
            }) { Text("حفظ في الأرشيف") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
