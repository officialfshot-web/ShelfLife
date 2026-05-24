package com.kevin.shelflife.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kevin.shelflife.data.model.PantryItem
import com.kevin.shelflife.ui.theme.DangerRed
import com.kevin.shelflife.ui.theme.FreshGreen
import com.kevin.shelflife.ui.theme.WarningYellow

@Composable
fun PantryCard(
    item: PantryItem,
    onConsume: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val days = item.daysUntilExpiry()
    val statusColor = when {
        days < 0 -> DangerRed
        days <= 3 -> WarningYellow
        else -> FreshGreen
    }

    val alpha by animateFloatAsState(
        targetValue = if (item.isConsumed) 0.5f else 1f,
        label = "cardAlpha"
    )

    val bgColor by animateColorAsState(
        targetValue = if (days < 0) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface,
        label = "cardBg"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(alpha),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = item.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = buildString {
                            append(item.category)
                            append("  \u2022  ")
                            append(item.quantity)
                            append("  \u2022  ")
                            when {
                                days < 0 -> append("Expired ${-days} day${if (days != -1) "s" else ""} ago")
                                days == 0 -> append("Expires today")
                                days == 1 -> append("Expires tomorrow")
                                else -> append("$days days left")
                            }
                        },
                        fontSize = 13.sp,
                        color = if (days <= 3) statusColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row {
                if (!item.isConsumed) {
                    IconButton(onClick = onConsume) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Mark consumed",
                            tint = FreshGreen
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
