
package com.example.mobileship.presentation.cities

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobileship.domain.model.CityInfo
import com.example.mobileship.presentation.components.AppBackground
import com.example.mobileship.presentation.informationcities.InformationCitiesUiState

@Composable
fun InformationCitiesScreen(
    uiState: InformationCitiesUiState,
    onBackClick: () -> Unit
) {
    AppBackground {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Загрузка...")
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            uiState.city != null -> {
                CityDetailsContent(
                    city = uiState.city,
                    onBackClick = onBackClick
                )
            }
        }
    }
}

@Composable
private fun CityDetailsContent(
    city: CityInfo,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    // Размеры для телефона и планшета
    val imageHeight = if (isTablet) 320.dp else 230.dp
    val backButtonSize = if (isTablet) 52.dp else 40.dp
    val backArrowSize = if (isTablet) 46.sp else 38.sp
    val badgeTextSize = if (isTablet) 15.sp else 11.sp
    val badgeHorizontalPadding = if (isTablet) 16.dp else 12.dp
    val badgeVerticalPadding = if (isTablet) 7.dp else 5.dp

    val locationIconBoxSize = if (isTablet) 60.dp else 48.dp
    val locationIconSize = if (isTablet) 30.dp else 24.dp
    val cityNameSize = if (isTablet) 30.sp else 22.sp
    val foundationYearSize = if (isTablet) 17.sp else 12.sp

    val descriptionSize = if (isTablet) 20.sp else 15.sp
    val descriptionLineHeight = if (isTablet) 30.sp else 22.sp

    val statisticValueSize = if (isTablet) 27.sp else 20.sp
    val statisticLabelSize = if (isTablet) 15.sp else 11.sp

    val horizontalPadding = if (isTablet) 36.dp else 24.dp

    val imageResId = context.resources.getIdentifier(
        city.imageUrl,
        "drawable",
        context.packageName
    )

    val green = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.surface)
    ) {

        // Изображение города
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
        ) {
            if (imageResId != 0) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = city.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Кнопка назад
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(backButtonSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = backArrowSize,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            // Метка Золотого кольца
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = 12.dp,
                        bottom = 10.dp
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(green)
                    .padding(
                        horizontal = badgeHorizontalPadding,
                        vertical = badgeVerticalPadding
                    )
            ) {
                Text(
                    text = "Золотое кольцо России",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = badgeTextSize
                )
            }
        }

        // Название города и год основания
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isTablet) 28.dp else 20.dp,
                    vertical = if (isTablet) 18.dp else 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(if (isTablet) 12.dp else 12.dp)
                    .size(locationIconBoxSize)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = "Точка",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(locationIconSize)
                )
            }

            Spacer(
                modifier = Modifier.width(
                    if (isTablet) 16.dp else 10.dp
                )
            )

            Column {
                Text(
                    text = city.name,
                    fontSize = cityNameSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Основан в ${city.yearFoundation} году",
                    fontSize = foundationYearSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Описание города
        Text(
            text = city.description,
            modifier = Modifier.padding(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 4.dp,
                bottom = if (isTablet) 36.dp else 30.dp
            ),
            fontSize = descriptionSize,
            lineHeight = descriptionLineHeight,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Статистика
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding)
        ) {
            Spacer(
                modifier = Modifier.height(
                    if (isTablet) 16.dp else 10.dp
                )
            )

            HorizontalDivider(
                color = green.copy(alpha = 0.25f),
                thickness = 1.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = if (isTablet) 20.dp else 12.dp,
                        bottom = if (isTablet) 26.dp else 18.dp
                    ),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CityStatistic(
                    value = city.yearFoundation.toString(),
                    label = "Год основания",
                    isTablet = isTablet
                )

                CityStatistic(
                    value = formatPopulation(city.population),
                    label = "Население",
                    isTablet = isTablet
                )
            }
        }
    }
}

@Composable
private fun CityStatistic(
    value: String,
    label: String,
    isTablet: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = if (isTablet) 27.sp else 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(
            modifier = Modifier.height(
                if (isTablet) 5.dp else 3.dp
            )
        )

        Text(
            text = label,
            fontSize = if (isTablet) 15.sp else 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

private fun formatPopulation(population: Int): String {
    return when {
        population >= 1_000_000 ->
            "${population / 1_000_000}M"

        population >= 1_000 ->
            "${population / 1_000}K"

        else -> population.toString()
    }
}
