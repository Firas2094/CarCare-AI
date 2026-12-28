package com.firas.carcareai.core.model

/**
 * Représente une pièce jointe associée à un entretien.
 *
 * Seules les métadonnées du document sont enregistrées
 * dans la base de données.
 *
 * Le fichier physique est conservé dans le stockage
 * interne de l'application.
 *
 * @param id Identifiant unique de la pièce jointe.
 * @param maintenanceId Identifiant de l'entretien associé.
 * @param fileName Nom original du fichier.
 * @param storedFileName Nom unique du fichier dans le stockage interne.
 * @param mimeType Type MIME du document.
 * @param sizeBytes Taille du fichier en octets.
 * @param createdAt Date d'ajout de la pièce jointe.
 */
data class MaintenanceAttachment(
    val id: Long = 0,
    val maintenanceId: Long,
    val fileName: String,
    val storedFileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val createdAt: Long = System.currentTimeMillis()
)