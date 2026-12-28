package com.firas.carcareai.attachment

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.firas.carcareai.core.model.MaintenanceAttachment
import com.firas.carcareai.data.local.storage.MaintenanceAttachmentStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Génère des URI sécurisées pour les pièces jointes.
 *
 * Réutilise le gestionnaire de stockage afin de retrouver
 * les documents sans dupliquer la gestion des chemins.
 */
class MaintenanceAttachmentUriProvider(
    context: Context,
    private val attachmentStorage: MaintenanceAttachmentStorage
) {

    private val applicationContext = context.applicationContext

    /**
     * Génère une URI permettant d'accéder
     * à une pièce jointe depuis une application externe.
     *
     * Conserve le nom original du document pour le partage.
     */
    suspend fun getUri(
        attachment: MaintenanceAttachment
    ): Uri = withContext(Dispatchers.IO) {

        val file = attachmentStorage.getAttachmentFile(
            attachment.storedFileName
        ) ?: throw IOException(
            "Le fichier de la pièce jointe est introuvable."
        )

        FileProvider.getUriForFile(
            applicationContext,
            "${applicationContext.packageName}.maintenance.attachments",
            file,
            attachment.fileName
        )
    }
}