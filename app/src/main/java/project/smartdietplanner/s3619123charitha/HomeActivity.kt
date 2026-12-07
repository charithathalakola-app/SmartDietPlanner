package project.smartdietplanner.s3619123charitha


import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import project.smartdietplanner.s3619123charitha.btmnavigation.DietReminderReceiver
import java.time.LocalDate
import java.util.Calendar

private val DietGreen = Color(0xFF31966D)
private val DietBackground = Color(0xFFF5F8F5)
private val LightGreen = Color(0xFFE5F3EA)
private val DietText = Color(0xFF26352D)
private val GrayText = Color(0xFF858D87)

private data class Food(val name: String, val category: String, val kcal: Int, val serving: String)
private data class FoodEntry(
    val food: Food,
    val meal: String,
    val date: String = LocalDate.now().toString()
)

private val foods = listOf(
    Food("Oatmeal", "Breakfast", 150, "1 bowl"), Food("Banana", "Fruit", 105, "1 medium"),
    Food("Greek yogurt", "Dairy", 120, "170 g"), Food("Boiled egg", "Protein", 78, "1 large"),
    Food("Grilled chicken", "Protein", 250, "150 g"), Food("Brown rice", "Grains", 215, "1 cup"),
    Food("Vegetable curry", "Vegetables", 180, "1 cup"), Food("Chapati", "Grains", 120, "1 piece"),
    Food("Apple", "Fruit", 95, "1 medium"), Food("Lentil soup", "Protein", 190, "1 bowl"),
    Food("Mixed salad", "Vegetables", 90, "1 bowl"), Food("Almonds", "Snack", 165, "28 g")
)

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartDietPlannerApp() }
    }
}

@Composable
private fun SmartDietPlannerApp() {
    val nav = rememberNavController()
    var name by remember { mutableStateOf("User") }
    var age by remember { mutableStateOf("25") }
    var gender by remember { mutableStateOf("Female") }
    var heightCm by remember { mutableStateOf("165") }
    var weightKg by remember { mutableStateOf("62") }
    var goal by remember { mutableStateOf("Maintain weight") }
    var calorieTarget by remember { mutableIntStateOf(2000) }
    var waterTarget by remember { mutableIntStateOf(2000) }
    var waterMl by remember { mutableIntStateOf(750) }
    var entries by remember {
        mutableStateOf(
            listOf(
                FoodEntry(foods[0], "Breakfast"), FoodEntry(foods[1], "Breakfast"),
                FoodEntry(foods[5], "Lunch"), FoodEntry(foods[6], "Lunch")
            )
        )
    }
    val todays = entries.filter { it.date == LocalDate.now().toString() }
    val consumed = todays.sumOf { it.food.kcal }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = DietGreen,
            background = DietBackground
        )
    ) {
        Scaffold(
            containerColor = DietBackground,
            bottomBar = { DietBottomBar(nav) }
        ) { inset ->
            NavHost(
                navController = nav,
                startDestination = "home",
                modifier = Modifier.padding(inset)
            ) {
                composable("home") {
                    DashboardScreen(
                        name, calorieTarget, consumed, todays, waterMl, waterTarget,
                        onNavigate = { nav.navigate(it) }, onAdd = { nav.navigate("food") })
                }
                composable("profile") {
                    ProfileScreen(
                        name,
                        { name = it },
                        age,
                        { age = it },
                        gender,
                        { gender = it },
                        heightCm,
                        { heightCm = it },
                        weightKg,
                        { weightKg = it },
                        goal,
                        { goal = it },
                        calorieTarget,
                        { calorieTarget = it },
                        onBmi = { nav.navigate("bmi") },
                        onReminders = { nav.navigate("reminders") })
                }
                composable("bmi") {
                    BmiScreen(
                        heightCm,
                        weightKg,
                        { heightCm = it },
                        { weightKg = it })
                }
                composable("food") {
                    FoodScreen(
                        "Breakfast",
                        entries,
                        onLog = { food, meal -> entries = entries + FoodEntry(food, meal) })
                }
                composable("food/{meal}") { entry ->
                    FoodScreen(
                        entry.arguments?.getString("meal") ?: "Breakfast",
                        entries,
                        onLog = { food, meal -> entries = entries + FoodEntry(food, meal) })
                }
                composable("plan") {
                    MealPlanScreen(
                        todays,
                        onAdd = { meal -> nav.navigate("food/$meal") })
                }
                composable("water") {
                    WaterScreen(
                        waterMl,
                        waterTarget,
                        { waterMl = (waterMl + it).coerceAtLeast(0) },
                        { waterTarget = it })
                }
                composable("progress") {
                    ProgressScreen(
                        calorieTarget,
                        consumed,
                        waterMl,
                        waterTarget,
                        entries
                    )
                }
                composable("reminders") { RemindersScreen() }
            }
        }
    }
}

