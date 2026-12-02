package com.lawfirm.manager.ui.screens

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.viewmodel.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()

    var officeName by remember(settings.officeName) { mutableStateOf(settings.officeName) }
    var lawyerName by remember(settings.lawyerName) { mutableStateOf(settings.lawyerName) }
    var currency by remember(settings.currencySymbol) { mutableStateOf(settings.currencySymbol) }

    var backupPassword by remember { mutableStateOf("") }
    var showBackupPasswordDialog by remember { mutableStateOf<Boolean?>(null) } // true=export, false=import

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null && backupPassword.isNotBlank()) {
            viewModel.exportBackup(uri, backupPassword) { success ->
                Toast.makeText(
                    context,
                    if (success) "تم تصدير النسخة الاحتياطية المشفرة بنجاح" else "فشل التصدير",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && backupPassword.isNotBlank()) {
            viewModel.importBackup(uri, backupPassword) { success ->
                Toast.makeText(
                    context,
                    if (success) "تمت استعادة البيانات المشفرة بنجاح" else "كلمة المرور خاطئة أو الملف تالف",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإعدادات والأمان", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Office Profile Settings
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("بيانات مكتب المحاماة (تظهر في تقارير PDF)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = officeName,
                        onValueChange = { officeName = it },
                        label = { Text("اسم المكتب") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lawyerName,
                        onValueChange = { lawyerName = it },
                        label = { Text("اسم المحامي") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it },
                        label = { Text("رمز العملة (مثلاً: ر.س / ر.ي / ج.م / $)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            viewModel.updateOfficeInfo(officeName, lawyerName, currency)
                            Toast.makeText(context, "تم حفظ بيانات المكتب", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("حفظ التعديلات", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2. Smart Alarm Settings
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("إعدادات منبه الجلسات الذكي", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    val formattedTime = String.format(Locale.US, "%02d:%02d", settings.alarmHour, settings.alarmMinute)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("وقت التنبيه قبل الجلسة بيوم", fontWeight = FontWeight.Medium)
                            Text("الساعة الحالية للتنبيه: $formattedTime", fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        OutlinedButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, m -> viewModel.updateAlarmTime(h, m) },
                                settings.alarmHour,
                                settings.alarmMinute,
                                true
                            ).show()
                        }) {
                            Icon(Icons.Default.AccessTime, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تغيير الوقت")
                        }
                    }
                }
            }

            // 3. Appearance & Biometric Security
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("المظهر والخصوصية", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DarkMode, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("الوضع الليلي (Dark Mode)")
                        }
                        Switch(
                            checked = settings.darkMode,
                            onCheckedChange = { viewModel.toggleDarkMode(it) }
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("قفل التطبيق ببصمة الإصبع")
                        }
                        Switch(
                            checked = settings.biometricEnabled,
                            onCheckedChange = { viewModel.toggleBiometric(it) }
                        )
                    }
                }
            }

            // 4. Encrypted Backup & Restore
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("النسخ الاحتياطي المشفر (AES-256)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "احفظ نسخة مشفرة بكلمة مرور على ذاكرة الهاتف أو Google Drive لحماية بيانات الموكلين.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showBackupPasswordDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تصدير نسخة")
                        }
                        OutlinedButton(
                            onClick = { showBackupPasswordDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("استعادة نسخة")
                        }
                    }
                }
            }
        }
    }

    showBackupPasswordDialog?.let { isExport ->
        AlertDialog(
            onDismissRequest = { showBackupPasswordDialog = null },
            title = { Text(if (isExport) "تعيين كلمة مرور التشفير" else "أدخل كلمة مرور فك التشفير") },
            text = {
                OutlinedTextField(
                    value = backupPassword,
                    onValueChange = { backupPassword = it },
                    label = { Text("كلمة المرور السرية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    showBackupPasswordDialog = null
                    if (isExport) {
                        exportLauncher.launch("LawFirm_Backup_${System.currentTimeMillis()}.enc")
                    } else {
                        importLauncher.launch(arrayOf("*/*"))
                    }
                }) { Text("متابعة") }
            },
            dismissButton = {
                TextButton(onClick = { showBackupPasswordDialog = null }) { Text("إلغاء") }
            }
        )
    }
}
