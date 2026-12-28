package com.firas.carcareai.domain.usecase.maintenanceattachment

import com.firas.carcareai.domain.repository.MaintenanceAttachmentRepository
import kotlinx.coroutines.CancellationException

/**
 * Nettoie les fichiers de pièces jointes
 * qui ne sont plus référencés dans la base de données.
 */
class CleanupOrphanAttachmentsUseCase(
    private val repository: MaintenanceAttachmentRepository
) {

    /**
     * Exécute le nettoyage et retourne
     * le nombre de fichiers traités.
     */
    suspend operator fun invoke(): Int {
        return repository.cleanupOrphanAttachments()
    }

    /**
     * Tente le nettoyage sans interrompre
     * une opération métier déjà terminée.
     *
     * Respecte l'annulation des coroutines.
     */
    suspend fun tryCleanup(): Result<Int> {

        return try {
            Result.success(invoke())

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}