@Composable
private fun DietBottomBar(nav: NavHostController) {
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    NavigationBar(containerColor = Color.White) {
        listOf(
            Triple("home", "Home", Icons.Default.Home),
            Triple("food", "Food", Icons.Default.Restaurant),
            Triple("plan", "Meal Plan", Icons.Default.CalendarMonth),
            Triple("profile", "Profile", Icons.Default.Person)
        ).forEach { (route, label, icon) ->
            NavigationBarItem(selected = current == route, onClick = {
                nav.navigate(route) {
                    popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState =
                    true
                }
            }, icon = { Icon(icon, contentDescription = label) }, label = { Text(label) })
        }
    }
}

@Composable
private fun DashboardScreen(
    name: String, target: Int, consumed: Int, meals: List<FoodEntry>, water: Int, waterTarget: Int,
    onNavigate: (String) -> Unit, onAdd: () -> Unit
) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Smart Diet Planner",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = DietGreen
                )
                IconButton(onClick = { onNavigate("profile") }) {
                    Icon(
                        Icons.Default.AccountCircle,
                        "Profile",
                        tint = DietGreen
                    )
                }
            }
            Text(
                "Hello, $name! 👋",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            )
            Text("Let's make healthy choices today.", color = GrayText)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Daily calorie target", color = DietText); Text(
                    "$target kcal",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = DietGreen
                )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "Consumed  $consumed kcal",
                            color = GrayText
                        ); Text(
                        "Left  ${(target - consumed).coerceAtLeast(0)} kcal",
                        color = DietGreen,
                        fontWeight = FontWeight.Bold
                    )
                    }
                    Spacer(Modifier.height(8.dp)); LinearProgressIndicator(progress = {
                    (consumed.toFloat() / target.coerceAtLeast(
                        1
                    )).coerceIn(0f, 1f)
                }, Modifier.fillMaxWidth(), color = DietGreen, trackColor = LightGreen)
                }
            }
        }
        item {
            Text(
                "Today's Meals",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            )
        }
        listOf("Breakfast", "Lunch", "Dinner").forEach { meal ->
            item {
                val list = meals.filter { it.meal == meal }; Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Restaurant,
                        null,
                        tint = DietGreen
                    ); Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(meal, fontWeight = FontWeight.Bold, color = DietText)
                        Text(
                            if (list.isEmpty()) "No food logged" else list.joinToString { it.food.name },
                            color = GrayText,
                            fontSize = 12.sp
                        )
                        Text(
                            "${list.sumOf { it.food.kcal }} kcal",
                            color = DietGreen,
                            fontSize = 12.sp
                        )
                    }
                    TextButton(onClick = onAdd) { Text("Add food", color = DietGreen) }
                }
            }
            }
        }
        item {
            Button(
                onClick = { onNavigate("plan") },
                Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DietGreen)
            ) {
                Icon(
                    Icons.Default.RestaurantMenu,
                    null
                ); Spacer(Modifier.width(8.dp)); Text("Plan Meals")
            }
        }
        item {
            Card(
                onClick = { onNavigate("bmi") },
                colors = CardDefaults.cardColors(containerColor = LightGreen)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "BMI & healthy habits",
                            fontWeight = FontWeight.Bold,
                            color = DietText
                        ); Text("Calculate your BMI and see helpful tips", color = GrayText)
                    }; Icon(Icons.Default.MonitorWeight, null, tint = DietGreen)
                }
            }
        }
        item {
            Card(
                onClick = { onNavigate("water") },
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Water today",
                        fontWeight = FontWeight.Bold,
                        color = DietText
                    ); Text(
                    "$water ml of $waterTarget ml",
                    color = DietGreen
                ); LinearProgressIndicator(progress = {
                    (water.toFloat() / waterTarget.coerceAtLeast(
                        1
                    )).coerceIn(0f, 1f)
                }, Modifier.fillMaxWidth(), color = DietGreen, trackColor = LightGreen)
                }
            }
        }
        item {
            OutlinedButton(onClick = { onNavigate("progress") }, Modifier.fillMaxWidth()) {
                Text(
                    "View diet progress report"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreen(
    name: String,
    setName: (String) -> Unit,
    age: String,
    setAge: (String) -> Unit,
    gender: String,
    setGender: (String) -> Unit,
    height: String,
    setHeight: (String) -> Unit,
    weight: String,
    setWeight: (String) -> Unit,
    goal: String,
    setGoal: (String) -> Unit,
    target: Int,
    setTarget: (Int) -> Unit,
    onBmi: () -> Unit,
    onReminders: () -> Unit
) {
    var ageText by remember(age) { mutableStateOf(age) };
    var targetText by remember(target) { mutableStateOf(target.toString()) }
    var genderExpanded by remember { mutableStateOf(false) };
    var goalExpanded by remember { mutableStateOf(false) }
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "My Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            ); Text("Personalize your daily nutrition plan", color = GrayText)
        }
        item {
            OutlinedTextField(
                name,
                setName,
                Modifier.fillMaxWidth(),
                label = { Text("Name") },
                singleLine = true
            )
        }
        item {
            OutlinedTextField(
                ageText,
                { ageText = it.filter(Char::isDigit); setAge(ageText) },
                Modifier.fillMaxWidth(),
                label = { Text("Age") },
                singleLine = true
            )
        }
        item {
            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = { genderExpanded = !genderExpanded }) {
                OutlinedTextField(
                    gender,
                    {},
                    Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    readOnly = true,
                    label = { Text("Gender") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(genderExpanded) }); ExposedDropdownMenu(
                genderExpanded,
                { genderExpanded = false }) {
                listOf(
                    "Female",
                    "Male",
                    "Other",
                    "Prefer not to say"
                ).forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = { { setGender(it); genderExpanded = false } })
                }
            }
            }
        }
        item {
            OutlinedTextField(
                height,
                { setHeight(it.filter { c -> c.isDigit() || c == '.' }) },
                Modifier.fillMaxWidth(),
                label = { Text("Height (cm)") },
                singleLine = true
            )
        }
        item {
            OutlinedTextField(
                weight,
                { setWeight(it.filter { c -> c.isDigit() || c == '.' }) },
                Modifier.fillMaxWidth(),
                label = { Text("Weight (kg)") },
                singleLine = true
            )
        }
        item {
            ExposedDropdownMenuBox(
                expanded = goalExpanded,
                onExpandedChange = { goalExpanded = !goalExpanded }) {
                OutlinedTextField(
                    goal,
                    {},
                    Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    readOnly = true,
                    label = { Text("Fitness goal") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(goalExpanded) }); ExposedDropdownMenu(
                goalExpanded,
                { goalExpanded = false }) {
                listOf(
                    "Lose weight",
                    "Maintain weight",
                    "Gain weight"
                ).forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = { { setGoal(it); goalExpanded = false } })
                }
            }
            }
        }
        item {
            OutlinedTextField(
                targetText,
                { targetText = it.filter(Char::isDigit); targetText.toIntOrNull()?.let(setTarget) },
                Modifier.fillMaxWidth(),
                label = { Text("Daily calorie target (kcal)") },
                singleLine = true
            )
        }
        item {
            Button(
                onClick = onBmi,
                Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DietGreen)
            ) { Text("Calculate BMI") }
        }
        item {
            OutlinedButton(
                onClick = onReminders,
                Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Notifications,
                    null
                ); Spacer(Modifier.width(8.dp)); Text("Meal & water reminders")
            }
        }
    }
}

