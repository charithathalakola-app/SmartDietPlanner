package project.smartdietplanner.s3619123charitha

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun MealPlanScreenPreview() {
    MealPlanScreen(
        entries = emptyList(),
        onAdd = {},
        onDelete = {}
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MealPlanScreen(
    entries: List<FoodEntry>,
    onAdd: (String) -> Unit,
    onDelete: (Long) -> Unit
) {
    val today = LocalDate.now().toString()
    val todaysEntries = entries.filter { it.date == today }
    val totalCalories = todaysEntries.sumOf { it.food.kcal }

    val mealSections = listOf(
        "Breakfast" to "Start your day",
        "Lunch" to "Midday meal",
        "Dinner" to "Evening meal"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DietBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Meal Plan",
                    fontSize = 25.sp,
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
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DietGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Planned today",
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            "$totalCalories kcal",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Text(
                            "${todaysEntries.size} foods",
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 9.dp
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        mealSections.forEach { (meal, subtitle) ->
            val mealEntries = todaysEntries.filter { it.meal == meal }
            val mealCalories = mealEntries.sumOf { it.food.kcal }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = LightGreen,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Restaurant,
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
                                Text(subtitle, color = GrayText, fontSize = 12.sp)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "$mealCalories kcal",
                                    color = DietGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${mealEntries.size} items",
                                    color = GrayText,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        HorizontalDivider(color = DietBackground)

                        if (mealEntries.isEmpty()) {
                            Text(
                                "Nothing added yet. Add foods to plan this meal.",
                                color = GrayText,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            mealEntries.forEach { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DietBackground)
                                        .padding(start = 12.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(vertical = 10.dp)
                                    ) {
                                        Text(
                                            entry.food.name,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DietText
                                        )
                                        Text(
                                            "${entry.food.serving} · ${entry.food.kcal} kcal",
                                            color = GrayText,
                                            fontSize = 12.sp
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDelete(entry.id) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove ${entry.food.name}",
                                            tint = Color(0xFFC65B5B)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onAdd(meal) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LightGreen,
                                contentColor = DietGreen
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Add food to $meal")
                        }
                    }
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Planning tip",
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    )
                    Text(
                        "Build meals around foods you enjoy, with a mix of vegetables, higher-fibre choices, and protein.",
                        color = GrayText,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
        }
    }
}
