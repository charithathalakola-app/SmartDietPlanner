package project.smartdietplanner.s3619123charitha

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProgressScreenPreview() {
    ProgressScreen(
        target = 2000,
        consumed = 1250,
        water = 1500,
        waterTarget = 2500,
        entries = emptyList(),
        onBack = {}
    )
}

@Composable
fun ProgressScreen(
    target: Int,
    consumed: Int,
    water: Int,
    waterTarget: Int,
    entries: List<FoodEntry>,
    onBack: () -> Unit
) {
    val days = entries
        .groupBy { it.date }
        .toSortedMap(compareByDescending { it })

    val recentDays = days.entries
        .take(7)
        .reversed()

    val maxCalories = recentDays
        .maxOfOrNull { day -> day.value.sumOf { it.food.kcal } }
        ?.coerceAtLeast(1) ?: 1

    val calorieProgress =
        (consumed.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

    val waterProgress =
        (water.toFloat() / waterTarget.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }

                Column {
                    Text(
                        "Diet Progress",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    )
                    Text("Your nutrition at a glance", color = GrayText)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DietGreen)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Today's calories",
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            "$consumed",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "of $target kcal",
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { calorieProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.28f)
                    )

                    Text(
                        text = if (consumed <= target) {
                            "${target - consumed} kcal remaining"
                        } else {
                            "${consumed - target} kcal over target"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Water",
                    value = "$water ml",
                    note = "of $waterTarget ml",
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Foods logged",
                    value = "${entries.count { it.date == LocalDate.now().toString() }}",
                    note = "today",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Hydration",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    )

                    Text(
                        "${(waterProgress * 100).toInt()}% of your daily water target",
                        color = GrayText
                    )

                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = DietGreen,
                        trackColor = LightGreen
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(
                            "Calories by day",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietText
                        )
                        Text("Based on your food log", color = GrayText)
                    }

                    if (recentDays.isEmpty()) {
                        Text(
                            "Log meals to see your calorie history here.",
                            color = GrayText
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            recentDays.forEach { (date, dayEntries) ->
                                val dayCalories =
                                    dayEntries.sumOf { it.food.kcal }

                                val barHeight =
                                    (dayCalories.toFloat() / maxCalories * 72f)
                                        .coerceAtLeast(5f)

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "$dayCalories",
                                        fontSize = 10.sp,
                                        color = GrayText
                                    )

                                    Box(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .height(barHeight.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(LightGreen)
                                    )

                                    Text(
                                        date.takeLast(2),
                                        fontSize = 11.sp,
                                        color = GrayText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Recent food logs",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            )
        }

        if (days.isEmpty()) {
            item {
                Text(
                    "Your food history will appear here after you log meals.",
                    color = GrayText
                )
            }
        } else {
            days.entries.take(7).forEach { (date, dayEntries) ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    date,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DietText
                                )
                                Text(
                                    "${dayEntries.sumOf { it.food.kcal }} kcal",
                                    fontWeight = FontWeight.Bold,
                                    color = DietGreen
                                )
                            }

                            Text(
                                dayEntries.joinToString { it.food.name },
                                color = GrayText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    note: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, color = GrayText)
            Text(
                value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DietGreen
            )
            Text(note, color = DietText, fontSize = 12.sp)
        }
    }
}