@Composable
private fun BmiScreen(
    height: String,
    weight: String,
    setHeight: (String) -> Unit,
    setWeight: (String) -> Unit
) {
    var h by remember(height) { mutableStateOf(height) };
    var w by remember(weight) { mutableStateOf(weight) }
    val hm = h.toFloatOrNull()?.div(100f) ?: 0f;
    val kg = w.toFloatOrNull() ?: 0f
    val bmi = if (hm > 0f && kg > 0f) kg / (hm * hm) else 0f
    val category = when {
        bmi <= 0 -> "Enter your height and weight"; bmi < 18.5 -> "Below the typical range"; bmi < 25 -> "Within the typical range"; bmi < 30 -> "Above the typical range"; else -> "High BMI range"
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("BMI Calculator", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DietText)
        Text(
            "BMI is a general screening measure and does not diagnose health conditions.",
            color = GrayText
        )
        OutlinedTextField(
            h,
            { h = it.filter { c -> c.isDigit() || c == '.' }; setHeight(h) },
            Modifier.fillMaxWidth(),
            label = { Text("Height (cm)") })
        OutlinedTextField(
            w,
            { w = it.filter { c -> c.isDigit() || c == '.' }; setWeight(w) },
            Modifier.fillMaxWidth(),
            label = { Text("Weight (kg)") })
        Card(colors = CardDefaults.cardColors(containerColor = LightGreen)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Your BMI", color = GrayText); Text(
                if (bmi > 0) "%.1f".format(bmi) else "—",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = DietGreen
            ); Text(category, color = DietText, fontWeight = FontWeight.SemiBold)
            }
        }
        Text("Helpful habits", fontWeight = FontWeight.Bold, color = DietText)
        Text(
            "• Aim for regular meals with vegetables, fruit, whole grains and protein.\n• Choose gradual, sustainable changes and stay hydrated.\n• Consider a healthcare professional for personal advice.",
            color = GrayText,
            style = TextStyle(lineHeight = 22.sp)
        )
    }
}

