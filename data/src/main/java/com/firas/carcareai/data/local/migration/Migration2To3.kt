package com.firas.carcareai.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration de la version 2 vers la version 3.
 *
 * Ajoute la table des intervalles personnalisés.
 *
 * Chaque véhicule peut définir ses propres
 * intervalles d'entretien :
 * - En kilomètres
 * - En mois
 * - Ou les deux
 *
 * Les véhicules et entretiens existants sont conservés.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS maintenance_intervals (
                vehicleId INTEGER NOT NULL,
                type TEXT NOT NULL,
                intervalKm INTEGER,
                intervalMonths INTEGER,
                PRIMARY KEY(vehicleId, type),
                FOREIGN KEY(vehicleId)
                    REFERENCES vehicles(id)
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS index_maintenance_intervals_vehicleId
            ON maintenance_intervals(vehicleId)
            """.trimIndent()
        )
    }
}