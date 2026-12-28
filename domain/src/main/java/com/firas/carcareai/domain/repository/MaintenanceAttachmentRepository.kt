package com.firas.carcareai.domain.repository

import com.firas.carcareai.core.model.MaintenanceAttachment
import kotlinx.coroutines.flow.Flow
import java.io.InputStream

/**
 * Contrat permettant de gérer les pièces jointes
 * associées aux entretiens.
 *
 * Le domaine ne connaît ni Room ni le mécanisme
 * de stockage physique des documents.
 */
interface MaintenanceAttachmentRepository {

    /**
     * Observe les pièces jointes d'un entretien.
     *
     * Chaque ajout ou suppression provoque
     * une nouvelle émission du Flow.
     */
    fun getAttachmentsByMaintenance(
        maintenanceId: Long
    ): Flow<List<MaintenanceAttachment>>

    /**
     * Récupère une pièce jointe par son identifiant.
     */
    suspend fun getAttachmentById(
        id: Long
    ): MaintenanceAttachment?

    /**
     * Ajoute une pièce jointe à un entretien.
     *
     * Assure la conservation du document
     * et l'enregistrement de ses métadonnées.
     *
     * Le flux source doit être fermé par l'appelant.
     *
     * @return Identifiant de la pièce jointe enregistrée.
     */
    suspend fun addAttachment(
        maintenanceId: Long,
        fileName: String,
        mimeType: String,
        inputStream: InputStream
    ): Long

    /**
     * Supprime une pièce jointe ainsi que
     * son fichier physique associé.
     */
    suspend fun deleteAttachment(
        id: Long
    )

    /**
     * Supprime les fichiers physiques qui ne sont
     * plus référencés dans la base de données.
     *
     * @return Nombre de fichiers supprimés ou déjà absents.
     */
    suspend fun cleanupOrphanAttachments(): Int
}