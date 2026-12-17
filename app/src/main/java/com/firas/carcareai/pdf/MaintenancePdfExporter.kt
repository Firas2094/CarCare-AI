package com.firas.carcareai.pdf

import android.content.Context
import com.firas.carcareai.core.model.MaintenanceReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID

/**
 * Gère l'export des rapports d'entretien au format PDF.
 *
 * Responsabilités :
 * - Préparer le répertoire de destination.
 * - Créer le fichier PDF.
 * - Déléguer la génération au MaintenancePdfGenerator.
 * - Supprimer le fichier incomplet en cas d'erreur.
 */
class MaintenancePdfExporter(
    context: Context,
    private val pdfGenerator: MaintenancePdfGenerator
) {

    // Répertoire de cache de l'application.
    private val cacheDirectory = context.applicationContext.cacheDir

    companion object {

        // Répertoire dédié aux rapports d'entretien.
        private const val REPORTS_DIRECTORY = "maintenance_reports"

        // Préfixe des fichiers générés.
        private const val FILE_PREFIX = "maintenance_report_"

        // Extension des documents générés.
        private const val FILE_EXTENSION = ".pdf"
    }

    /**
     * Exporte un rapport d'entretien dans un fichier PDF.
     *
     * Chaque export possède un répertoire unique afin
     * d'éviter l'écrasement d'un rapport précédemment généré.
     *
     * @param report Données du rapport à exporter.
     * @return Fichier PDF généré.
     */
    suspend fun export(report: MaintenanceReport): File =
        withContext(Dispatchers.IO) {

            val directory = getReportsDirectory()

            // Crée un répertoire unique pour chaque export.
            val exportDirectory = File(
                directory,
                UUID.randomUUID().toString()
            )

            check(exportDirectory.mkdir()) {
                "Impossible de créer le répertoire d'export PDF."
            }

            // Crée un fichier identifiable par sa marque et son modèle.
            val file = File(
                exportDirectory,
                buildFileName(report)
            )

            try {

                file.outputStream().use { outputStream ->
                    pdfGenerator.generate(
                        report = report,
                        outputStream = outputStream
                    )
                }

                file

            } catch (exception: Exception) {
                // Supprime les éléments incomplets en cas d'erreur.
                file.delete()
                exportDirectory.delete()

                throw exception
            }
        }

    /**
     * Récupère le répertoire de destination des rapports.
     *
     * Le crée automatiquement s'il n'existe pas.
     *
     * @return Répertoire de stockage des fichiers PDF.
     */
    private fun getReportsDirectory(): File {

        val directory = File(
            cacheDirectory,
            REPORTS_DIRECTORY
        )

        check(directory.isDirectory || directory.mkdirs()) {
            "Impossible de créer le répertoire des rapports PDF."
        }

        return directory
    }

    /**
     * Normalise une valeur pour pouvoir l'utiliser
     * dans le nom d'un fichier.
     *
     * Supprime les caractères spéciaux, remplace les espaces
     * par des underscores et convertit le texte en minuscules.
     *
     * @param value Valeur à normaliser.
     * @return Valeur compatible avec un nom de fichier.
     */
    private fun sanitizeFileName(value: String): String {

        return value
            .trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[^\\p{L}\\p{N}]+"), "_")
            .trim('_')
            .take(50)
            .trimEnd('_')
            .ifBlank { "unknown" }
    }

    /**
     * Construit le nom du rapport PDF à partir
     * de la marque et du modèle du véhicule.
     *
     * @param report Rapport d'entretien à exporter.
     * @return Nom complet du fichier PDF.
     */
    private fun buildFileName(report: MaintenanceReport): String {

        val brand = sanitizeFileName(report.vehicle.brand)
        val model = sanitizeFileName(report.vehicle.model)

        return "$FILE_PREFIX${brand}_${model}$FILE_EXTENSION"
    }
}