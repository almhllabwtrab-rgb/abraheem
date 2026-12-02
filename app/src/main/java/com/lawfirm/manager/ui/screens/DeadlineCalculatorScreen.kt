package com.lawfirm.manager.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineCalculatorScreen() {
    val context = LocalContext.current
    val cal = remember { Calendar.getInstance() }
    var judgmentDateMillis by remember { mutableLongStateOf(cal.timeInMillis) }
    var selectedDays by remember { mutableIntStateOf(30) }

    val options = listOf(
        10 to "اعتراض مستعجل (10 أيام)",
        15 to "طعن / معارضة (15 يوماً)",
        30 to "استئناف حكم (30 يوماً)",
        60 to "نقض / تمييز (60 يوماً)"
    )

    val deadlineMillis = remember(judgmentDateMillis, selectedDays) {
        Calendar.getInstance().apply {
            timeInMillis = judgmentDateMillis
            add(Calendar.DAY_OF_YEAR, selectedDays)
            // Adjust if Friday (day 6) -> move to next business day
            if (get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
                add(Calendar.DAY_OF_YEAR, 2)
            }
        }.timeInMillis
    }

    val formatter = SimpleDateFormat("EEEE، dd MMMM yyyy", Locale("ar"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("حاسبة المواعيد والمدد الإجرائية", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1. اختر تاريخ صدور الحكم أو التبليغ:", fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    cal.set(y, m, d)
                                    judgmentDateMillis = cal.timeInMillis
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(formatter.format(Date(judgmentDateMillis)))
                    }

                    Text("2. حدد نوع المدة الإجرائية:", fontWeight = FontWeight.Bold)
                    options.forEach { (days, title) ->
                        FilterChip(
                            selected = selectedDays == days,
                            onClick = { selectedDays = days },
                            label = { Text(title) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = GoldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("آخر موعد قانوني لتقديم الطعن:", color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = formatter.format(Date(deadlineMillis)),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "* يتم مراعاة العطلة الأسبوعية تلقائياً عند احتساب نهاية المدة.",
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
