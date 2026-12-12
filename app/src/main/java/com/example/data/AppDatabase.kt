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
        AlertEntity::class,
        ProductOrderEntity::class,
        ProductReviewEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun farmDao(): FarmDao
    abstract fun userCropDao(): UserCropDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun alertDao(): AlertDao
    abstract fun orderDao(): OrderDao
    abstract fun productReviewDao(): ProductReviewDao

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
                .fallbackToDestructiveMigration()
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
                        populateInitialReviews(database.productReviewDao())
                    }
                }
            }

            suspend fun populateInitialReviews(reviewDao: ProductReviewDao) {
                val initialReviews = listOf(
                    ProductReviewEntity(
                        id = "rev_1",
                        productId = "aeroponic_tower_stand",
                        farmerName = "Suresh Patil",
                        rating = 5,
                        comment = "Exceptional build quality! I grew spinach and coriander in just 3 weeks. Saving lots of water in my dry region."
                    ),
                    ProductReviewEntity(
                        id = "rev_2",
                        productId = "aeroponic_tower_stand",
                        farmerName = "Gagan Deep",
                        rating = 4,
                        comment = "Modular design is great. Setup took 1 hour, but worth it. My strawberries are thriving!"
                    ),
                    ProductReviewEntity(
                        id = "rev_3",
                        productId = "submersible_mist_pump",
                        farmerName = "Ramesh Rao",
                        rating = 5,
                        comment = "Runs absolutely silent! The 12V supply is safe and hasn't failed in 3 months of continuous use."
                    ),
                    ProductReviewEntity(
                        id = "rev_4",
                        productId = "submersible_mist_pump",
                        farmerName = "Karan Singh",
                        rating = 4,
                        comment = "Good pressure, easily runs 5 vertical modules. Needs a clean water source to avoid clogging."
                    ),
                    ProductReviewEntity(
                        id = "rev_5",
                        productId = "misting_nozzles_12",
                        farmerName = "Amit Kumar",
                        rating = 4,
                        comment = "Very fine mist, exactly what is needed for aeroponics. The slip-lock fittings are leak-free."
                    ),
                    ProductReviewEntity(
                        id = "rev_6",
                        productId = "misting_nozzles_12",
                        farmerName = "Sunita Devi",
                        rating = 5,
                        comment = "Saves water and creates a beautiful mist. Brass tips are of excellent quality."
                    ),
                    ProductReviewEntity(
                        id = "rev_7",
                        productId = "hydroponic_net_pots",
                        farmerName = "Manoj Joshi",
                        rating = 5,
                        comment = "Strong plastics, didn't break even when exposed to direct sun. Highly reusable."
                    ),
                    ProductReviewEntity(
                        id = "rev_8",
                        productId = "liquid_nutrient_ab",
                        farmerName = "Chandra Sekhar",
                        rating = 5,
                        comment = "My tomato plants doubled in size after starting this formula. Excellent NPK balance."
                    ),
                    ProductReviewEntity(
                        id = "rev_9",
                        productId = "seed_sowing_machine",
                        farmerName = "Vikram Rathore",
                        rating = 5,
                        comment = "Excellent seeder! Saved so much time sowing corn and soybean. Adjustable spacing works perfectly."
                    ),
                    ProductReviewEntity(
                        id = "rev_10",
                        productId = "seed_sowing_machine",
                        farmerName = "Pradeep Rao",
                        rating = 4,
                        comment = "Ergonomic design, lightweight. Sowing is uniform and hassle-free."
                    )
                )
                initialReviews.forEach { reviewDao.insertReview(it) }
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
