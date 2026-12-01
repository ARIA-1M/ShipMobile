
package com.example.mobileship.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CabinCard(cabinNumber: String) {

    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    val isLargeLayout = isTablet || isLandscape
    val colors = MaterialTheme.colorScheme
    val cardPadding = if (isLargeLayout) 20.dp else 12.dp
    val iconSize = if (isLargeLayout) 60.dp else 44.dp
    val iconCorner = if (isLargeLayout) 18.dp else 14.dp
    val iconTextSpacing = if (isLargeLayout) 18.dp else 12.dp
    val iconImageSize = if (isLargeLayout) 32.dp else 24.dp
    val labelSize = if (isLargeLayout) 16.sp else 12.sp
    val cabinNumberSize = if (isLargeLayout) 34.sp else 28.sp

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {

            /**
             * Иконка каюты.
             */
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .background(
                        color = colors.secondaryContainer,
                        shape = RoundedCornerShape(iconCorner)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bed,
                    contentDescription = "Каюта",
                    tint = colors.primary,
                    modifier = Modifier.size(iconImageSize)
                )
            }

            Spacer(
                modifier = Modifier.width(iconTextSpacing)
            )

            /**
             * Подпись и номер каюты.
             */
            Column {
                Text(
                    text = "Ваша каюта",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = labelSize,
                    color = colors.onSurfaceVariant
                )

                Text(
                    text = cabinNumber,
                    fontSize = cabinNumberSize,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onSurface
                )
            }
        }
    }
}