@Composable
private fun FoodScreen(
    initialMeal: String,
    entries: List<FoodEntry>,
    onLog: (Food, String) -> Unit
) {
    var query by remember { mutableStateOf("") };
    var category by remember { mutableStateOf("All") };
    var meal by remember(initialMeal) { mutableStateOf(initialMeal) }
    val categories = listOf("All") + foods.map { it.category }.distinct()
    val visible = foods.filter {
        it.name.contains(
            query,
            true
        ) && (category == "All" || it.category == category)
    }
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Food & Calorie Log",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            ); Text("Choose a meal, then add foods you've eaten.", color = GrayText)
        }
        item {
            OutlinedTextField(
                query,
                { query = it },
                Modifier.fillMaxWidth(),
                label = { Text("Search foods") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )
        }
        item {
            Text(
                "Meal",
                fontWeight = FontWeight.SemiBold
            ); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "Breakfast",
                "Lunch",
                "Dinner",
                "Snack"
            ).forEach {
                FilterChip(
                    selected = meal == it,
                    onClick = { meal = it },
                    label = { Text(it) })
            }
        }
        }
        item {
            Text(
                "Category",
                fontWeight = FontWeight.SemiBold
            ); Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.take(5).forEach {
                FilterChip(
                    selected = category == it,
                    onClick = { category = it },
                    label = { Text(it) })
            }
        }
        }
        item { Text("Food catalog", fontWeight = FontWeight.Bold, color = DietText) }
        items(visible) { food ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            food.name,
                            fontWeight = FontWeight.SemiBold,
                            color = DietText
                        ); Text(
                        "${food.category} · ${food.serving} · ${food.kcal} kcal",
                        color = GrayText,
                        fontSize = 12.sp
                    )
                    }
                    TextButton(onClick = { onLog(food, meal) }) { Text("Add", color = DietGreen) }
                }
            }
        }
        item {
            Text(
                "Today's log · ${
                    entries.filter { it.date == LocalDate.now().toString() }.sumOf { it.food.kcal }
                } kcal", fontWeight = FontWeight.Bold
            )
        }
        items(entries.filter { it.date == LocalDate.now().toString() }.asReversed()) { entry ->
            Text(
                "${entry.meal}: ${entry.food.name} — ${entry.food.kcal} kcal",
                color = GrayText
            )
        }
    }
}

@Composable
private fun MealPlanScreen(entries: List<FoodEntry>, onAdd: (String) -> Unit) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Today's Meal Plan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            ); Text(LocalDate.now().toString(), color = GrayText)
        }
        listOf("Breakfast", "Lunch", "Dinner").forEach { meal ->
            val mealEntries =
                entries.filter { it.date == LocalDate.now().toString() && it.meal == meal }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                meal,
                                fontWeight = FontWeight.Bold,
                                color = DietText
                            ); Text(
                            "${mealEntries.sumOf { it.food.kcal }} kcal",
                            color = DietGreen,
                            fontWeight = FontWeight.Bold
                        )
                        }
                        if (mealEntries.isEmpty()) Text(
                            "No foods planned yet",
                            color = GrayText
                        ) else mealEntries.forEach {
                            Text(
                                "• ${it.food.name} (${it.food.kcal} kcal)",
                                color = GrayText
                            )
                        }
                        TextButton(onClick = { onAdd(meal) }) {
                            Text(
                                "Add foods",
                                color = DietGreen
                            )
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Suggestion",
                fontWeight = FontWeight.Bold
            ); Text(
            "Try a mix of vegetables, whole grains and a protein source across your meals.",
            color = GrayText
        )
        }
    }
}

