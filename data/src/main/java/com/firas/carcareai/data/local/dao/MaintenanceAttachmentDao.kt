package com.firas.carcareai.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.firas.carcareai.data.local.entity.MaintenanceAttachmentEntity
import kotlinx.coroutines.flow.Flow

/**
 * Permet de gérer les pièces jointes
 * des entretiens dans la base Room.
 */
@Dao
interface MaintenanceAttachmentDao {

    /**
     * Observe les pièces jointes associées à un entretien.
     *
     * Les documents les plus récents sont affichés en premier.
     */
    @Query(
        """
        SELECT * FROM maintenance_attachments
        WHERE maintenanceId = :maintenanceId
        ORDER BY createdAt DESC, id DESC
        """
    )
    fun getAttachmentsByMaintenance(
        maintenanceId: Long
    ): Flow<List<MaintenanceAttachmentEntity>>

    /**
     * Récupère une pièce jointe par son identifiant.
     */
    @Query(
        """
        SELECT * FROM maintenance_attachments
        WHERE id = :id
        """
    )
    suspend fun getAttachmentById(
        id: Long
    ): MaintenanceAttachmentEntity?

    /**
     * Enregistre une nouvelle pièce jointe
     * et retourne son identifiant généré.
     */
    @Insert
    suspend fun addAttachment(
        attachment: MaintenanceAttachmentEntity
    ): Long

    /**
     * Supprime les métadonnées d'une pièce jointe.
     *
     * La suppression du fichier physique est gérée
     * séparément par la couche data.
     */
    @Delete
    suspend fun deleteAttachment(
        attachment: MaintenanceAttachmentEntity
    )

    /**
     * Récupère les noms des fichiers référencés en base.
     *
     * Permet d'identifier les fichiers orphelins
     * présents dans le stockage interne.
     */
    @Query("SELECT storedFileName FROM maintenance_attachments")
    suspend fun getAllStoredFileNames(): List<String>
}