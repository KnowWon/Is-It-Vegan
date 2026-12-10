package com.bluntsolutions.isitvegan.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bluntsolutions.isitvegan.data.Product
import com.bluntsolutions.isitvegan.viewmodel.VeganStatus
import com.bluntsolutions.isitvegan.viewmodel.determineVeganStatus

data class StatusDisplayInfo(
    val badgeColor: Color,
    val containerColor: Color,
    val statusText: String,
    val statusIcon: ImageVector,
    val explanatoryNote: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    barcode: String,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val veganStatus = determineVeganStatus(product.ingredientsAnalysisTags, product.ingredientsText)
    val isMaybeVeganOfficial = product.ingredientsAnalysisTags?.contains("en:maybe-vegan") == true

    val statusInfo = when (veganStatus) {
        VeganStatus.VEGAN -> StatusDisplayInfo(
            badgeColor = Color(0xFF2E7D32),
            containerColor = Color(0xFFE8F5E9),
            statusText = "VEGAN",
            statusIcon = Icons.Rounded.CheckCircle,
            explanatoryNote = "Official vegan status from Open Food Facts."
        )
        VeganStatus.ALL_INGREDIENTS_LISTED_VEGAN -> StatusDisplayInfo(
            badgeColor = Color(0xFF388E3C),
            containerColor = Color(0xFFE8F5E9),
            statusText = "ALL INGREDIENTS LISTED VEGAN",
            statusIcon = Icons.Rounded.CheckCircle,
            explanatoryNote = if (isMaybeVeganOfficial) {
                "Listed as maybe-vegan by Open Food Facts, but all listed ingredients appear vegan."
            } else {
                "Inferred: No non-vegan or animal-derived ingredients detected in the ingredients list."
            }
        )
        VeganStatus.NOT_VEGAN -> StatusDisplayInfo(
            badgeColor = Color(0xFFC62828),
            containerColor = Color(0xFFFFEBEE),
            statusText = "NOT VEGAN",
            statusIcon = Icons.Rounded.Cancel,
            explanatoryNote = "Official non-vegan status from Open Food Facts."
        )
        VeganStatus.NOT_VEGAN_INFERRED -> StatusDisplayInfo(
            badgeColor = Color(0xFFD32F2F),
            containerColor = Color(0xFFFFEBEE),
            statusText = "NOT VEGAN (Inferred)",
            statusIcon = Icons.Rounded.Cancel,
            explanatoryNote = if (isMaybeVeganOfficial) {
                "Listed as maybe-vegan by Open Food Facts, but non-vegan or animal-derived ingredients were detected in the ingredients list."
            } else {
                "Inferred: Non-vegan or animal-derived ingredients detected in the ingredients list."
            }
        )
        VeganStatus.MAYBE_VEGAN -> StatusDisplayInfo(
            badgeColor = Color(0xFFE65100),
            containerColor = Color(0xFFFFF3E0),
            statusText = "MAYBE VEGAN",
            statusIcon = Icons.Rounded.Warning,
            explanatoryNote = "Uncertain or potential animal-derived ingredients (ingredients list unavailable or inconclusive)."
        )
        VeganStatus.UNKNOWN -> StatusDisplayInfo(
            badgeColor = Color(0xFF616161),
            containerColor = Color(0xFFF5F5F5),
            statusText = "UNKNOWN",
            statusIcon = Icons.Rounded.Help,
            explanatoryNote = "Vegan status and ingredients list are unknown or unavailable."
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Product Image
            if (!product.imageFrontUrl.isNullOrBlank()) {
                Card(
                    modifier = Modifier
                        .size(200.dp)
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    AsyncImage(
                        model = product.imageFrontUrl,
                        contentDescription = product.productName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Product Name
            Text(
                text = product.productName ?: "Unknown Product",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Barcode: $barcode",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Vegan Status Badge Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = statusInfo.containerColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = statusInfo.statusIcon,
                            contentDescription = null,
                            tint = statusInfo.badgeColor,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Vegan Status",
                                style = MaterialTheme.typography.labelMedium,
                                color = statusInfo.badgeColor
                            )
                            Text(
                                text = statusInfo.statusText,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusInfo.badgeColor
                            )
                        }
                    }
                    if (statusInfo.explanatoryNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusInfo.explanatoryNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusInfo.badgeColor.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Scores Row (Nutri-score & NOVA)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!product.nutriscoreGrade.isNullOrBlank()) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Nutri-Score",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = product.nutriscoreGrade.uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (product.novaGroup != null) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "NOVA Group",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${product.novaGroup}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Ingredients Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Ingredients",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (!product.ingredientsText.isNullOrBlank()) {
                            product.ingredientsText
                        } else {
                            "Ingredients list not available for this product."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Crowdsourcing Data Disclaimer
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Products are looked up on the Open Food Facts database (world.openfoodfacts.org). Listings may not be accurate or complete. Always double-check ingredient labels on the physical product packaging if unsure.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Scan Another Product")
            }
        }
    }
}