@Composable
private fun WaterScreen(
    water: Int,
    target: Int,
    onChange: (Int) -> Unit,
    setTarget: (Int) -> Unit
) {
    var targetText by remember(target) { mutableStateOf(target.toString()) }
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Water Tracker", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DietText)
        Spacer(Modifier.height(8.dp)); Text(
        "$water ml",
        fontSize = 38.sp,
        fontWeight = FontWeight.Bold,
        color = DietGreen
    ); Text("of $target ml daily target", color = GrayText)
        LinearProgressIndicator(
            progress = {
                (water.toFloat() / target.coerceAtLeast(1)).coerceIn(
                    0f,
                    1f
                )
            }, Modifier
                .fillMaxWidth()
                .height(10.dp), color = DietGreen, trackColor = LightGreen
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { onChange(250) },
                colors = ButtonDefaults.buttonColors(containerColor = DietGreen)
            ) { Text("+ 250 ml") }; OutlinedButton(onClick = { onChange(-250) }) { Text("− 250 ml") }
        }
        OutlinedTextField(
            targetText,
            {
                targetText = it.filter(Char::isDigit); targetText.toIntOrNull()
                ?.takeIf { n -> n > 0 }?.let(setTarget)
            },
            Modifier.fillMaxWidth(),
            label = { Text("Daily water target (ml)") },
            singleLine = true
        )
        Text(
            "Your target can be adjusted to your needs. Ask a health professional for personal guidance.",
            color = GrayText
        )
    }
}

@Composable
private fun ProgressScreen(
    target: Int,
    consumed: Int,
    water: Int,
    waterTarget: Int,
    entries: List<FoodEntry>
) {
    val days = entries.groupBy { it.date }.toSortedMap(compareByDescending { it })
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Diet Progress",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            ); Text("Daily overview", color = GrayText)
        }
        item {
            SummaryCard(
                "Calories",
                "$consumed / $target kcal",
                if (consumed <= target) "Within today's target" else "Over today's target"
            )
        }
        item {
            SummaryCard(
                "Water",
                "$water / $waterTarget ml",
                "${(water * 100 / waterTarget.coerceAtLeast(1)).coerceAtMost(100)}% of target"
            )
        }
        item { Text("Recent food logs", fontWeight = FontWeight.Bold, color = DietText) }
        if (days.isEmpty()) item {
            Text(
                "Your daily food history will appear here.",
                color = GrayText
            )
        }
        days.entries.take(7).forEach { (date, dayEntries) ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            date,
                            fontWeight = FontWeight.SemiBold,
                            color = DietText
                        ); Text(
                        "${dayEntries.sumOf { it.food.kcal }} kcal · ${dayEntries.size} foods",
                        color = DietGreen
                    )
                        Text(
                            dayEntries.joinToString { it.food.name },
                            color = GrayText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, note: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(title, color = GrayText); Text(
            value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DietGreen
        ); Text(note, color = DietText)
        }
    }
}

