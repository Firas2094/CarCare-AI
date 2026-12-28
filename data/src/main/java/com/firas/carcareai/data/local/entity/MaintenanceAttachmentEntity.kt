package com.firas.carcareai.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Représente une pièce jointe d'entretien
 * enregistrée dans la base de données Room.
 *
 * Chaque pièce jointe appartient à un entretien.
 *
 * La suppression d'un entretien entraîne automatiquement
 * la suppression de ses pièces jointes dans la base.
 */
@Entity(
    tableName = "maintenance_attachments",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceEntity::class,
            parentColumns = ["id"],
            childColumns = ["maintenanceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("maintenanceId"),
        Index(value = ["storedFileName"], unique = true)
    ]
)
data class MaintenanceAttachmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val maintenanceId: Long,
    val fileName: String,
    val storedFileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val createdAt: Long
)
