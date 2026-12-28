package com.firas.carcareai.data.repository

import android.util.Log
import com.firas.carcareai.core.model.MaintenanceAttachment
import com.firas.carcareai.data.local.dao.MaintenanceAttachmentDao
import com.firas.carcareai.data.local.storage.MaintenanceAttachmentStorage
import com.firas.carcareai.data.mapper.toDomain
import com.firas.carcareai.data.mapper.toEntity
import com.firas.carcareai.domain.repository.MaintenanceAttachmentRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.InputStream
import kotlinx.coroutines.CancellationException

/**
 * Implémentation du repository des pièces jointes.
 *
 * Coordonne la persistance des métadonnées dans Room
 * et le stockage physique des documents.
 */
class MaintenanceAttachmentRepositoryImpl(
    private val attachmentDao: MaintenanceAttachmentDao,
    private val attachmentStorage: MaintenanceAttachmentStorage
) : MaintenanceAttachmentRepository {

    companion object {

        private const val TAG = "AttachmentRepository"

        // Synchronise les opérations sur les pièces jointes
        // au sein du processus de l'application.
        private val attachmentMutex = Mutex()
    }

    /**
     * Observe les pièces jointes d'un entretien
     * et convertit les entités en modèles métier.
     */
    override fun getAttachmentsByMaintenance(
        maintenanceId: Long
    ): Flow<List<MaintenanceAttachment>> {

        return attachmentDao
            .getAttachmentsByMaintenance(maintenanceId)
            .map { attachments ->
                attachments.map { it.toDomain() }
            }
    }

    /**
     * Récupère une pièce jointe par son identifiant.
     */
    override suspend fun getAttachmentById(
        id: Long
    ): MaintenanceAttachment? {

        return attachmentDao
            .getAttachmentById(id)
            ?.toDomain()
    }

    /**
     * Copie le document dans le stockage interne
     * puis enregistre ses métadonnées dans Room.
     *
     * En cas d'échec de l'enregistrement en base,
     * tente de supprimer le fichier déjà copié.
     */
    override suspend fun addAttachment(
        maintenanceId: Long,
        fileName: String,
        mimeType: String,
        inputStream: InputStream
    ): Long = attachmentMutex.withLock {

        // Copie physique du document.
        val storedFile = attachmentStorage.saveAttachment(
            inputStream = inputStream,
            mimeType = mimeType
        )

        // Termine l'enregistrement ou son nettoyage,
        // même si la coroutine est annulée après la copie.
        withContext(NonCancellable) {

            try {

                // Construction du modèle métier.
                val attachment = MaintenanceAttachment(
                    maintenanceId = maintenanceId,
                    fileName = fileName,
                    storedFileName = storedFile.storedFileName,
                    mimeType = mimeType,
                    sizeBytes = storedFile.sizeBytes
                )

                // Enregistrement des métadonnées.
                attachmentDao.addAttachment(
                    attachment.toEntity()
                )

            } catch (exception: Exception) {

                // Nettoie le fichier si l'enregistrement échoue.
                deletePhysicalFile(
                    storedFile.storedFileName
                )

                throw exception
            }
        }
    }

    /**
     * Supprime les métadonnées d'une pièce jointe
     * puis son fichier physique.
     */
    override suspend fun deleteAttachment(
        id: Long
    ) {

        attachmentMutex.withLock {

            // Récupère la pièce jointe avant sa suppression.
            val attachment = attachmentDao
                .getAttachmentById(id)
                ?: return@withLock

            withContext(NonCancellable) {

                // Supprime d'abord les métadonnées.
                attachmentDao.deleteAttachment(attachment)

                // Supprime ensuite le document physique.
                deletePhysicalFile(
                    attachment.storedFileName
                )
            }
        }
    }

    /**
     * Tente de supprimer un fichier physique.
     *
     * @return true si le fichier est supprimé
     * ou s'il n'existe déjà plus.
     */
    private suspend fun deletePhysicalFile(
        storedFileName: String
    ): Boolean {

        return try {

            val deleted = attachmentStorage.deleteAttachment(
                storedFileName
            )

            if (!deleted) {
                Log.w(TAG, "Impossible de supprimer la pièce jointe.")
            }

            deleted

        } catch (exception: CancellationException) {

            // Respecte l'annulation de la coroutine.
            throw exception

        } catch (exception: Exception) {
            Log.e(TAG, "Erreur pendant la suppression physique.", exception)

            false
        }
    }

    /**
     * Identifie et supprime les fichiers orphelins.
     *
     * Compare les fichiers du stockage interne
     * avec les noms référencés dans Room.
     */
    override suspend fun cleanupOrphanAttachments(): Int =
        attachmentMutex.withLock {

            // Récupère les fichiers référencés dans Room.
            val referencedFileNames = attachmentDao
                .getAllStoredFileNames()
                .toSet()

            // Récupère les fichiers physiques.
            val storedFileNames =
                attachmentStorage.getStoredFileNames()

            // Identifie les fichiers non référencés.
            val orphanFileNames = storedFileNames.filterNot {
                it in referencedFileNames
            }

            var deletedCount = 0

            // Supprime uniquement les fichiers orphelins.
            orphanFileNames.forEach { fileName ->

                if (deletePhysicalFile(fileName)) {
                    deletedCount++
                }
            }

            deletedCount
        }
}