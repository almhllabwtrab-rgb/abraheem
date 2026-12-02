package com.lawfirm.manager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lawfirm.manager.data.local.entity.CaseEntity
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCaseScreen(
    viewModel: MainViewModel,
    caseId: Long,
    onBack: () -> Unit
) {
    val existingCase by if (caseId != -1L) {
        viewModel.getCaseById(caseId).collectAsState(initial = null)
    } else {
        remember { mutableStateOf(null) }
    }

    var caseNumber by remember { mutableStateOf("") }
    var caseType by remember { mutableStateOf("مدني") }
    var courtName by remember { mutableStateOf("") }
    var circuit by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var clientRole by remember { mutableStateOf("مدعي") }
    var opponentName by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var totalFees by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("جارية") }

    LaunchedEffect(existingCase) {
        existingCase?.let { c ->
            caseNumber = c.caseNumber
            caseType = c.caseType
            courtName = c.courtName
            circuit = c.circuit
            clientName = c.clientName
            clientRole = c.clientRole
            opponentName = c.opponentName
            subject = c.subject
            totalFees = if (c.totalFees > 0) c.totalFees.toString() else ""
            status = c.status
        }
    }

    val caseTypes = listOf("مدني", "جنائي", "تجاري", "أحوال شخصية", "إداري", "عمالي")
    val roles = listOf("مدعي", "مدعى عليه", "مستأنف", "مستأنف ضده", "طاعن")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (caseId == -1L) "فتح ملف قضية جديدة" else "تعديل بيانات القضية") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = caseNumber,
                onValueChange = { caseNumber = it },
                label = { Text("رقم القضية *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("نوع القضية:", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                caseTypes.take(3).forEach { t ->
                    FilterChip(selected = caseType == t, onClick = { caseType = t }, label = { Text(t) })
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                caseTypes.drop(3).forEach { t ->
                    FilterChip(selected = caseType == t, onClick = { caseType = t }, label = { Text(t) })
                }
            }

            OutlinedTextField(
                value = courtName,
                onValueChange = { courtName = it },
                label = { Text("اسم المحكمة *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = circuit,
                onValueChange = { circuit = it },
                label = { Text("الدائرة القضائية") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("اسم الموكل *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text("صفة الموكل:", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                roles.take(3).forEach { r ->
                    FilterChip(selected = clientRole == r, onClick = { clientRole = r }, label = { Text(r) })
                }
            }

            OutlinedTextField(
                value = opponentName,
                onValueChange = { opponentName = it },
                label = { Text("اسم الخصم") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("موضوع الدعوى وملاحظات أولية") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = totalFees,
                onValueChange = { totalFees = it },
                label = { Text("إجمالي الأتعاب المتفق عليها") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (caseNumber.isNotBlank() && clientName.isNotBlank()) {
                        val entity = CaseEntity(
                            id = if (caseId == -1L) 0 else caseId,
                            caseNumber = caseNumber.trim(),
                            caseType = caseType,
                            courtName = courtName.trim(),
                            circuit = circuit.trim(),
                            clientName = clientName.trim(),
                            clientRole = clientRole,
                            opponentName = opponentName.trim(),
                            subject = subject.trim(),
                            totalFees = totalFees.toDoubleOrNull() ?: 0.0,
                            status = status
                        )
                        viewModel.saveCase(entity) { onBack() }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDark)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("حفظ ملف القضية", fontWeight = FontWeight.Bold)
            }
        }
    }
}
