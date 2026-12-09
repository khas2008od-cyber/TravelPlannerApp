package com.example.travelplannerapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Версія 1 → 2: дати та валюта подорожі
val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            ALTER TABLE trips
            ADD COLUMN startDate TEXT NOT NULL DEFAULT ''
            """.trimIndent()
        )

        db.execSQL(
            """
            ALTER TABLE trips
            ADD COLUMN endDate TEXT NOT NULL DEFAULT ''
            """.trimIndent()
        )

        db.execSQL(
            """
            ALTER TABLE trips
            ADD COLUMN currency TEXT NOT NULL DEFAULT 'EUR'
            """.trimIndent()
        )
    }
}

// Версія 2 → 3: точки маршруту
val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `route_points` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `tripId` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `country` TEXT NOT NULL,
                `city` TEXT NOT NULL,
                `date` TEXT NOT NULL,
                `time` TEXT NOT NULL,
                `pointType` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `estimatedCost` REAL NOT NULL,
                `sortOrder` INTEGER NOT NULL,
                `notes` TEXT NOT NULL,
                FOREIGN KEY(`tripId`)
                    REFERENCES `trips`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            `index_route_points_tripId`
            ON `route_points` (`tripId`)
            """.trimIndent()
        )
    }
}

// Версія 3 → 4: власні та запропоновані подорожі
val MIGRATION_3_4 = object : Migration(3, 4) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            ALTER TABLE trips
            ADD COLUMN source TEXT NOT NULL DEFAULT 'USER'
            """.trimIndent()
        )

        db.execSQL(
            """
            UPDATE trips
            SET source = 'SUGGESTED'
            WHERE id BETWEEN 1 AND 8
            """.trimIndent()
        )
    }
}

// Версія 4 → 5: фактичні витрати подорожей
val MIGRATION_4_5 = object : Migration(4, 5) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `actual_expenses` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `tripId` INTEGER NOT NULL,
                `routePointId` INTEGER,
                `title` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `amount` REAL NOT NULL,
                `date` TEXT NOT NULL,
                `notes` TEXT NOT NULL,
                FOREIGN KEY(`tripId`)
                    REFERENCES `trips`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE,
                FOREIGN KEY(`routePointId`)
                    REFERENCES `route_points`(`id`)
                    ON UPDATE NO ACTION
                    ON DELETE SET NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            `index_actual_expenses_tripId`
            ON `actual_expenses` (`tripId`)
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
            `index_actual_expenses_routePointId`
            ON `actual_expenses` (`routePointId`)
            """.trimIndent()
        )
    }
}

@Database(
    entities = [
        TripEntity::class,
        RoutePointEntity::class,
        ExpenseEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tripDao(): TripDao

    abstract fun routePointDao(): RoutePointDao

    abstract fun expenseDao(): ExpenseDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5
                    )
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}