package project.smartdietplanner.s3619123charitha.db


import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "User",
    val age: String = "25",
    val gender: String = "Female",
    val heightCm: String = "165",
    val weightKg: String = "62",
    val goal: String = "Maintain weight",
    val calorieTarget: Int = 2000,
    val waterTargetMl: Int = 2000
)

@Entity(tableName = "food_logs")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodName: String,
    val category: String,
    val calories: Int,
    val serving: String,
    val meal: String,
    val date: String
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val date: String,
    val consumedMl: Int,
    val targetMl: Int
)

@Entity(tableName = "reminder_settings")
data class ReminderSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val mealsEnabled: Boolean = true,
    val waterEnabled: Boolean = true,
    val breakfastTime: String = "08:00",
    val lunchTime: String = "13:00",
    val dinnerTime: String = "19:00"
)

@Dao
interface DietDao {
    @Query("SELECT * FROM profile WHERE id = 1")
    suspend fun getProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ProfileEntity)

    @Query("SELECT * FROM food_logs ORDER BY date DESC, id DESC")
    fun observeFoodLogs(): Flow<List<FoodLogEntity>>

    @Insert
    suspend fun addFoodLog(entry: FoodLogEntity)

    @Query("DELETE FROM food_logs WHERE id = :entryId")
    suspend fun deleteFoodLog(entryId: Long)

    @Query("SELECT * FROM water_logs WHERE date = :date")
    suspend fun getWaterLog(date: String): WaterLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWaterLog(log: WaterLogEntity)

    @Query("SELECT * FROM reminder_settings WHERE id = 1")
    suspend fun getReminderSettings(): ReminderSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReminderSettings(settings: ReminderSettingsEntity)
}

@Database(
    entities = [
        ProfileEntity::class,
        FoodLogEntity::class,
        WaterLogEntity::class,
        ReminderSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DietDatabase : RoomDatabase() {
    abstract fun dietDao(): DietDao

    companion object {
        @Volatile
        private var instance: DietDatabase? = null

        fun getInstance(context: Context): DietDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DietDatabase::class.java,
                    "smart_diet_planner.db"
                ).build().also { instance = it }
            }
    }
}