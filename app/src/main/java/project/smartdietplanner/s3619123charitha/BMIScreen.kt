package project.smartdietplanner.s3619123charitha

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BmiScreenPreview() {
    BmiScreen(
        height = "175",
        weight = "70",
        setHeight = {},
        setWeight = {},
        onBack = {}
    )
}

@Composable
fun BmiScreen(
    height: String,
    weight: String,
    setHeight: (String) -> Unit,
    setWeight: (String) -> Unit,
    onBack: () -> Unit
) {
    var h by remember(height) { mutableStateOf(height) }
    var w by remember(weight) { mutableStateOf(weight) }

    val heightMetres = h.toFloatOrNull()?.div(100f) ?: 0f
    val weightKg = w.toFloatOrNull() ?: 0f
    val bmi = if (heightMetres > 0f && weightKg > 0f) {
        weightKg / (heightMetres * heightMetres)
    } else {
        0f
    }

    val category = when {
        bmi <= 0f -> "Enter valid measurements"
        bmi < 18.5f -> "Below typical adult range"
        bmi < 25f -> "Typical adult range"
        bmi < 30f -> "Above typical adult range"
        else -> "Higher adult BMI range"
    }

    val categoryColor = when {
        bmi <= 0f -> GrayText
        bmi < 18.5f -> Color(0xFF5487C7)
        bmi < 25f -> DietGreen
        bmi < 30f -> Color(0xFFE39A39)
        else -> Color(0xFFD56767)
    }

    val tip = when {
        bmi <= 0f ->
            "Enter your height and weight to calculate your BMI."
        bmi < 18.5f ->
            "If your weight has changed unexpectedly or you are concerned, consider discussing it with a healthcare professional."
        bmi < 25f ->
            "Keep building routines that support your wellbeing, such as balanced meals, enjoyable movement, and regular sleep."
        else ->
            "BMI is only one screening measure. If you want help with your weight or health, a healthcare professional can help you choose a suitable approach."
    }

    val scaleProgress = if (bmi > 0f) {
        ((bmi - 15f) / 25f).coerceIn(0f, 1f)
    } else {
        0f
    }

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
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to dashboard"
                    )
                }

                Column {
                    Text(
                        "BMI Calculator",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    )
                    Text("A general adult screening measure", color = GrayText)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Your BMI", color = GrayText)
                            Text(
                                if (bmi > 0f) "%.1f".format(bmi) else "—",
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold,
                                color = DietText
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = categoryColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 9.dp
                                ),
                                color = categoryColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { scaleProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = categoryColor,
                        trackColor = LightGreen
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("15", color = GrayText, fontSize = 11.sp)
                        Text("18.5", color = GrayText, fontSize = 11.sp)
                        Text("25", color = GrayText, fontSize = 11.sp)
                        Text("30+", color = GrayText, fontSize = 11.sp)
                    }

                    Text(
                        "The scale is illustrative. BMI categories are only one part of understanding health.",
                        color = GrayText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Text(
                "Your measurements",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = h,
                    onValueChange = { input ->
                        val cleaned = input.filter { it.isDigit() || it == '.' }
                        h = cleaned
                        setHeight(cleaned)
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Height") },
                    suffix = { Text("cm") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = w,
                    onValueChange = { input ->
                        val cleaned = input.filter { it.isDigit() || it == '.' }
                        w = cleaned
                        setWeight(cleaned)
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Weight") },
                    suffix = { Text("kg") },
                    singleLine = true
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LightGreen)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "A helpful next step",
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    )
                    Text(
                        tip,
                        color = DietText,
                        lineHeight = 21.sp
                    )
                }
            }
        }

        item {
            Text(
                "Everyday habits",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            )
        }

        item {
            BmiTipCard(
                title = "Build balanced meals",
                description = "Include a variety of vegetables and fruit, higher-fibre foods, and a protein source."
            )
        }

        item {
            BmiTipCard(
                title = "Choose movement you enjoy",
                description = "Regular activity can support overall wellbeing. Start at a comfortable level and build gradually."
            )
        }

        item {
            BmiTipCard(
                title = "Look beyond one number",
                description = "BMI does not directly measure body fat and may not suit everyone. Ask a healthcare professional if you need an individual assessment."
            )
        }

        item {
            Text(
                "BMI is intended as a general guide for adults. It is not a diagnosis and may be unsuitable for people under 18, during pregnancy, or for some people with high muscle mass.",
                color = GrayText,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun BmiTipCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                color = DietText
            )
            Text(
                description,
                color = GrayText,
                lineHeight = 19.sp
            )
        }
    }
}