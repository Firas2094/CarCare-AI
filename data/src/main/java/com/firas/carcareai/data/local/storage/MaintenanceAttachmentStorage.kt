package com.firas.carcareai.data.local.storage

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.UUID

/**
 * Gère le stockage physique des pièces jointes d'entretien.
 *
 * Les documents sont conservés dans le stockage interne
 * de l'application, indépendamment de leur emplacement original.
 *
 * Cette classe ne gère pas les métadonnées Room.
 */
class MaintenanceAttachmentStorage (context: Context) {

    companion object {

        private const val ATTACHMENTS_DIRECTORY = "maintenance_attachments"

        // Taille maximale autorisée : 20 Mo.
        private const val MAX_FILE_SIZE_BYTES = 20L * 1024 * 1024

        // Format des noms de fichiers générés en interne.
        private val STORED_FILE_NAME_PATTERN =
            Regex(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-" +
                        "[0-9a-f]{4}-[0-9a-f]{12}\\.(pdf|jpg|png)"
            )
    }

    /**
     * Répertoire permanent des pièces jointes.
     */
    private val attachmentsDirectory = File(
        context.applicationContext.filesDir,
        ATTACHMENTS_DIRECTORY
    )

    /**
     * Informations obtenues après la copie d'un document.
     *
     * @param storedFileName Nom unique généré.
     * @param sizeBytes Taille réelle du fichier copié.
     */
    data class StoredFile(
        val storedFileName: String,
        val sizeBytes: Long
    )

    /**
     * Copie un document dans le stockage interne.
     *
     * Génère un nom unique et contrôle la taille du fichier.
     * Supprime le fichier incomplet en cas d'erreur.
     *
     * Le flux source doit être fermé par l'appelant.
     */
    suspend fun saveAttachment(
        inputStream: InputStream,
        mimeType: String
    ): StoredFile = withContext(Dispatchers.IO) {

        val extension = getFileExtension(mimeType)

        ensureDirectoryExists()

        val storedFileName = "${UUID.randomUUID()}.$extension"
        val destinationFile = File(
            attachmentsDirectory,
            storedFileName
        )

        // Évite tout écrasement accidentel d'un fichier existant.
        if (!destinationFile.createNewFile()) {
            throw IOException("Impossible de créer le fichier.")
        }

        try {

            var totalBytes = 0L
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)

            destinationFile.outputStream().use { outputStream ->

                while (true) {

                    ensureActive()

                    val bytesRead = inputStream.read(buffer)

                    if (bytesRead == -1) break

                    totalBytes += bytesRead

                    if (totalBytes > MAX_FILE_SIZE_BYTES) {
                        throw IOException(
                            "La taille maximale du fichier est dépassée."
                        )
                    }

                    outputStream.write(buffer, 0, bytesRead)
                }
            }

            if (totalBytes == 0L) {
                throw IOException("Le fichier est vide.")
            }

            StoredFile(
                storedFileName = storedFileName,
                sizeBytes = totalBytes
            )

        } catch (exception: Exception) {

            // Évite de conserver un fichier incomplet.
            destinationFile.delete()

            throw exception
        }
    }

    /**
     * Récupère un fichier physique à partir
     * de son nom de stockage.
     *
     * Retourne null si le document n'existe plus.
     */
    suspend fun getAttachmentFile(
        storedFileName: String
    ): File? = withContext(Dispatchers.IO) {

        resolveFile(storedFileName).takeIf { it.isFile }
    }

    /**
     * Supprime physiquement une pièce jointe.
     *
     * Retourne true si le fichier est supprimé
     * ou s'il n'existe déjà plus.
     */
    suspend fun deleteAttachment(
        storedFileName: String
    ): Boolean = withContext(Dispatchers.IO) {

        val file = resolveFile(storedFileName)

        !file.exists() || file.delete()
    }

    /**
     * Vérifie que le répertoire de stockage existe.
     * Le crée si nécessaire.
     */
    private fun ensureDirectoryExists() {

        if (!attachmentsDirectory.isDirectory &&
            !attachmentsDirectory.mkdirs() &&
            !attachmentsDirectory.isDirectory
        ) {
            throw IOException(
                "Impossible de créer le répertoire des pièces jointes."
            )
        }
    }

    /**
     * Vérifie que le nom correspond au format généré
     * par l'application avant de résoudre le fichier.
     *
     * Empêche l'accès à des fichiers situés en dehors
     * du répertoire des pièces jointes via leur nom.
     */
    private fun resolveFile(storedFileName: String): File {

        require(STORED_FILE_NAME_PATTERN.matches(storedFileName)) {
            "Nom de fichier invalide."
        }

        return File(attachmentsDirectory, storedFileName)
    }

    /**
     * Détermine l'extension à partir du type MIME.
     *
     * Seuls les formats autorisés sont acceptés.
     */
    private fun getFileExtension(mimeType: String): String {

        return when (mimeType) {
            "application/pdf" -> "pdf"
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            else -> throw IllegalArgumentException(
                "Type de fichier non supporté."
            )
        }
    }

    /**
     * Récupère les noms des pièces jointes
     * présentes dans le stockage interne.
     *
     * Seuls les fichiers respectant le format
     * de nommage de l'application sont sélectionnés.
     */
    suspend fun getStoredFileNames(): List<String> =
        withContext(Dispatchers.IO) {

            if (!attachmentsDirectory.exists()) {
                return@withContext emptyList()
            }

            val files = attachmentsDirectory.listFiles()
                ?: throw IOException(
                    "Impossible de lire le répertoire des pièces jointes."
                )

            files
                .filter { file ->
                    file.isFile &&
                            STORED_FILE_NAME_PATTERN.matches(file.name)
                }
                .map { it.name }
        }
}