@Composable
private fun RemindersScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var meals by remember { mutableStateOf(true) };
    var water by remember { mutableStateOf(true) }
    var breakfast by remember { mutableStateOf("08:00") };
    var lunch by remember { mutableStateOf("13:00") };
    var dinner by remember { mutableStateOf("19:00") }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) applyReminderSchedule(
            context,
            meals,
            water,
            breakfast,
            lunch,
            dinner
        )
    }
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "Reminders",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DietText
            ); Text("Choose when to receive meal and hydration reminders.", color = GrayText)
        }
        item { ReminderRow("Meal reminders", "Breakfast, lunch and dinner", meals) { meals = it } }
        if (meals) {
            item {
                OutlinedTextField(
                    breakfast,
                    { breakfast = it },
                    Modifier.fillMaxWidth(),
                    label = { Text("Breakfast time (HH:MM)") })
            }; item {
                OutlinedTextField(
                    lunch,
                    { lunch = it },
                    Modifier.fillMaxWidth(),
                    label = { Text("Lunch time (HH:MM)") })
            }; item {
                OutlinedTextField(
                    dinner,
                    { dinner = it },
                    Modifier.fillMaxWidth(),
                    label = { Text("Dinner time (HH:MM)") })
            }
        }
        item {
            ReminderRow("Water reminders", "A gentle nudge to drink water", water) {
                water = it
            }
        }
        item {
            Text(
                "Reminder preferences are shown here. Android notification permission and alarm scheduling must be enabled in the app project to deliver notifications.",
                color = GrayText,
                fontSize = 13.sp
            )
        }
        item {
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else applyReminderSchedule(context, meals, water, breakfast, lunch, dinner)
                },
                Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DietGreen)
            ) { Text("Save and schedule reminders") }
        }
    }
}

@Composable
private fun ReminderRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                color = DietText
            ); Text(subtitle, color = GrayText, fontSize = 12.sp)
        }; Switch(checked, onCheckedChange = onChecked)
    }
}

private fun applyReminderSchedule(
    context: Context,
    mealsEnabled: Boolean,
    waterEnabled: Boolean,
    breakfast: String,
    lunch: String,
    dinner: String
) {
    if (Build.VERSION.SDK_INT >= 26) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.createNotificationChannel(
            android.app.NotificationChannel(
                "diet_reminders",
                "Diet reminders",
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            )
        )
    }
    listOf(
        1 to ("Breakfast time" to breakfast),
        2 to ("Lunch time" to lunch),
        3 to ("Dinner time" to dinner)
    ).forEach { (id, pair) ->
        scheduleDailyReminder(context, id, pair.first, pair.second, mealsEnabled)
    }
    scheduleWaterReminder(context, waterEnabled)
}

private fun scheduleDailyReminder(
    context: Context,
    id: Int,
    title: String,
    time: String,
    enabled: Boolean
) {
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pending = PendingIntent.getBroadcast(
        context,
        id,
        Intent(context, DietReminderReceiver::class.java).putExtra("title", title),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarm.cancel(pending)
    if (!enabled) return
    val parts = time.split(":");
    val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: return;
    val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: return
    val next = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(
        Calendar.SECOND,
        0
    ); if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
    }
    alarm.setInexactRepeating(
        AlarmManager.RTC_WAKEUP,
        next.timeInMillis,
        AlarmManager.INTERVAL_DAY,
        pending
    )
}

