
package com.example.mobileship.presentation.cities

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import com.example.mobileship.domain.model.CityInfo
import com.example.mobileship.presentation.components.AppBackground
import com.example.mobileship.presentation.components.AppHeader

@Composable
fun CitiesScreen(
    cities: List<CityInfo>,
    onCityClick: (String) -> Unit
) {
    /**
     * Определяем тип устройства по ширине экрана.
     * Для планшета используем увеличенные размеры текста.
     */
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    val titleSize = if (isTablet) 30.sp else 24.sp
    val subtitleSize = if (isTablet) 18.sp else 14.sp

    AppBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            /**
             * Шапка остаётся сверху и не прокручивается
             * вместе со списком городов.
             */
            AppHeader(title = "Города маршрута")

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Золотое кольцо",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = titleSize
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Открывайте города по пути следования теплохода",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = subtitleSize
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                /**
                 * Список занимает оставшееся пространство.
                 * Если города не помещаются на экране,
                 * пользователь может прокручивать список.
                 */
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(
                        items = cities,
                        key = { _, city -> city.id }
                    ) { index, city ->
                        CityRouteItem(
                            number = index + 1,
                            cityName = city.name,
                            yearFoundation = city.yearFoundation,
                            isTablet = isTablet,
                            onClick = {
                                onCityClick(city.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CityRouteItem(
    number: Int,
    cityName: String,
    yearFoundation: Int,
    isTablet: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isTablet) 16.dp else 10.dp,
                    vertical = if (isTablet) 14.dp else 9.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            /**
             * Номер города с описанием для TalkBack.
             */
            Box(
                modifier = Modifier
                    .size(if (isTablet) 48.dp else 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .semantics {
                        contentDescription = "Город номер $number"
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (isTablet) 24.sp else 16.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = if (isTablet) 16.dp else 10.dp)
            ) {
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = if (isTablet) 21.sp else 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Основан в $yearFoundation году",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = if (isTablet) 17.sp else 12.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Text(
                    text = "Подробнее",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (isTablet) 16.sp else 11.sp
                    )
                )
            }
        }
    }
}
