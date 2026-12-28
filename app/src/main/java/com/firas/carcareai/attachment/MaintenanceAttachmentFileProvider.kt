package com.firas.carcareai.attachment

import androidx.core.content.FileProvider

/**
 * Fournit un accès sécurisé aux pièces jointes
 * conservées dans le stockage interne de l'application.
 *
 * Permet de partager les documents avec des applications
 * externes sans exposer leurs chemins physiques.
 */
class MaintenanceAttachmentFileProvider : FileProvider()