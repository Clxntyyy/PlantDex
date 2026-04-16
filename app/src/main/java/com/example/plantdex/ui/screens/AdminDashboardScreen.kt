package com.example.plantdex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.plantdex.data.model.Plant
import com.example.plantdex.ui.theme.ForestGreen
import com.example.plantdex.ui.theme.MintGreen
import com.example.plantdex.viewmodel.AdminViewModel
import com.example.plantdex.viewmodel.AuthViewModel
import com.example.plantdex.ui.theme.ThemeState
import com.example.plantdex.ui.components.PlantDexSnackbar
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import com.example.plantdex.ui.theme.LightGreenAccent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.plantdex.R
import android.content.Context
import java.util.Locale
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import com.example.plantdex.navigation.Screen
import android.os.Build

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    viewModel: AdminViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val plants by viewModel.plants.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDarkTheme by ThemeState.isDarkTheme.collectAsState()
    val context = LocalContext.current
    
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedPlant by remember { mutableStateOf<Plant?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { 
            SnackbarHost(snackbarHostState) { data ->
                PlantDexSnackbar(data)
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { 
                    selectedPlant = null
                    showAddDialog = true 
                },
                containerColor = ForestGreen,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.new_plant)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Greeting Card (Admin Version)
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
                        text = stringResource(R.string.admin_dashboard),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                    Text(
                        text = stringResource(R.string.manage_database),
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

            // Database Statistics
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(100.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = LightGreenAccent.copy(alpha = 0.3f)),
                border = androidx.compose.foundation.BorderStroke(2.dp, MintGreen.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MintGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.plants_registered, plants.size),
                            style = MaterialTheme.typography.titleMedium.copy(color = ForestGreen)
                        )
                        Text(
                            text = stringResource(R.string.database_synced),
                            style = MaterialTheme.typography.bodySmall.copy(color = ForestGreen.copy(alpha = 0.7f))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Plant List
            Text(
                text = stringResource(R.string.plant_registry),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.weight(1f)) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = ForestGreen
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(plants) { plant ->
                            PlantAdminItem(
                                plant = plant,
                                onEdit = {
                                    selectedPlant = plant
                                    showAddDialog = true
                                },
                                onDelete = { 
                                    selectedPlant = plant
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            PlantEditDialog(
                plant = selectedPlant,
                onDismiss = { showAddDialog = false },
                onSave = { 
                    viewModel.savePlant(it)
                    showAddDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (selectedPlant == null) context.getString(R.string.plant_added) 
                            else context.getString(R.string.plant_updated)
                        )
                    }
                }
            )
        }

        if (showDeleteDialog && selectedPlant != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text(stringResource(R.string.delete_plant_title)) },
                text = { 
                    Text(stringResource(R.string.delete_plant_confirmation, selectedPlant?.name ?: "")) 
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedPlant?.let { plant ->
                                viewModel.deletePlant(plant.id)
                                scope.launch {
                                    snackbarHostState.showSnackbar(context.getString(R.string.plant_deleted, plant.name))
                                }
                            }
                            showDeleteDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(R.string.delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text(stringResource(R.string.cancel), color = ForestGreen)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}

@Composable
fun PlantAdminItem(plant: Plant, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = plant.imageUrl,
                contentDescription = plant.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plant.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ForestGreen)
                )
                Text(
                    text = plant.scientificName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit), tint = ForestGreen)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun PlantEditDialog(plant: Plant?, onDismiss: () -> Unit, onSave: (Plant) -> Unit) {
    var name by remember { mutableStateOf(plant?.name ?: "") }
    var scientificName by remember { mutableStateOf(plant?.scientificName ?: "") }
    var description by remember { mutableStateOf(plant?.description ?: "") }
    var medicalUses by remember { mutableStateOf(plant?.medicalUses ?: "") }
    var usageInstructions by remember { mutableStateOf(plant?.usageInstructions ?: "") }
    var imageUrl by remember { mutableStateOf(plant?.imageUrl ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                if (plant == null) stringResource(R.string.add_new_species) else stringResource(R.string.edit_species_details),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            ) 
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text(stringResource(R.string.plant_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = scientificName, 
                    onValueChange = { scientificName = it }, 
                    label = { Text(stringResource(R.string.scientific_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = imageUrl, 
                    onValueChange = { imageUrl = it }, 
                    label = { Text(stringResource(R.string.image_url)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = description, 
                    onValueChange = { description = it }, 
                    label = { Text(stringResource(R.string.description)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = medicalUses, 
                    onValueChange = { medicalUses = it }, 
                    label = { Text(stringResource(R.string.medical_uses)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = usageInstructions, 
                    onValueChange = { usageInstructions = it }, 
                    label = { Text(stringResource(R.string.usage_instructions)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Plant(
                            id = plant?.id ?: "",
                            name = name,
                            scientificName = scientificName,
                            description = description,
                            medicalUses = medicalUses,
                            usageInstructions = usageInstructions,
                            imageUrl = imageUrl
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { 
                Text(stringResource(R.string.cancel), color = ForestGreen)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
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