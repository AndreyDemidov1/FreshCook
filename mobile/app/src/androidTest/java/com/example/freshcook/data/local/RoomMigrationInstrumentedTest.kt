package com.example.freshcook.data.local

import android.database.sqlite.SQLiteDatabase
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.freshcook.data.local.db.FreshCookDatabase
import com.example.freshcook.data.local.db.MIGRATION_1_2
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/** Regression tests for room migration instrumented. */
@RunWith(AndroidJUnit4::class)
class RoomMigrationInstrumentedTest {
    /** Test case: migrate from v1 preserves batch and defaults confirmation to false. */
    @Test fun migrateFromV1PreservesBatchAndDefaultsConfirmationToFalse() =
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val dbName = "freshcook-migration-test.db"
            context.deleteDatabase(dbName)
            val file = context.getDatabasePath(dbName)
            file.parentFile?.mkdirs()
            val legacy = SQLiteDatabase.openOrCreateDatabase(file, null)
            try {
                legacy.execSQL(
                    "CREATE TABLE products (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, " +
                        "categoryId TEXT, gtin TEXT, imageUrl TEXT, customImageUri TEXT)",
                )
                legacy.execSQL("CREATE UNIQUE INDEX index_products_gtin ON products(gtin)")
                legacy.execSQL(
                    "CREATE TABLE stock_batches (id TEXT NOT NULL PRIMARY KEY, productId TEXT NOT NULL, " +
                        "quantity TEXT NOT NULL, unit TEXT NOT NULL, expiryDate TEXT, storageZoneId TEXT NOT NULL, " +
                        "locationId TEXT, FOREIGN KEY(productId) REFERENCES products(id) ON UPDATE NO ACTION ON DELETE RESTRICT)",
                )
                legacy.execSQL("CREATE INDEX index_stock_batches_productId ON stock_batches(productId)")
                legacy.execSQL(
                    "CREATE TABLE recipes (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, baseServings INTEGER NOT NULL, " +
                        "ingredientsJson TEXT NOT NULL, stepsJson TEXT NOT NULL, imageUrl TEXT)",
                )
                legacy.execSQL(
                    "CREATE TABLE recipe_searches (query TEXT NOT NULL PRIMARY KEY, summariesJson TEXT NOT NULL, " +
                        "updatedAtEpochMillis INTEGER NOT NULL)",
                )
                legacy.execSQL("CREATE TABLE meal_plan_selections (recipeId TEXT NOT NULL PRIMARY KEY, portions INTEGER NOT NULL)")
                legacy.execSQL(
                    "CREATE TABLE shopping_items (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, quantity TEXT NOT NULL, " +
                        "unit TEXT NOT NULL, source TEXT NOT NULL, checked INTEGER NOT NULL, productId TEXT)",
                )
                legacy.execSQL("INSERT INTO products(id, name) VALUES ('p', 'Мука')")
                legacy.execSQL(
                    "INSERT INTO stock_batches(id, productId, quantity, unit, storageZoneId) " +
                        "VALUES ('b', 'p', '1.50', 'GRAM', 'pantry')",
                )
                legacy.version = 1
            } finally {
                legacy.close()
            }
            val migrated =
                Room
                    .databaseBuilder(context, FreshCookDatabase::class.java, dbName)
                    .setDriver(BundledSQLiteDriver())
                    .addMigrations(MIGRATION_1_2)
                    .build()
            try {
                val batch = requireNotNull(migrated.stock().getById("b"))
                assertEquals("1.50", batch.quantity)
                assertFalse(batch.confirmedUsableWithoutExpiry)
                assertEquals("Мука", migrated.products().getById("p")?.name)
            } finally {
                migrated.close()
                context.deleteDatabase(dbName)
            }
        }
}
