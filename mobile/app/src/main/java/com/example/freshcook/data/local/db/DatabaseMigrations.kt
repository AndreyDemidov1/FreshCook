package com.example.freshcook.data.local.db

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Пример действующей миграции без потери данных: с версии 1 до 2 у партии появился
 * признак пригодности при неизвестной дате истечения срока хранения.
 * В версии 1 столбца ещё не было; все остальные таблицы остались прежними.
 */
val MIGRATION_1_2: Migration =
    object : Migration(1, 2) {
        /** Applies the schema migration to the database connection. */
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.execSQL(
                "ALTER TABLE stock_batches " +
                    "ADD COLUMN confirmedUsableWithoutExpiry INTEGER NOT NULL DEFAULT 0",
            )
        }
    }
