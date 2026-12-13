package project.smartdietplanner.s3619123charitha

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import project.smartdietplanner.s3619123charitha.db.DietDao
import project.smartdietplanner.s3619123charitha.db.DietDatabase
import project.smartdietplanner.s3619123charitha.db.WaterLogEntity
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WaterScreenPreview() {
    val context = LocalContext.current
    val dao = remember(context) {
        DietDatabase.getInstance(context).dietDao()
    }

    WaterScreen(
        water = 1500,
        target = 2500,
        setWater = {},
        setTarget = {},
        dao = dao,
        onBack = {}
    )
}



@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WaterScreen(
    water: Int,
    target: Int,
    setWater: (Int) -> Unit,
    setTarget: (Int) -> Unit,
    dao: DietDao,
    onBack: () -> Unit
) {
    val today = remember { LocalDate.now().toString() }
    val scope = rememberCoroutineScope()

    var loadedFromRoom by remember { mutableStateOf(false) }
    var targetText by remember(target) {
        mutableStateOf(target.toString())
    }
    var customAmount by remember { mutableStateOf("") }

    // Load today's saved intake and target from Room.
    LaunchedEffect(dao, today) {
        val savedLog = withContext(Dispatchers.IO) {
            dao.getWaterLog(today)
        }

        if (savedLog != null) {
            setWater(savedLog.consumedMl)
            setTarget(savedLog.targetMl)
        }

        loadedFromRoom = true
    }

    // Save whenever the intake or target changes after the initial load.
    LaunchedEffect(loadedFromRoom, water, target) {
        if (loadedFromRoom && target > 0) {
            withContext(Dispatchers.IO) {
                dao.saveWaterLog(
                    WaterLogEntity(
                        date = today,
                        consumedMl = water,
                        targetMl = target
                    )
                )
            }
        }
    }

    val progress = (water.toFloat() / target.coerceAtLeast(1))
        .coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                    text = "Water Tracker",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DietText
                )
                Text(
                    text = "Track your daily hydration",
                    color = GrayText
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(170.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxSize(),
                        color = DietGreen,
                        trackColor = LightGreen,
                        strokeWidth = 12.dp
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = DietGreen,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "$water",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietText
                        )
                        Text("ml today", color = GrayText)
                    }
                }

                Text(
                    text = "${(progress * 100).toInt()}% of your daily target",
                    fontWeight = FontWeight.SemiBold,
                    color = DietGreen
                )

                Text(
                    text = "${(target - water).coerceAtLeast(0)} ml to go",
                    color = GrayText
                )
            }
        }

        Text(
            text = "Quick add",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DietText
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(150, 250, 500).forEach { amount ->
                OutlinedButton(
                    onClick = { setWater(water + amount) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+${amount}ml")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = customAmount,
                onValueChange = {
                    customAmount = it.filter(Char::isDigit)
                },
                modifier = Modifier.weight(1f),
                label = { Text("Custom amount (ml)") },
                singleLine = true
            )

            Button(
                onClick = {
                    val amount = customAmount.toIntOrNull()
                    if (amount != null && amount > 0) {
                        setWater(water + amount)
                        customAmount = ""
                    }
                },
                modifier = Modifier.align(Alignment.CenterVertically),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DietGreen
                )
            ) {
                Text("Add")
            }
        }

        OutlinedButton(
            onClick = { setWater((water - 250).coerceAtLeast(0)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Undo 250 ml")
        }

        HorizontalDivider()

        Text(
            text = "Daily target",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DietText
        )

        OutlinedTextField(
            value = targetText,
            onValueChange = { input ->
                targetText = input.filter(Char::isDigit)
                targetText.toIntOrNull()
                    ?.takeIf { it > 0 }
                    ?.let(setTarget)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Water target (ml)") },
            singleLine = true
        )
    }
}