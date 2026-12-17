package com.firas.carcareai.pdf

import androidx.core.content.FileProvider

/**
 * Fournit un accès sécurisé aux rapports PDF
 * générés par l'application.
 *
 * Permet de partager les fichiers avec des applications
 * externes sans exposer leur chemin physique.
 */
class MaintenancePdfFileProvider : FileProvider()