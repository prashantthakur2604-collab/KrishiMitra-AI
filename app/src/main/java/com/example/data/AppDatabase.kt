package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [
        ProfileEntity::class,
        FarmEntity::class,
        UserCropEntity::class,
        ChatMessageEntity::class,
        AlertEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun farmDao(): FarmDao
    abstract fun userCropDao(): UserCropDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun alertDao(): AlertDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "krishimitra_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialAlerts(database.alertDao())
                        populateInitialProfile(database.profileDao())
                        populateInitialCrops(database.userCropDao())
                    }
                }
            }

            suspend fun populateInitialAlerts(alertDao: AlertDao) {
                val alerts = listOf(
                    AlertEntity(
                        id = UUID.randomUUID().toString(),
                        userId = "default_user",
                        type = "heat_stress",
                        title = "High Temperature Stress Warning",
                        message = "Temperatures are expected to hover around 42°C in Maharashtra. Ensure adequate moisture for soybean crops by scheduling evening irrigation. Avoid foliar fertilizer application during mid-day.",
                        severity = "warning"
                    ),
                    AlertEntity(
                        id = UUID.randomUUID().toString(),
                        userId = "default_user",
                        type = "heavy_rain",
                        title = "Moderate Rain Alert in Nagpur District",
                        message = "Light to moderate rain expected on Friday. Clean and clear drainage channels in sugarcane and cotton fields to avoid water-logging.",
                        severity = "info"
                    ),
                    AlertEntity(
                        id = UUID.randomUUID().toString(),
                        userId = "default_user",
                        type = "disease",
                        title = "Pest Sighting: Fall Armyworm in Neighboring Villages",
                        message = "Mild infestation of Fall Armyworm reported in nearby fields. Monitor your crops carefully. If visible larvae exceed 10% of field plants, contact local Agri officer immediately.",
                        severity = "critical"
                    )
                )
                alerts.forEach { alertDao.insertAlert(it) }
            }

            suspend fun populateInitialProfile(profileDao: ProfileDao) {
                profileDao.insertProfile(
                    ProfileEntity(
                        id = "default_user",
                        fullName = "Rajesh Kumar",
                        phone = "+91 9876543210",
                        language = "hi", // Default Hindi for Indian Farmer focus
                        state = "Maharashtra",
                        district = "Nagpur",
                        village = "Umred",
                        latitude = 20.8504,
                        longitude = 79.3245,
                        plan = "free"
                    )
                )
            }

            suspend fun populateInitialCrops(cropDao: UserCropDao) {
                val crops = listOf(
                    UserCropEntity(
                        id = UUID.randomUUID().toString(),
                        userId = "default_user",
                        cropName = "Soybean",
                        sowingDate = "2026-06-01",
                        growthStage = "Vegetative",
                        season = "Kharif",
                        acreage = 5.5
                    ),
                    UserCropEntity(
                        id = UUID.randomUUID().toString(),
                        userId = "default_user",
                        cropName = "Cotton",
                        sowingDate = "2026-05-15",
                        growthStage = "Flowering",
                        season = "Kharif",
                        acreage = 3.0
                    )
                )
                crops.forEach { cropDao.insertCrop(it) }
            }
        }
    }
}
