package com.firas.carcareai.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration de la version 1 vers la version 2.
 *
 * Ajoute la table des entretiens et son index.
 * Les véhicules existants sont conservés.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS maintenances (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                vehicleId INTEGER NOT NULL,
                type TEXT NOT NULL,
                date INTEGER NOT NULL,
                mileage INTEGER NOT NULL,
                cost REAL,
                notes TEXT,
                FOREIGN KEY(vehicleId)
                    REFERENCES vehicles(id)
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS index_maintenances_vehicleId
            ON maintenances(vehicleId)
            """.trimIndent()
        )
    }
}