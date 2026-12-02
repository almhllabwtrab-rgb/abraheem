package com.lawfirm.manager.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.ui.theme.NavyPrimary
import com.lawfirm.manager.ui.viewmodel.MainViewModel
import com.lawfirm.manager.util.BiometricHelper
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: MainViewModel,
    onNavigateToDashboard: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    var authRequired by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val scaleAnim = remember { Animatable(0.7f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        alphaAnim.animateTo(1f, animationSpec = tween(700))
        delay(900)
        if (settings.biometricEnabled && context is FragmentActivity && BiometricHelper.canAuthenticate(context)) {
            authRequired = true
            BiometricHelper.authenticate(
                activity = context,
                onSuccess = { onNavigateToDashboard() },
                onError = { authError = it }
            )
        } else {
            onNavigateToDashboard()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDark, NavyPrimary))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(GoldAccent.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Balance,
                    contentDescription = "ميزان العدالة",
                    tint = GoldAccent,
                    modifier = Modifier.size(62.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = settings.officeName,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "نظام إدارة مكاتب المحاماة والقضايا",
                color = GoldAccent,
                fontSize = 14.sp
            )

            if (authRequired) {
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        if (context is FragmentActivity) {
                            BiometricHelper.authenticate(
                                activity = context,
                                onSuccess = { onNavigateToDashboard() },
                                onError = { authError = it }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyDark)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("فتح القفل بالبصمة", fontWeight = FontWeight.Bold)
                }
                authError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp)
                }
            }
        }
    }
}
