package project.smartdietplanner.s3619123charitha

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate


@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(
        name = "Tejaswi",
        target = 2000,
        consumed = 1250,
        meals = emptyList(),
        water = 1500,
        waterTarget = 2500,
        onNavigate = {},
        onAdd = {}
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DashboardScreen(
    name: String,
    target: Int,
    consumed: Int,
    meals: List<FoodEntry>,
    water: Int,
    waterTarget: Int,
    onNavigate: (String) -> Unit,
    onAdd: () -> Unit
) {
    val calorieProgress =
        (consumed.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

    val remaining = (target - consumed).coerceAtLeast(0)
    val today = LocalDate.now().toString()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DietBackground)
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Good day, $name 👋",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    )
                    Text(
                        LocalDate.now().format(
                            java.time.format.DateTimeFormatter.ofPattern("EEEE, MMM d")
                        ),
                        color = GrayText
                    )
                }

                IconButton(
                    onClick = { onNavigate("profile") }
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = "Open profile",
                        tint = DietGreen,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = DietGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier.size(118.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { calorieProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 10.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$consumed",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text("kcal eaten", fontSize = 11.sp, color = Color.White)
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Daily calorie goal",
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            "$target kcal",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "$remaining kcal remaining",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(
                            onClick = { onNavigate("progress") },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                "View progress  →",
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Today's meals",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = DietText
                )
                TextButton(onClick = { onNavigate("plan") }) {
                    Text("Meal plan", color = DietGreen)
                }
            }
        }

        items(listOf("Breakfast", "Lunch", "Dinner")) { meal ->
            val mealEntries = meals.filter {
                it.date == today && it.meal == meal
            }
            val mealCalories = mealEntries.sumOf { it.food.kcal }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = LightGreen,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = DietGreen
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(
                            meal,
                            fontWeight = FontWeight.Bold,
                            color = DietText
                        )
                        Text(
                            if (mealEntries.isEmpty()) {
                                "Nothing logged yet"
                            } else {
                                mealEntries.joinToString { it.food.name }
                            },
                            color = GrayText,
                            fontSize = 12.sp,
                            maxLines = 2
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "$mealCalories kcal",
                            color = DietGreen,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                        TextButton(
                            onClick = { onNavigate("food/$meal") },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                if (mealEntries.isEmpty()) "Add" else "Edit",
                                color = DietGreen
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Quick actions",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardQuickAction(
                    title = "Log food",
                    icon = Icons.Default.Add,
                    modifier = Modifier.weight(1f),
                    onClick = onAdd
                )
                DashboardQuickAction(
                    title = "Water",
                    icon = Icons.Default.WaterDrop,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("water") }
                )
                DashboardQuickAction(
                    title = "BMI",
                    icon = Icons.Default.MonitorWeight,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("bmi") }
                )
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate("water") },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Water intake",
                            fontWeight = FontWeight.Bold,
                            color = DietText
                        )
                        Text(
                            "$water / $waterTarget ml",
                            color = DietGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LinearProgressIndicator(
                        progress = {
                            (water.toFloat() / waterTarget.coerceAtLeast(1))
                                .coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = DietGreen,
                        trackColor = LightGreen
                    )

                    Text(
                        "${(waterTarget - water).coerceAtLeast(0)} ml to reach your target",
                        color = GrayText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate("bmi") },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LightGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Check your BMI",
                            fontWeight = FontWeight.Bold,
                            color = DietText
                        )
                        Text(
                            "Review your BMI and general health tips",
                            color = GrayText,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        Icons.Default.MonitorWeight,
                        contentDescription = null,
                        tint = DietGreen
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
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Today's healthy habit",
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    )
                    Text(
                        "Build balanced meals with vegetables, whole grains, and a protein source.",
                        color = GrayText
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DashboardQuickAction(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = DietGreen
            )
            Text(
                title,
                color = DietText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}