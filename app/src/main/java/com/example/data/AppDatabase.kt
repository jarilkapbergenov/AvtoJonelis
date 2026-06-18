package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [BusRoute::class, ChatHistory::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transitDao(): TransitDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "avtojonelis_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.transitDao()
                    // Yangi Nukus yo'nalishlari ro'yxati (Foydalanuvchi talabi asosida)
                    dao.insertRoute(
                        BusRoute(
                            number = "1-Yo'nalish",
                            routeFrom = "Bozor",
                            routeTo = "Bozor",
                            stops = "Bozor, Savitskiy muzey, Turan bank, Res bolnitsa, Mega, Bozor",
                            coordinates = "42.4582,59.6062;42.4632,59.6100;42.4610,59.6140;42.4550,59.6200;42.4582,59.6062",
                            timeInterval = "8-10 daqiqa",
                            price = "2000 so'm"
                        )
                    )
                    dao.insertRoute(
                        BusRoute(
                            number = "5-Yo'nalish",
                            routeFrom = "Bazar",
                            routeTo = "Saransha avtovakzal",
                            stops = "Bazar, Mega, Meshit, Gone qala, Saransha avtovakzal",
                            coordinates = "42.463659287434105,59.60379123643719;42.471925235357695,59.602774123222204;42.46912093870589,59.59498667583197;42.462356806635626,59.58831196672336;42.449965249297875,59.56535819081099",
                            timeInterval = "10 daqiqa",
                            price = "2000 so'm"
                        )
                    )
                    dao.insertRoute(
                        BusRoute(
                            number = "32-Yo'nalish",
                            routeFrom = "Bozor",
                            routeTo = "May kalxoz",
                            stops = "Bozor, Raddom, Marat mektep, May kalxoz",
                            coordinates = "42.4582,59.6062;42.4520,59.5950;42.4450,59.5850;42.4300,59.5700",
                            timeInterval = "12-15 daqiqa",
                            price = "3000 so'm"
                        )
                    )
                    dao.insertRoute(
                        BusRoute(
                            number = "66-Yo'nalish",
                            routeFrom = "Bozor",
                            routeTo = "Saransha avtovakzal",
                            stops = "Bozor, Raddom, Saransha avtovakzal",
                            coordinates = "42.4582,59.6062;42.4520,59.5950;42.4850,59.6500",
                            timeInterval = "10-12 daqiqa",
                            price = "3000 so'm"
                        )
                    )
                }
            }
        }
    }
}