private fun scheduleWaterReminder(context: Context, enabled: Boolean) {
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pending = PendingIntent.getBroadcast(
        context,
        4,
        Intent(context, DietReminderReceiver::class.java).putExtra("title", "Time for some water"),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarm.cancel(pending)
    if (enabled) alarm.setInexactRepeating(
        AlarmManager.RTC_WAKEUP,
        System.currentTimeMillis() + 2 * 60 * 60 * 1000L,
        2 * 60 * 60 * 1000L,
        pending
    )
}


//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import project.smartdietplanner.s3619123charitha.ui.theme.SmartDietPlanner
//
//
//class HomeActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            DietHomeScreen()
//        }
//
//    }
//}
//
//// COLORS
//
//val DietGreen = Color(0xFF31966D)
//val DietBackground = Color(0xFFF5F8F5)
//val LightGreen = Color(0xFFE5F3EA)
//val DietText = Color(0xFF26352D)
//val GrayText = Color(0xFF858D87)
//
//// MEAL MODEL
//
//data class Meal(
//    val name: String,
//    val food: String,
//    val calories: Int
//)
//
//// SAMPLE MEAL DATA
//
//val sampleMeals = listOf(
//    Meal("Breakfast", "Oatmeal and Banana", 300),
//    Meal("Lunch", "Rice and Vegetable Curry", 450),
//    Meal("Dinner", "Chapati and Dal", 0)
//)
//
//// MAIN SCREEN
//
//@Composable
//fun DietHomeScreen(
//    meals: List<Meal> = sampleMeals,
//    onProfileClick: () -> Unit = {},
//    onPlanMealsClick: () -> Unit = {},
//    onAddFoodClick: (String) -> Unit = {},
//    onBmiClick: () -> Unit = {},
//    onFoodClick: () -> Unit = {},
//    onMealPlanClick: () -> Unit = {},
//    onHomeClick: () -> Unit = {}
//) {
//
//    val calorieTarget = 2000
//
//    val caloriesConsumed = meals.sumOf { it.calories }
//
//    val caloriesRemaining =
//        (calorieTarget - caloriesConsumed).coerceAtLeast(0)
//
//    Scaffold(
//        containerColor = DietBackground,
//
//        bottomBar = {
//
//            NavigationBar(
//                containerColor = Color.White
//            ) {
//
//                NavigationBarItem(
//                    selected = true,
//                    onClick = onHomeClick,
//                    icon = {
//                        Icon(Icons.Default.Home, null)
//                    },
//                    label = {
//                        Text("Home")
//                    }
//                )
//
//                NavigationBarItem(
//                    selected = false,
//                    onClick = onFoodClick,
//                    icon = {
//                        Icon(Icons.Default.Restaurant, null)
//                    },
//                    label = {
//                        Text("Food")
//                    }
//                )
//
//                NavigationBarItem(
//                    selected = false,
//                    onClick = onMealPlanClick,
//                    icon = {
//                        Icon(Icons.Default.CalendarMonth, null)
//                    },
//                    label = {
//                        Text("Meal Plan")
//                    }
//                )
//
//                NavigationBarItem(
//                    selected = false,
//                    onClick = onProfileClick,
//                    icon = {
//                        Icon(Icons.Default.Person, null)
//                    },
//                    label = {
//                        Text("Profile")
//                    }
//                )
//            }
//        }
//
//    ) { padding ->
//
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//
//            verticalArrangement = Arrangement.spacedBy(18.dp)
//        ) {
//
//            // TOP BAR
//
//            item {
//
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//
//                    Text(
//                        "Smart Diet Planner",
//                        fontSize = 22.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = DietGreen
//                    )
//
//                    IconButton(
//                        onClick = onProfileClick
//                    ) {
//                        Icon(
//                            Icons.Default.AccountCircle,
//                            contentDescription = "Profile",
//                            tint = DietGreen,
//                            modifier = Modifier.size(32.dp)
//                        )
//                    }
//                }
//
//                Spacer(Modifier.height(8.dp))
//
//                Text(
//                    "Hello, User! 👋",
//                    fontSize = 20.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = DietText
//                )
//
//                Text(
//                    "Let's make healthy choices today.",
//                    fontSize = 13.sp,
//                    color = GrayText
//                )
//            }
//
//            // CALORIE SUMMARY
//
//            item {
//
//                Card(
//                    modifier = Modifier.fillMaxWidth(),
//                    shape = RoundedCornerShape(16.dp),
//                    colors = CardDefaults.cardColors(
//                        containerColor = Color.White
//                    )
//                ) {
//
//                    Column(
//                        modifier = Modifier.padding(16.dp)
//                    ) {
//
//                        Text(
//                            "Daily Calorie Target",
//                            fontSize = 15.sp,
//                            color = DietText,
//                            fontWeight = FontWeight.SemiBold
//                        )
//
//                        Spacer(Modifier.height(8.dp))
//
//                        Text(
//                            "$calorieTarget kcal",
//                            fontSize = 28.sp,
//                            fontWeight = FontWeight.Bold,
//                            color = DietGreen
//                        )
//
//                        Spacer(Modifier.height(16.dp))
//
//                        Row(
//                            modifier = Modifier.fillMaxWidth(),
//                            horizontalArrangement = Arrangement.SpaceBetween
//                        ) {
//
//                            Column {
//                                Text(
//                                    "Consumed",
//                                    color = GrayText,
//                                    fontSize = 12.sp
//                                )
//
//                                Text(
//                                    "$caloriesConsumed kcal",
//                                    fontWeight = FontWeight.Bold,
//                                    color = DietText
//                                )
//                            }
//
//                            Column(
//                                horizontalAlignment = Alignment.End
//                            ) {
//                                Text(
//                                    "Remaining",
//                                    color = GrayText,
//                                    fontSize = 12.sp
//                                )
//
//                                Text(
//                                    "$caloriesRemaining kcal",
//                                    fontWeight = FontWeight.Bold,
//                                    color = DietGreen
//                                )
//                            }
//                        }
//
//                        Spacer(Modifier.height(12.dp))
//
//                        LinearProgressIndicator(
//                            progress = {
//                                (caloriesConsumed.toFloat() /
//                                        calorieTarget).coerceIn(0f, 1f)
//                            },
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .height(8.dp),
//                            color = DietGreen,
//                            trackColor = LightGreen
//                        )
//                    }
//                }
//            }
//
//            // MEALS TITLE
//
//            item {
//
//                Text(
//                    "Today's Meals",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = DietText
//                )
//            }
//
//            // MEAL CARDS
//
//            items(3) { index ->
//
//                val meal = meals.getOrNull(index)
//                    ?: listOf("Breakfast", "Lunch", "Dinner")[index].let {
//                        Meal(it, "", 0)
//                    }
//
//                MealCard(
//                    meal = meal,
//                    onAddFood = {
//                        onAddFoodClick(meal.name)
//                    }
//                )
//            }
//
//            // PLAN MEALS BUTTON
//
//            item {
//
//                Button(
//                    onClick = onPlanMealsClick,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(52.dp),
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = DietGreen
//                    ),
//                    shape = RoundedCornerShape(12.dp)
//                ) {
//
//                    Icon(
//                        Icons.Default.RestaurantMenu,
//                        contentDescription = null
//                    )
//
//                    Spacer(Modifier.width(8.dp))
//
//                    Text(
//                        "Plan Meals",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//
//            // BMI SECTION
//
//            item {
//
//                Text(
//                    "Your BMI",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = DietText
//                )
//
//                BmiCard(
//                    onClick = onBmiClick
//                )
//            }
//        }
//    }
//}
//
//// MEAL CARD
//
//@Composable
//fun MealCard(
//    meal: Meal,
//    onAddFood: () -> Unit
//) {
//
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(14.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = Color.White
//        )
//    ) {
//
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(15.dp),
//
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//
//            Icon(
//                Icons.Default.Restaurant,
//                contentDescription = null,
//                tint = DietGreen,
//                modifier = Modifier.size(30.dp)
//            )
//
//            Spacer(Modifier.width(12.dp))
//
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//
//                Text(
//                    meal.name,
//                    fontWeight = FontWeight.Bold,
//                    color = DietText
//                )
//
//                if (meal.food.isNotBlank()) {
//
//                    Text(
//                        meal.food,
//                        fontSize = 12.sp,
//                        color = GrayText
//                    )
//
//                    Text(
//                        "${meal.calories} kcal",
//                        fontSize = 12.sp,
//                        color = DietGreen,
//                        fontWeight = FontWeight.SemiBold
//                    )
//
//                } else {
//
//                    Text(
//                        "No food added yet",
//                        fontSize = 12.sp,
//                        color = GrayText
//                    )
//                }
//            }
//
//            TextButton(
//                onClick = onAddFood
//            ) {
//
//                Text(
//                    if (meal.food.isBlank()) "Add Food" else "Edit",
//                    color = DietGreen
//                )
//            }
//        }
//    }
//}
//
//// BMI CARD
//
//@Composable
//fun BmiCard(
//    onClick: () -> Unit
//) {
//
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(14.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = LightGreen
//        )
//    ) {
//
//        Column(
//            modifier = Modifier.padding(16.dp)
//        ) {
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//
//                Column {
//
//                    Text(
//                        "Current BMI",
//                        fontSize = 13.sp,
//                        color = GrayText
//                    )
//
//                    Text(
//                        "22.5",
//                        fontSize = 28.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = DietGreen
//                    )
//
//                    Text(
//                        "Normal",
//                        fontSize = 13.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = DietText
//                    )
//                }
//
//                Icon(
//                    Icons.Default.MonitorWeight,
//                    contentDescription = null,
//                    tint = DietGreen,
//                    modifier = Modifier.size(40.dp)
//                )
//            }
//
//            Spacer(Modifier.height(12.dp))
//
//            OutlinedButton(
//                onClick = onClick,
//                modifier = Modifier.fillMaxWidth(),
//                shape = RoundedCornerShape(10.dp)
//            ) {
//
//                Text("Calculate BMI")
//            }
//        }
//    }
//}
//
//// PREVIEW
//
//@Preview(
//    showBackground = true,
//    showSystemUi = true
//)
//@Composable
//fun DietHomePreview() {
//
//    MaterialTheme {
//        DietHomeScreen()
//    }
//}
