package com.firas.carcareai.utils

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import android.app.Activity
import android.content.ClipData
import android.content.Intent
import com.firas.carcareai.R
import android.text.format.Formatter

/**
 * Informations relatives à un document sélectionné.
 *
 * @param fileName Nom original du document.
 * @param mimeType Type MIME du document.
 */
data class AttachmentDocumentInfo(
    val fileName: String,
    val mimeType: String
)

/**
 * Récupère les métadonnées d'un document
 * sélectionné depuis le sélecteur Android.
 *
 * La lecture des informations est effectuée
 * en arrière-plan.
 */
suspend fun getAttachmentDocumentInfo(
    context: Context,
    uri: Uri
): AttachmentDocumentInfo = withContext(Dispatchers.IO) {

    require(uri.scheme == ContentResolver.SCHEME_CONTENT) {
        "URI de document invalide."
    }

    val contentResolver = context.contentResolver

    // Récupère le type MIME du document.
    val mimeType = contentResolver.getType(uri)
        ?: throw IOException(
            "Impossible de déterminer le type du document."
        )

    // Récupère le nom original du document.
    val fileName = contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->

        val nameIndex = cursor.getColumnIndex(
            OpenableColumns.DISPLAY_NAME
        )

        if (nameIndex >= 0 && cursor.moveToFirst()) {
            cursor.getString(nameIndex)
        } else {
            null
        }
    }

    AttachmentDocumentInfo(
        fileName = fileName
            ?.takeIf { it.isNotBlank() }
            ?: "document",
        mimeType = mimeType
    )
}

/**
 * Ouvre un flux de lecture vers le document sélectionné.
 *
 * Le flux doit être fermé par l'appelant.
 * Cette méthode doit être appelée en arrière-plan.
 */
fun openAttachmentInputStream(
    context: Context,
    uri: Uri
): InputStream {

    require(uri.scheme == ContentResolver.SCHEME_CONTENT) {
        "URI de document invalide."
    }

    return context.contentResolver.openInputStream(uri)
        ?: throw IOException(
            "Impossible d'ouvrir le document."
        )
}

/**
 * Ouvre une pièce jointe avec une application compatible.
 *
 * Accorde temporairement une permission de lecture
 * sur l'URI du document.
 */
fun openMaintenanceAttachment(
    context: Context,
    uri: Uri,
    mimeType: String
) {

    val intent = Intent(Intent.ACTION_VIEW).apply {

        setDataAndType(uri, mimeType)

        clipData = ClipData.newRawUri("attachment", uri)

        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    context.startActivity(intent)
}

/**
 * Partage une pièce jointe via le sélecteur Android.
 *
 * Transmet une URI sécurisée avec une autorisation
 * temporaire de lecture.
 */
fun shareMaintenanceAttachment(
    context: Context,
    uri: Uri,
    mimeType: String
) {

    val shareIntent = Intent(Intent.ACTION_SEND).apply {

        type = mimeType

        putExtra(Intent.EXTRA_STREAM, uri)

        clipData = ClipData.newRawUri("attachment", uri)

        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val chooser = Intent.createChooser(
        shareIntent,
        context.getString(
            R.string.maintenance_attachment_share_chooser_title
        )
    ).apply {

        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    context.startActivity(chooser)
}

/**
 * Formate la taille d'un document dans une unité adaptée.
 *
 * Exemple : 250 Ko, 1,5 Mo.
 */
fun formatAttachmentSize(
    context: Context,
    sizeBytes: Long
): String {

    return Formatter.formatShortFileSize(
        context,
        sizeBytes
    )
}