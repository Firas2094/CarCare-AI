package com.firas.carcareai.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration de la version 4 vers la version 5.
 *
 * Ajoute la table des pièces jointes d'entretien.
 *
 * Chaque entretien peut être associé à plusieurs documents.
 *
 * Les véhicules, entretiens et intervalles personnalisés
 * existants sont conservés.
 */
val MIGRATION_4_5 = object : Migration(4, 5) {

    override fun migrate(db: SupportSQLiteDatabase) {

        // Création de la table des pièces jointes.
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS maintenance_attachments (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                maintenanceId INTEGER NOT NULL,
                fileName TEXT NOT NULL,
                storedFileName TEXT NOT NULL,
                mimeType TEXT NOT NULL,
                sizeBytes INTEGER NOT NULL,
                createdAt INTEGER NOT NULL,
                FOREIGN KEY(maintenanceId)
                    REFERENCES maintenances(id)
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // Optimise la recherche des pièces jointes par entretien.
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS
                index_maintenance_attachments_maintenanceId
            ON maintenance_attachments(maintenanceId)
            """.trimIndent()
        )

        // Garantit l'unicité des noms de stockage.
        db.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS
                index_maintenance_attachments_storedFileName
            ON maintenance_attachments(storedFileName)
            """.trimIndent()
        )
    }
}