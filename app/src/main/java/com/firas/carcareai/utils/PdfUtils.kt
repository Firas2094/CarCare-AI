package com.firas.carcareai.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Type MIME des documents PDF.
private const val PDF_MIME_TYPE = "application/pdf"

// Suffixe de l'autorité déclarée dans AndroidManifest.xml.
private const val FILE_PROVIDER_SUFFIX = ".fileprovider"

/**
 * Génère des URI sécurisés permettant d'accéder au fichier PDF.
 *
 * @param context Contexte de l'application.
 * @param file Fichier PDF à exposer.
 * @return URI sécurisé du fichier.
 */
private fun getPdfUri(
    context: Context,
    file: File
): Uri {
    return FileProvider.getUriForFile(
        context,
        context.packageName + FILE_PROVIDER_SUFFIX,
        file
    )
}

/**
 * Ouvre un document PDF avec une application compatible.
 *
 * @param context Contexte Android.
 * @param file Fichier PDF à ouvrir.
 * @return True si l'activité a été lancée, false sinon.
 */
fun openPdf(
    context: Context,
    file: File
): Boolean {

    val uri = getPdfUri(context, file)

    val intent = Intent(Intent.ACTION_VIEW).apply {

        setDataAndType(uri, PDF_MIME_TYPE)

        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    return launchPdfIntent(context, intent)
}

/**
 * Permet de partager un document PDF avec une autre application.
 *
 * @param context Contexte Android.
 * @param file Fichier PDF à partager.
 * @return True si le partage a été lancé, false sinon.
 */
fun sharePdf(
    context: Context,
    file: File
): Boolean {

    val uri = getPdfUri(context, file)

    val intent = Intent(Intent.ACTION_SEND).apply {

        type = PDF_MIME_TYPE

        putExtra(Intent.EXTRA_STREAM, uri)

        clipData = ClipData.newRawUri(file.name, uri)

        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val chooser = Intent.createChooser(intent, null)

    return launchPdfIntent(context, chooser)
}

/**
 * Lance une activité externe pour ouvrir ou partager un PDF.
 *
 * Gère l'absence d'application compatible.
 *
 * @param context Contexte Android.
 * @param intent Intent à exécuter.
 * @return True si l'activité a été lancée, false sinon.
 */
private fun launchPdfIntent(
    context: Context,
    intent: Intent
): Boolean {

    if (context !is Activity) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    return try {

        context.startActivity(intent)

        true

    } catch (exception: ActivityNotFoundException) {

        false
    }
}