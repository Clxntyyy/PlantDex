package com.example.plantdex.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.plantdex.navigation.Screen
import com.example.plantdex.ui.components.PlantCard
import com.example.plantdex.ui.components.PlantDexSnackbar
import com.example.plantdex.ui.components.SectionHeader
import com.example.plantdex.ui.theme.ForestGreen
import com.example.plantdex.ui.theme.LightGreenAccent
import com.example.plantdex.ui.theme.MintGreen
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import com.example.plantdex.ui.theme.ThemeState
import com.example.plantdex.viewmodel.AuthViewModel
import com.example.plantdex.viewmodel.LibraryViewModel
import java.util.Locale
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.plantdex.R
import android.os.Build

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    libraryViewModel: LibraryViewModel = hiltViewModel()
) {
    val library by libraryViewModel.library.collectAsState()
    val favorites by libraryViewModel.favorites.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDarkTheme by ThemeState.isDarkTheme.collectAsState()
    val context = LocalContext.current
    
    var showMenu by remember { mutableStateOf(false) }
    
    // Pulse animation for scan button
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Scaffold(
        snackbarHost = { 
            SnackbarHost(snackbarHostState) { data ->
                PlantDexSnackbar(data)
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.home)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ForestGreen,
                            selectedTextColor = ForestGreen,
                            indicatorColor = LightGreenAccent
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(Screen.Library.route) },
                        icon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        label = { Text(stringResource(R.string.library)) }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(Screen.Favorites.route) },
                        icon = { Icon(Icons.Outlined.FavoriteBorder, contentDescription = null) },
                        label = { Text(stringResource(R.string.favorites)) }
                    )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Greeting Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ForestGreen, MintGreen)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    Text(
                        text = stringResource(R.string.good_morning),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                    Text(
                        text = stringResource(R.string.discover_healing_power),
                        style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.8f))
                    )
                }
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    IconButton(
                        onClick = { showMenu = !showMenu }
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        if (authViewModel.currentUser?.email == "admin@plantdex.com") {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.admin_dashboard)) },
                                leadingIcon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    navController.navigate(Screen.AdminDashboard.route)
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.logout)) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                authViewModel.logout()
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(if (isDarkTheme) R.string.light_mode else R.string.dark_mode)) },
                            leadingIcon = { 
                                Icon(
                                    if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode, 
                                    contentDescription = null
                                ) 
                            },
                            onClick = {
                                showMenu = false
                                ThemeState.toggleTheme()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.change_language)) },
                            leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                // Toggle between English and Tagalog as an example
                                val currentLang = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    context.resources.configuration.locales[0].language
                                } else {
                                    @Suppress("DEPRECATION")
                                    context.resources.configuration.locale.language
                                }
                                val newLang = if (currentLang == "en") "tl" else "en"
                                setLocale(context, newLang)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Scan Button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(120.dp)
                    .scale(pulseScale)
                    .clickable { navController.navigate(Screen.Scan.route) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = LightGreenAccent.copy(alpha = 0.3f)),
                border = androidx.compose.foundation.BorderStroke(2.dp, MintGreen.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MintGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.tap_to_scan),
                            style = MaterialTheme.typography.titleMedium.copy(color = ForestGreen)
                        )
                        Text(
                            text = stringResource(R.string.point_camera),
                            style = MaterialTheme.typography.bodySmall.copy(color = ForestGreen.copy(alpha = 0.7f))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Recently Viewed
            Text(
                text = stringResource(R.string.recently_viewed),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (library.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.no_history), color = Color.Gray)
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(library.take(5)) { plant ->
                        PlantCard(
                            plant = plant,
                            modifier = Modifier.width(160.dp),
                            onClick = {
                                navController.navigate(Screen.PlantDetail.createRoute(plant.name))
                            },
                            onFavoriteClick = { 
                                val isFav = favorites.contains(plant.name)
                                val message = if (!isFav) {
                                    context.getString(R.string.added_to_garden, plant.name)
                                } else {
                                    context.getString(R.string.removed_from_garden, plant.name)
                                }
                                libraryViewModel.toggleFavorite(plant)
                                scope.launch {
                                    snackbarHostState.showSnackbar(message)
                                }
                            },
                            isFavorite = favorites.contains(plant.name)
                        )
                    }
                }
            }
        }
    }
}

private fun setLocale(context: Context, languageCode: String) {
    val locale = Locale(languageCode)
    Locale.setDefault(locale)
    val config = context.resources.configuration
    config.setLocale(locale)
    context.createConfigurationContext(config)
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
    
    // Restart activity to apply language changes
    (context as? android.app.Activity)?.recreate()
}
