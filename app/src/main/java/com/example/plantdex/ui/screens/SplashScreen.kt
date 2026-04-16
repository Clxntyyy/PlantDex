package com.example.plantdex.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.plantdex.navigation.Screen
import com.example.plantdex.ui.theme.ForestGreen
import com.example.plantdex.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var startAnimation by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.5f,
        animationSpec = tween(
            durationMillis = 600,
            easing = BackEaseOut
        )
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            delayMillis = 300
        )
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2000)
        
        val user = authViewModel.currentUser
        if (user != null) {
            val isAdmin = user.email == "admin@plantdex.com"
            if (isAdmin) {
                navController.navigate(Screen.AdminDashboard.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            } else {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            }
        } else {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForestGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(100.dp)
                    .scale(scale)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "PlantDex",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontSize = 40.sp
                ),
                modifier = Modifier.alpha(alpha)
            )
            Text(
                text = "MEDICINAL PLANT IDENTIFIER",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White.copy(alpha = 0.7f),
                    letterSpacing = 2.sp
                ),
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}

private val BackEaseOut = CubicBezierEasing(0.175f, 0.885f, 0.32f, 1.275f)
