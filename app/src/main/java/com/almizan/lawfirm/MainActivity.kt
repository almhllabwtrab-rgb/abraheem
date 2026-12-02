package com.almizan.lawfirm

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.almizan.lawfirm.ui.screens.*
import com.almizan.lawfirm.ui.theme.AlMizanLawFirmTheme
import com.almizan.lawfirm.ui.theme.MutedGold
import com.almizan.lawfirm.ui.theme.NavyDark
import com.almizan.lawfirm.ui.viewmodel.LawFirmViewModel
import com.almizan.lawfirm.util.BiometricAuthHelper
import androidx.activity.compose.setContent

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // إجبار اتجاه الواجهة بالكامل من اليمين إلى اليسار (RTL)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlMizanLawFirmTheme {
                    var isAuthenticated by remember { mutableStateOf(false) }
                    var splashCompleted by remember { mutableStateOf(false) }

                    // طلب إذن الإشعارات في أندرويد 13+
                    val permissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { }

                    LaunchedEffect(Unit) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

                    if (!splashCompleted) {
                        SplashScreen(onFinished = {
                            splashCompleted = true
                            BiometricAuthHelper.authenticate(
                                activity = this@MainActivity,
                                onSuccess = { isAuthenticated = true },
                                onError = { }
                            )
                        })
                    } else if (!isAuthenticated) {
                        // شاشة قفل الخصوصية ببصمة الإصبع
                        Surface(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = MutedGold,
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "ملفات مكتب المحاماة محمية",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = {
                                        BiometricAuthHelper.authenticate(
                                            activity = this@MainActivity,
                                            onSuccess = { isAuthenticated = true },
                                            onError = { }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MutedGold,
                                        contentColor = NavyDark
                                    )
                                ) {
                                    Text("فتح القفل بالبصمة")
                                }
                            }
                        }
                    } else {
                        LawFirmAppNavigation()
                    }
                }
            }
        }
    }
}

@Composable
fun LawFirmAppNavigation() {
    val navController = rememberNavController()
    val viewModel: LawFirmViewModel = viewModel()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToCases = { navController.navigate("cases_list") },
                onNavigateToCaseDetails = { caseId -> navController.navigate("case_details/$caseId") },
                onNavigateToAddCase = { navController.navigate("add_case") },
                onNavigateToCalculator = { navController.navigate("calculator") }
            )
        }
        composable("cases_list") {
            CasesListScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSelectCase = { caseId -> navController.navigate("case_details/$caseId") },
                onAddCase = { navController.navigate("add_case") }
            )
        }
        composable("add_case") {
            AddEditCaseScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = { savedId ->
                    navController.popBackStack()
                    navController.navigate("case_details/$savedId")
                }
            )
        }
        composable(
            route = "case_details/{caseId}",
            arguments = listOf(navArgument("caseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
            CaseDetailsScreen(
                caseId = caseId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("calculator") {
            LegalCalculatorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
