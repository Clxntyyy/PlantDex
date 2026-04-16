package com.example.plantdex.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.plantdex.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.plantdex.data.model.Plant
import com.example.plantdex.ui.components.PlantDexSnackbar
import com.example.plantdex.ui.components.SectionHeader
import com.example.plantdex.ui.theme.ForestGreen
import com.example.plantdex.ui.theme.MintGreen
import com.example.plantdex.viewmodel.PlantDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    navController: NavController,
    plantName: String?,
    viewModel: PlantDetailViewModel = hiltViewModel()
) {
    val plant by viewModel.plant.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(plantName) {
        if (plantName != null) {
            viewModel.fetchPlantDetails(plantName)
        }
    }

    Scaffold(
        snackbarHost = { 
            SnackbarHost(snackbarHostState) { data ->
                PlantDexSnackbar(data)
            }
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.surface)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ForestGreen)
                }
            } else if (plant != null) {
                val currentPlant = plant!!
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    // Hero Image Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp)
                    ) {
                        if (!currentPlant.imageUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = currentPlant.imageUrl,
                                contentDescription = currentPlant.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MintGreen.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.ImageNotSupported,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = ForestGreen.copy(alpha = 0.5f)
                                )
                            }
                        }

                        // Gradient Overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.4f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.6f)
                                        )
                                    )
                                )
                        )

                        // Plant Header Info on Image
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(24.dp)
                        ) {
                            Text(
                                text = currentPlant.name,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            if (!currentPlant.scientificName.isNullOrEmpty()) {
                                Text(
                                    text = currentPlant.scientificName!!,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontStyle = FontStyle.Italic
                                    )
                                )
                            }
                        }
                    }

                    // Content Section
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-24).dp),
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .padding(top = 8.dp)
                        ) {
                            // Quick Info / Badges
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (currentPlant.scientificName != null) {
                                    FilterChip(
                                        selected = true,
                                        onClick = {},
                                        label = { Text(stringResource(R.string.botanical)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MintGreen.copy(alpha = 0.2f),
                                            selectedLabelColor = ForestGreen
                                        ),
                                        border = null
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Description
                            SectionHeader(title = stringResource(R.string.about_plant), icon = Icons.Default.Info)
                            Text(
                                text = currentPlant.description,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )

                            if (!currentPlant.medicalUses.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(24.dp))
                                SectionHeader(title = stringResource(R.string.medicinal_benefits), icon = Icons.Default.MedicalServices)
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = ForestGreen.copy(alpha = 0.05f)
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = currentPlant.medicalUses!!,
                                        modifier = Modifier.padding(16.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 20.sp
                                    )
                                }
                            }

                            if (!currentPlant.usageInstructions.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(24.dp))
                                SectionHeader(title = stringResource(R.string.usage_instructions), icon = Icons.Default.MenuBook)
                                Text(
                                    text = currentPlant.usageInstructions!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp
                                )
                            }
                            
                            // Bottom spacer for scrolling
                            Spacer(modifier = Modifier.height(100.dp))
                        }
                    }
                }

                // Floating Top Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    IconButton(
                        onClick = { 
                            val message = if (!isFavorite) {
                                context.getString(R.string.added_to_garden, currentPlant.name)
                            } else {
                                context.getString(R.string.removed_from_garden, currentPlant.name)
                            }
                            viewModel.toggleFavorite() 
                            scope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color.Red else Color.White
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(stringResource(R.string.plant_details_not_found), style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { navController.popBackStack() }, modifier = Modifier.padding(top = 16.dp)) {
                            Text(stringResource(R.string.go_back))
                        }
                    }
                }
            }
        }
    }
}