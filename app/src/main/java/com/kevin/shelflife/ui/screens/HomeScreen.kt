package com.kevin.shelflife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kevin.shelflife.Screen
import com.kevin.shelflife.data.model.PantryItem
import com.kevin.shelflife.ui.components.PantryCard
import com.kevin.shelflife.ui.components.StatCard
import com.kevin.shelflife.ui.theme.AccentOrange
import com.kevin.shelflife.ui.theme.DangerRed
import com.kevin.shelflife.ui.theme.FreshGreen
import com.kevin.shelflife.ui.theme.InfoBlue
import com.kevin.shelflife.ui.theme.PrimaryGreen
import com.kevin.shelflife.ui.viewmodel.PantryViewModel
import com.kevin.shelflife.ui.viewmodel.RecipeViewModel

@Composable
fun HomeScreen(
    pantryViewModel: PantryViewModel,
    recipeViewModel: RecipeViewModel,
    onNavigate: (String) -> Unit
) {
    val items by pantryViewModel.activeItems.collectAsState()
    val wasteCount by pantryViewModel.wasteCount.collectAsState()
    val totalWaste by pantryViewModel.totalWasteValue.collectAsState()

    val expiringItems = items.filter { it.daysUntilExpiry() <= 3 }
    val expiredItems = items.filter { it.daysUntilExpiry() < 0 }
    val freshItems = items.filter { it.daysUntilExpiry() > 3 }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(Screen.Scanner.route) },
                containerColor = PrimaryGreen
            ) {
                Icon(Icons.Default.Add, contentDescription = "Scan", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                GreetingHeader(
                    itemCount = items.size,
                    wasteCount = wasteCount,
                    totalWaste = totalWaste ?: 0.0
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Fresh",
                        value = freshItems.size.toString(),
                        icon = Icons.Default.Kitchen,
                        iconBg = FreshGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Expiring",
                        value = expiringItems.size.toString(),
                        icon = Icons.Default.Warning,
                        iconBg = AccentOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                QuickActionsCard(onNavigate)
            }

            if (expiringItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Expiring Soon",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(expiringItems.take(5)) { item ->
                    PantryCard(
                        item = item,
                        onConsume = { pantryViewModel.markAsConsumed(item) },
                        onDelete = { pantryViewModel.deleteItem(item) }
                    )
                }
            }

            if (freshItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Recently Added",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(freshItems.take(3)) { item ->
                    PantryCard(
                        item = item,
                        onConsume = { pantryViewModel.markAsConsumed(item) },
                        onDelete = { pantryViewModel.deleteItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun GreetingHeader(
    itemCount: Int,
    wasteCount: Int,
    totalWaste: Double
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "Welcome Back!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "You have $itemCount active items in your pantry.",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
        if (wasteCount > 0) {
            Text(
                text = "Total waste this month: $$totalWaste",
                fontSize = 14.sp,
                color = DangerRed,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun QuickActionsCard(onNavigate: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Quick Actions",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickActionButton(
                    icon = Icons.Default.CameraAlt,
                    label = "Scan",
                    bgColor = PrimaryGreen,
                    onClick = { onNavigate(Screen.Scanner.route) }
                )
                QuickActionButton(
                    icon = Icons.Default.Fastfood,
                    label = "Recipes",
                    bgColor = AccentOrange,
                    onClick = { onNavigate(Screen.Recipes.route) }
                )
                QuickActionButton(
                    icon = Icons.Default.Kitchen,
                    label = "Pantry",
                    bgColor = InfoBlue,
                    onClick = { onNavigate(Screen.Pantry.route) }
                )
            }
        }
    }
}

@Composable
fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(bgColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = bgColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
