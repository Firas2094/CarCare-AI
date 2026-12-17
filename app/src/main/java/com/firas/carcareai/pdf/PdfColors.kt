package com.firas.carcareai.pdf

import android.graphics.Color

/**
 * Centralise les couleurs utilisées dans
 * les rapports PDF de CarCare AI.
 */
object PdfColors {

    // Couleurs principales du rapport.
    val Primary = Color.rgb(23, 52, 84)
    val Surface = Color.rgb(240, 244, 248)

    // Couleurs des statuts d'entretien.
    val ScheduleOk = Color.rgb(21, 128, 61)
    val ScheduleSoon = Color.rgb(217, 119, 6)
    val ScheduleOverdue = Color.rgb(220, 38, 38)
    val ScheduleUnknown = Color.rgb(100, 116, 139)

    // Couleurs de fond des cartes d'échéances.
    val ScheduleOkBackground = Color.rgb(240, 253, 244)
    val ScheduleSoonBackground = Color.rgb(255, 251, 235)
    val ScheduleOverdueBackground = Color.rgb(254, 242, 242)
    val ScheduleUnknownBackground = Color.rgb(248, 250, 252)

    // Couleurs du pied de page.
    val FooterText = Color.rgb(100, 116, 139)
    val FooterDivider = Color.rgb(203, 213, 225)
}