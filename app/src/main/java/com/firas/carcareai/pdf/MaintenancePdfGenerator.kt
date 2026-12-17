package com.firas.carcareai.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.graphics.withSave
import com.firas.carcareai.R
import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.core.model.MaintenanceReport
import com.firas.carcareai.core.model.MaintenanceSchedule
import com.firas.carcareai.core.model.MaintenanceStatus
import com.firas.carcareai.core.model.Vehicle
import com.firas.carcareai.core.model.toFrenchLabel
import com.firas.carcareai.utils.formatCostFromCents
import com.firas.carcareai.utils.formatDate
import com.firas.carcareai.utils.toFrenchLabel
import java.io.OutputStream
import com.firas.carcareai.utils.formatMileage

/**
 * Génère un rapport PDF à partir des données
 * d'entretien d'un véhicule.
 *
 * Utilise les API natives Android sans dépendance externe.
 */
class MaintenancePdfGenerator(context: Context) {

    /**
     * Ressources utilisées pour récupérer les libellés
     * dans la langue configurée.
     */
    private val resources = context.resources

    companion object {

        // Dimensions d'une page A4 en points PDF.
        private const val PAGE_WIDTH = 595
        private const val PAGE_HEIGHT = 842

        // Marge intérieure du document.
        private const val PAGE_MARGIN = 40f

        // Tailles des textes.
        private const val TITLE_TEXT_SIZE = 24f
        private const val SUBTITLE_TEXT_SIZE = 14f

        // Tailles des textes des sections du rapport.
        private const val SECTION_TITLE_TEXT_SIZE = 16f
        private const val LABEL_TEXT_SIZE = 10f
        private const val VALUE_TEXT_SIZE = 12f

        // Espacements entre les informations.
        private const val SECTION_SPACING = 24f
        private const val INFORMATION_ROW_HEIGHT = 42f

        // Dimensions des cartes de statistiques.
        private const val STAT_CARD_HEIGHT = 65f
        private const val STAT_CARD_SPACING = 12f
        private const val STAT_CARD_RADIUS = 8f
        private const val STAT_VALUE_TEXT_SIZE = 18f

        // Dimensions du tableau des entretiens.
        private const val TABLE_HEADER_HEIGHT = 28f
        private const val TABLE_ROW_HEIGHT = 29f
        private const val TABLE_CELL_PADDING = 6f
        private const val TABLE_TEXT_SIZE = 9f

        // Largeurs des colonnes du tableau.
        private const val DATE_COLUMN_WIDTH = 68f
        private const val TYPE_COLUMN_WIDTH = 91f
        private const val MILEAGE_COLUMN_WIDTH = 72f
        private const val GARAGE_COLUMN_WIDTH = 73f
        private const val COST_COLUMN_WIDTH = 70f
        private const val NOTES_COLUMN_WIDTH = 141f

        // Espace réservé au pied de page.
        private const val FOOTER_RESERVED_HEIGHT = 40f

        // Limite verticale de la zone de contenu.
        private const val CONTENT_BOTTOM = PAGE_HEIGHT - PAGE_MARGIN - FOOTER_RESERVED_HEIGHT

        // Dimensions des cartes d'échéances.
        private const val SCHEDULE_CARD_HEIGHT = 72f
        private const val SCHEDULE_CARD_SPACING = 10f
        private const val SCHEDULE_CARD_RADIUS = 6f
        private const val SCHEDULE_CARD_PADDING = 12f
        private const val SCHEDULE_STATUS_BAR_WIDTH = 4f
        private const val SCHEDULE_TITLE_TEXT_SIZE = 12f
        private const val SCHEDULE_TEXT_SIZE = 10f

        private const val SCHEDULE_LINE_HEIGHT = 16f

        // Position verticale du contenu des pages de continuation.
        private const val PAGE_CONTENT_START_Y = 150f

        // Dimensions du pied de page.
        private const val FOOTER_TEXT_SIZE = 9f
        private const val FOOTER_DIVIDER_HEIGHT = 0.5f
        private const val FOOTER_TEXT_SPACING = 16f
    }

    /**
     * Génère le rapport PDF dans le flux de sortie fourni.
     *
     * Gère automatiquement la création de nouvelles pages
     * lorsque le contenu dépasse l'espace disponible.
     *
     * @param report Données du rapport d'entretien.
     * @param outputStream Flux de destination du document.
     */
    fun generate(
        report: MaintenanceReport,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()

        try {
            val session = PdfPageSession(document, report)

            try {
                session.openNextPage()

                session.currentY = drawVehicleInformation(
                    canvas = session.canvas,
                    vehicle = report.vehicle,
                    startY = session.currentY
                )
                session.currentY = drawFinancialSummary(
                    canvas = session.canvas,
                    report = report,
                    startY = session.currentY
                )

                drawMaintenanceHistory(session, report.maintenances)
                drawSchedules(session, report.schedules)

            } finally {
                session.finishCurrentPage()
            }

            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    /**
     * Centralise le cycle de vie des pages, leur numérotation
     * et la position verticale du contenu.
     * Une session est créée pour chaque génération du PDF.
     */
    private inner class PdfPageSession(
        private val document: PdfDocument,
        private val report: MaintenanceReport
    ) {
        private var page: PdfDocument.Page? = null
        private var pageNumber = 0

        // Date de génération formatée une seule fois par rapport.
        private val footerDateText = resources.getString(
            R.string.pdf_footer_generated_at,
            formatDate(report.generatedAt)
        )

        var currentY = PAGE_CONTENT_START_Y

        val canvas: Canvas
            get() = checkNotNull(page).canvas

        /** Termine la page précédente et ouvre la suivante avec son en-tête. */
        fun openNextPage() {
            finishCurrentPage()
            pageNumber++
            page = startNewPage(document, pageNumber)
            currentY = PAGE_CONTENT_START_Y
            drawHeader(canvas, report)
        }

        /** Dessine le pied de page et termine la page active, si elle existe. */
        fun finishCurrentPage() {
            val currentPage = page ?: return

            try {
                drawFooter(currentPage.canvas, footerDateText, pageNumber)
            } finally {
                document.finishPage(currentPage)
                page = null
            }
        }
    }

    /**
     * Dessine l'historique et gère la pagination du tableau.
     * Les longues notes sont réparties sur plusieurs pages si nécessaire.
     */
    private fun drawMaintenanceHistory(
        session: PdfPageSession,
        maintenances: List<Maintenance>
    ) {
        session.currentY = drawSectionTitle(
            session.canvas, "Historique des entretiens", session.currentY
        )

        if (maintenances.isEmpty()) {
            session.currentY = drawEmptyMessage(
                session.canvas, "Aucun entretien à afficher.", session.currentY
            )
            return
        }

        session.currentY = drawMaintenanceTableHeader(session.canvas, session.currentY)

        // Répète le titre et l'en-tête du tableau sur chaque page de continuation.
        fun openNextMaintenancePage() {
            session.openNextPage()
            session.currentY = drawSectionTitle(
                session.canvas,
                resources.getString(R.string.pdf_maintenance_history_continued),
                session.currentY
            )
            session.currentY = drawMaintenanceTableHeader(session.canvas, session.currentY)
        }

        maintenances.forEachIndexed { index, maintenance ->
            // Prépare une seule fois les valeurs et la mise en page des notes.
            val columns = buildMaintenanceColumns(maintenance)
            val notesLayout = buildMaintenanceNotesLayout(maintenance.notes)
            val rowHeight = calculateMaintenanceRowHeight(notesLayout)

            if (!hasEnoughSpace(session.currentY, rowHeight)) {
                openNextMaintenancePage()
            }

            // Cas courant : la ligne entière tient sur la page, sans parcourir les notes.
            if (hasEnoughSpace(session.currentY, rowHeight)) {
                session.currentY = drawMaintenanceRow(
                    canvas = session.canvas,
                    columns = columns,
                    startY = session.currentY,
                    index = index,
                    notesLayout = notesLayout,
                    rowHeight = rowHeight
                )
                return@forEachIndexed
            }

            // Cas particulier : les notes sont trop longues pour une page entière.
            var firstLine = 0
            while (firstLine < notesLayout.lineCount) {
                val endLineExclusive = findLastFittingNotesLine(
                    notesLayout = notesLayout,
                    firstLine = firstLine,
                    availableHeight = CONTENT_BOTTOM - session.currentY
                )

                check(endLineExclusive > firstLine) {
                    "Espace insuffisant pour afficher une ligne de notes."
                }

                session.currentY = drawMaintenanceRow(
                    canvas = session.canvas,
                    columns = columns,
                    startY = session.currentY,
                    index = index,
                    notesLayout = notesLayout,
                    rowHeight = calculateMaintenanceRowHeight(
                        notesLayout, firstLine, endLineExclusive
                    ),
                    firstLine = firstLine,
                    endLineExclusive = endLineExclusive
                )

                firstLine = endLineExclusive
                if (firstLine < notesLayout.lineCount) {
                    openNextMaintenancePage()
                }
            }
        }
    }

    /** Dessine les échéances en calculant chaque carte une seule fois. */
    private fun drawSchedules(
        session: PdfPageSession,
        schedules: List<MaintenanceSchedule>
    ) {
        session.currentY += SECTION_SPACING

        val sectionTitle = resources.getString(R.string.pdf_schedule_title)

        if (schedules.isEmpty()) {
            if (!hasEnoughSpace(session.currentY, 2 * SECTION_SPACING)) {
                session.openNextPage()
            }
            session.currentY = drawSectionTitle(session.canvas, sectionTitle, session.currentY)
            session.currentY = drawEmptyMessage(
                session.canvas,
                resources.getString(R.string.pdf_schedule_empty),
                session.currentY,
                baselineOffset = VALUE_TEXT_SIZE
            )
            return
        }

        val continuedTitle = resources.getString(R.string.pdf_schedule_title_continued)

        schedules.forEachIndexed { index, schedule ->
            val details = buildScheduleDetails(schedule)
            val cardHeight = calculateScheduleCardHeight(details)

            // Le titre doit rester sur la même page que la première carte.
            if (index == 0) {
                if (!hasEnoughSpace(session.currentY, SECTION_SPACING + cardHeight)) {
                    session.openNextPage()
                }
                session.currentY = drawSectionTitle(session.canvas, sectionTitle, session.currentY)
            }

            if (!hasEnoughSpace(session.currentY, cardHeight)) {
                session.openNextPage()
                session.currentY = drawSectionTitle(
                    session.canvas, continuedTitle, session.currentY
                )
            }

            session.currentY = drawMaintenanceScheduleCard(
                canvas = session.canvas,
                schedule = schedule,
                details = details,
                startY = session.currentY,
                cardHeight = cardHeight
            )
        }
    }

    /**
     * Dessine l'en-tête du rapport PDF.
     *
     * @param canvas Surface de dessin de la page.
     * @param report Données du rapport d'entretien.
     */
    private fun drawHeader(
        canvas: Canvas,
        report: MaintenanceReport
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PdfColors.Primary
            textSize = TITLE_TEXT_SIZE
            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )
        }

        canvas.drawText(
            "CarCare AI",
            PAGE_MARGIN,
            60f,
            paint
        )

        paint.apply {
            color = Color.DKGRAY
            textSize = SUBTITLE_TEXT_SIZE
            typeface = Typeface.DEFAULT
        }

        canvas.drawText(
            "Rapport d'entretien du véhicule",
            PAGE_MARGIN,
            85f,
            paint
        )

        canvas.drawText(
            "${report.vehicle.brand} ${report.vehicle.model}",
            PAGE_MARGIN,
            110f,
            paint
        )
    }

    /**
     * Dessine les informations générales du véhicule.
     *
     * @param canvas Surface de dessin de la page.
     * @param vehicle Véhicule concerné par le rapport.
     * @param startY Position verticale de début de la section.
     * @return Position verticale disponible pour la section suivante.
     */
    private fun drawVehicleInformation(
        canvas: Canvas,
        vehicle: Vehicle,
        startY: Float
    ): Float {

        var currentY = drawSectionTitle(canvas, "Informations du véhicule", startY)

        // Calcule la largeur disponible pour chaque colonne.
        val columnWidth = (PAGE_WIDTH - 2 * PAGE_MARGIN) / 2f
        val leftX = PAGE_MARGIN
        val rightX = PAGE_MARGIN + columnWidth

        drawInformationField(
            canvas, "Marque", vehicle.brand, leftX, currentY
        )

        drawInformationField(
            canvas, "Modèle", vehicle.model, rightX, currentY
        )

        currentY += INFORMATION_ROW_HEIGHT

        drawInformationField(
            canvas, "Année", vehicle.year.toString(), leftX, currentY
        )

        drawInformationField(
            canvas, "Kilométrage", "${formatMileage(vehicle.mileage.toLong())} km", rightX, currentY
        )

        currentY += INFORMATION_ROW_HEIGHT

        drawInformationField(
            canvas,
            "Carburant", vehicle.fuelType.toFrenchLabel(),
            leftX,
            currentY
        )

        drawInformationField(
            canvas,
            "Immatriculation",
            vehicle.licensePlate?.takeIf { it.isNotBlank() } ?: "Non renseignée",
            rightX,
            currentY
        )

        return currentY + INFORMATION_ROW_HEIGHT
    }

    /**
     * Dessine une information composée d'un libellé
     * et de sa valeur.
     *
     * @param canvas Surface de dessin.
     * @param label Libellé de l'information.
     * @param value Valeur de l'information.
     * @param x Position horizontale.
     * @param y Position verticale.
     */
    private fun drawInformationField(
        canvas: Canvas,
        label: String,
        value: String,
        x: Float,
        y: Float
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = LABEL_TEXT_SIZE
            typeface = Typeface.DEFAULT
        }

        canvas.drawText(label, x, y, paint)

        paint.apply {
            color = Color.BLACK
            textSize = VALUE_TEXT_SIZE
            typeface = Typeface.DEFAULT_BOLD
        }

        canvas.drawText(value, x, y + 16f, paint)
    }

    /**
     * Dessine la synthèse financière du rapport d'entretien.
     *
     * @param canvas Surface de dessin de la page.
     * @param report Données du rapport d'entretien.
     * @param startY Position verticale de début de la section.
     * @return Position verticale disponible pour la section suivante.
     */
    private fun drawFinancialSummary(
        canvas: Canvas,
        report: MaintenanceReport,
        startY: Float
    ): Float {

        val cardY = drawSectionTitle(canvas, "Synthèse financière", startY)
        val statistics = listOf(
            "Entretiens" to report.totalMaintenanceCount.toString(),
            "Coût total" to formatCostFromCents(report.totalCostCents),
            "Coût moyen" to (report.averageCostCents?.let { formatCostFromCents(it) }
                ?: "Non renseigné")
        )
        val availableWidth = PAGE_WIDTH - 2 * PAGE_MARGIN
        val cardWidth = (availableWidth - (statistics.size - 1) * STAT_CARD_SPACING) /
                statistics.size

        statistics.forEachIndexed { index, (label, value) ->
            drawStatisticCard(
                canvas = canvas,
                label = label,
                value = value,
                x = PAGE_MARGIN + index * (cardWidth + STAT_CARD_SPACING),
                y = cardY,
                width = cardWidth
            )
        }

        return cardY + STAT_CARD_HEIGHT + SECTION_SPACING
    }

    /**
     * Dessine une carte contenant un indicateur statistique.
     *
     * @param canvas Surface de dessin.
     * @param label Libellé de l'indicateur.
     * @param value Valeur de l'indicateur.
     * @param x Position horizontale de la carte.
     * @param y Position verticale de la carte.
     * @param width Largeur de la carte.
     */
    private fun drawStatisticCard(
        canvas: Canvas,
        label: String,
        value: String,
        x: Float,
        y: Float,
        width: Float
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PdfColors.Surface
            style = Paint.Style.FILL
        }

        // Dessine le fond arrondi de la carte.
        canvas.drawRoundRect(
            x,
            y,
            x + width,
            y + STAT_CARD_HEIGHT,
            STAT_CARD_RADIUS,
            STAT_CARD_RADIUS,
            paint
        )

        val centerX = x + width / 2f

        // Dessine le libellé de l'indicateur.
        paint.apply {
            color = Color.DKGRAY
            textSize = LABEL_TEXT_SIZE
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(
            label,
            centerX,
            y + 20f,
            paint
        )

        // Dessine la valeur de l'indicateur.
        paint.apply {
            color = PdfColors.Primary
            textSize = STAT_VALUE_TEXT_SIZE
            typeface = Typeface.DEFAULT_BOLD
        }

        // Adapte la taille du texte à la largeur disponible.
        val availableTextWidth = width - 16f
        val textWidth = paint.measureText(value)

        if (textWidth > availableTextWidth) {
            paint.textSize *= availableTextWidth / textWidth
        }

        canvas.drawText(
            value,
            centerX,
            y + 45f,
            paint
        )
    }

    /**
     * Dessine l'en-tête du tableau des entretiens.
     *
     * @param canvas Surface de dessin de la page.
     * @param startY Position verticale de début du tableau.
     * @return Position verticale de la première ligne.
     */
    private fun drawMaintenanceTableHeader(
        canvas: Canvas,
        startY: Float
    ): Float {

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PdfColors.Primary
            style = Paint.Style.FILL
        }

        canvas.drawRoundRect(
            PAGE_MARGIN,
            startY,
            PAGE_WIDTH - PAGE_MARGIN,
            startY + TABLE_HEADER_HEIGHT,
            3f,
            3f,
            paint
        )

        paint.apply {
            color = Color.WHITE
            textSize = TABLE_TEXT_SIZE
            typeface = Typeface.DEFAULT_BOLD
        }

        val columns = listOf(
            resources.getString(R.string.pdf_column_date) to DATE_COLUMN_WIDTH,
            resources.getString(R.string.pdf_column_maintenance) to TYPE_COLUMN_WIDTH,
            resources.getString(R.string.pdf_column_mileage) to MILEAGE_COLUMN_WIDTH,
            resources.getString(R.string.pdf_column_garage) to GARAGE_COLUMN_WIDTH,
            resources.getString(R.string.pdf_column_cost) to COST_COLUMN_WIDTH,
            resources.getString(R.string.pdf_column_notes) to NOTES_COLUMN_WIDTH
        )

        drawTableCells(canvas, columns, startY + 18f, paint)

        return startY + TABLE_HEADER_HEIGHT
    }

    /**
     * Dessine les cellules dans l'ordre et retourne la position de la colonne suivante.
     * Réutilise le même TextPaint pour toutes les cellules.
     */
    private fun drawTableCells(
        canvas: Canvas,
        columns: List<Pair<String, Float>>,
        y: Float,
        paint: TextPaint
    ): Float {
        var currentX = PAGE_MARGIN
        for ((value, width) in columns) {
            drawTableCell(canvas, value, currentX, y, width, paint)
            currentX += width
        }
        return currentX
    }

    /**
     * Dessine le contenu d'une cellule du tableau.
     *
     * Tronque le texte lorsqu'il dépasse la largeur disponible.
     *
     * @param canvas Surface de dessin.
     * @param value Contenu de la cellule.
     * @param x Position horizontale de la cellule.
     * @param y Position verticale du texte.
     * @param width Largeur de la cellule.
     * @param paint Style du texte.
     */
    private fun drawTableCell(
        canvas: Canvas,
        value: String,
        x: Float,
        y: Float,
        width: Float,
        paint: TextPaint
    ) {
        val availableWidth = width - 2 * TABLE_CELL_PADDING

        val displayedValue = TextUtils.ellipsize(
            value,
            paint,
            availableWidth,
            TextUtils.TruncateAt.END
        ).toString()

        canvas.drawText(
            displayedValue,
            x + TABLE_CELL_PADDING,
            y,
            paint
        )
    }

    /** Prépare les cellules fixes d'un entretien, réutilisées sur les pages suivantes. */
    private fun buildMaintenanceColumns(maintenance: Maintenance): List<Pair<String, Float>> {
        return listOf(
            formatDate(maintenance.date) to DATE_COLUMN_WIDTH,

            maintenance.type.toFrenchLabel() to TYPE_COLUMN_WIDTH,

            "${formatMileage(maintenance.mileage.toLong())} km" to MILEAGE_COLUMN_WIDTH,

            (maintenance.garageName
                ?.takeIf { it.isNotBlank() } ?: "—") to GARAGE_COLUMN_WIDTH,

            (maintenance.costCents?.let {
                formatCostFromCents(it)
            } ?: "—") to COST_COLUMN_WIDTH
        )
    }

    /**
     * Dessine une ligne du tableau des entretiens.
     *
     * @param canvas Surface de dessin de la page.
     * @param columns Valeurs et largeurs des cellules fixes.
     * @param startY Position verticale de la ligne.
     * @param index Index de l'entretien dans le tableau.
     * @return Position verticale de la ligne suivante.
     * @param notesLayout Mise en page des notes de l'entretien.
     * @param rowHeight Hauteur déjà calculée de la ligne affichée.
     * @param firstLine Première ligne des notes à afficher.
     * @param endLineExclusive Index de fin exclu des notes.
     */
    private fun drawMaintenanceRow(
        canvas: Canvas,
        columns: List<Pair<String, Float>>,
        startY: Float,
        index: Int,
        notesLayout: StaticLayout,
        rowHeight: Float,
        firstLine: Int = 0,
        endLineExclusive: Int = notesLayout.lineCount
    ): Float {

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (index % 2 == 0) {
                PdfColors.Surface
            } else {
                Color.WHITE
            }

            style = Paint.Style.FILL
        }

        // Dessine le fond de la ligne.
        canvas.drawRect(
            PAGE_MARGIN,
            startY,
            PAGE_WIDTH - PAGE_MARGIN,
            startY + rowHeight,
            paint
        )

        paint.apply {
            color = Color.DKGRAY
            textSize = TABLE_TEXT_SIZE
            typeface = Typeface.DEFAULT
        }

        val currentX = drawTableCells(canvas, columns, startY + 18f, paint)

        // Calcule les limites verticales des notes à afficher.
        val top = notesLayout.getLineTop(firstLine)

        val bottom = notesLayout.getLineBottom(
            endLineExclusive - 1
        )
        val textHeight = (bottom - top).toFloat()

        // Dessine les lignes sélectionnées dans la colonne Notes.
        canvas.withSave {

            translate(
                currentX + TABLE_CELL_PADDING,
                startY + TABLE_CELL_PADDING
            )

            // Limite le dessin à la partie des notes sélectionnée.
            clipRect(
                0f,
                0f,
                notesLayout.width.toFloat(),
                textHeight
            )

            translate(0f, -top.toFloat())

            notesLayout.draw(this)
        }

        return startY + rowHeight
    }

    /**
     * Crée une nouvelle page du document PDF.
     *
     * @param document Document PDF en cours de génération.
     * @param pageNumber Numéro de la nouvelle page.
     * @return Nouvelle page du document.
     */
    private fun startNewPage(
        document: PdfDocument,
        pageNumber: Int
    ): PdfDocument.Page {

        val pageInfo = PdfDocument.PageInfo.Builder(
            PAGE_WIDTH,
            PAGE_HEIGHT,
            pageNumber
        ).create()

        return document.startPage(pageInfo)
    }

    /**
     * Vérifie si l'espace restant sur la page est suffisant
     * pour dessiner un nouvel élément.
     *
     * @param currentY Position verticale actuelle.
     * @param requiredHeight Hauteur nécessaire pour l'élément.
     * @return True si l'élément peut être affiché sur la page.
     */
    private fun hasEnoughSpace(
        currentY: Float,
        requiredHeight: Float
    ): Boolean {
        return currentY + requiredHeight <= CONTENT_BOTTOM
    }

    /**
     * Dessine le titre d'une section du rapport.
     *
     * @param canvas Surface de dessin de la page.
     * @param title Titre de la section.
     * @param startY Position verticale du titre.
     * @return Position verticale disponible après le titre.
     */
    private fun drawSectionTitle(
        canvas: Canvas,
        title: String,
        startY: Float
    ): Float {

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PdfColors.Primary
            textSize = SECTION_TITLE_TEXT_SIZE
            typeface = Typeface.DEFAULT_BOLD
        }

        canvas.drawText(
            title,
            PAGE_MARGIN,
            startY,
            paint
        )

        return startY + SECTION_SPACING
    }

    /** Dessine un message d'état vide en conservant la position de sa ligne de base. */
    private fun drawEmptyMessage(
        canvas: Canvas,
        message: String,
        startY: Float,
        baselineOffset: Float = 0f
    ): Float {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = VALUE_TEXT_SIZE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText(message, PAGE_MARGIN, startY + baselineOffset, paint)
        return startY + SECTION_SPACING
    }

    /**
     * Prépare la mise en page des notes dans
     * la colonne dédiée du tableau des entretiens.
     *
     * @param notes Notes renseignées par l'utilisateur.
     * @return Mise en page du texte des notes.
     */
    private fun buildMaintenanceNotesLayout(
        notes: String?
    ): StaticLayout {

        val text = notes
            ?.takeIf { it.isNotBlank() }
            ?.trim()
            ?: "—"

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = TABLE_TEXT_SIZE
            typeface = Typeface.DEFAULT
        }

        val availableWidth = (NOTES_COLUMN_WIDTH - 2 * TABLE_CELL_PADDING).toInt()

        return StaticLayout.Builder.obtain(
            text,
            0,
            text.length,
            paint,
            availableWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1f)
            .setIncludePad(false)
            .build()
    }

    /**
     * Calcule la hauteur nécessaire pour afficher
     * un entretien et une partie ou la totalité de ses notes.
     *
     * @param notesLayout Mise en page des notes.
     * @param firstLine Première ligne à afficher.
     * @param endLineExclusive Index de fin exclu.
     * @return Hauteur totale de la ligne du tableau.
     */
    private fun calculateMaintenanceRowHeight(
        notesLayout: StaticLayout,
        firstLine: Int = 0,
        endLineExclusive: Int = notesLayout.lineCount
    ): Float {

        val textHeight =
            notesLayout.getLineBottom(endLineExclusive - 1) -
                    notesLayout.getLineTop(firstLine)

        return maxOf(
            TABLE_ROW_HEIGHT,
            textHeight + 2 * TABLE_CELL_PADDING
        )
    }

    /**
     * Recherche la dernière limite de ligne des notes
     * pouvant être affichée dans l'espace disponible.
     *
     * @param notesLayout Mise en page des notes.
     * @param firstLine Première ligne à afficher.
     * @param availableHeight Hauteur disponible sur la page.
     * @return Index de fin exclu des lignes pouvant être affichées.
     */
    private fun findLastFittingNotesLine(
        notesLayout: StaticLayout,
        firstLine: Int,
        availableHeight: Float
    ): Int {

        if (availableHeight < TABLE_ROW_HEIGHT) return firstLine

        val top = notesLayout.getLineTop(firstLine)
        val availableTextHeight = availableHeight - 2 * TABLE_CELL_PADDING
        val lineCount = notesLayout.lineCount

        // Si tout le texte restant tient, aucun parcours n'est nécessaire.
        if (notesLayout.getLineBottom(lineCount - 1) - top <= availableTextHeight) {
            return lineCount
        }

        var endLineExclusive = firstLine
        while (endLineExclusive < lineCount &&
            notesLayout.getLineBottom(endLineExclusive) - top <= availableTextHeight
        ) {
            endLineExclusive++
        }
        return endLineExclusive
    }

    /** Regroupe les propriétés visuelles d'un statut d'échéance. */
    private data class ScheduleStyle(
        val labelResId: Int,
        val statusColor: Int,
        val backgroundColor: Int
    )

    /** Retourne le libellé et les couleurs associés à un statut. */
    private fun getScheduleStyle(status: MaintenanceStatus): ScheduleStyle = when (status) {
        MaintenanceStatus.OK -> ScheduleStyle(
            R.string.pdf_schedule_status_ok, PdfColors.ScheduleOk, PdfColors.ScheduleOkBackground
        )

        MaintenanceStatus.SOON -> ScheduleStyle(
            R.string.pdf_schedule_status_soon,
            PdfColors.ScheduleSoon,
            PdfColors.ScheduleSoonBackground
        )

        MaintenanceStatus.OVERDUE -> ScheduleStyle(
            R.string.pdf_schedule_status_overdue,
            PdfColors.ScheduleOverdue,
            PdfColors.ScheduleOverdueBackground
        )

        MaintenanceStatus.UNKNOWN -> ScheduleStyle(
            R.string.pdf_schedule_status_unknown,
            PdfColors.ScheduleUnknown,
            PdfColors.ScheduleUnknownBackground
        )
    }

    /**
     * Prépare les informations détaillées d'une
     * échéance d'entretien.
     *
     * @param schedule Échéance à afficher.
     * @return Liste des informations de l'échéance.
     */
    private fun buildScheduleDetails(
        schedule: MaintenanceSchedule
    ): List<String> {

        return buildList {

            schedule.nextMaintenanceMileage?.let { mileage ->
                add(
                    resources.getString(
                        R.string.pdf_schedule_next_mileage,
                        formatMileage(mileage.toLong())
                    )
                )
            }

            schedule.remainingKm?.let { remainingKm ->

                val message = when {
                    remainingKm < 0 -> resources.getString(
                        R.string.pdf_schedule_exceeded_km,
                        formatMileage(-remainingKm.toLong())
                    )

                    remainingKm == 0 -> resources.getString(
                        R.string.pdf_schedule_due_mileage
                    )

                    else -> resources.getString(
                        R.string.pdf_schedule_remaining_km,
                        formatMileage(remainingKm.toLong())
                    )
                }

                add(message)
            }

            schedule.nextMaintenanceDate?.let { date ->
                add(
                    resources.getString(
                        R.string.pdf_schedule_next_date,
                        formatDate(date)
                    )
                )
            }

            schedule.remainingDays?.let { remainingDays ->

                val message = when {
                    remainingDays < 0 -> resources.getString(
                        R.string.pdf_schedule_exceeded_days,
                        -remainingDays
                    )

                    remainingDays == 0L -> resources.getString(
                        R.string.pdf_schedule_due_today
                    )

                    else -> resources.getString(
                        R.string.pdf_schedule_remaining_days,
                        remainingDays
                    )
                }

                add(message)
            }

            if (isEmpty()) {
                add(
                    resources.getString(
                        R.string.pdf_schedule_unknown_history
                    )
                )
            }
        }
    }

    /**
     * Calcule la hauteur nécessaire pour afficher
     * toutes les informations d'une échéance.
     *
     * @param details Informations de l'échéance.
     * @return Hauteur totale de la carte.
     */
    private fun calculateScheduleCardHeight(
        details: List<String>
    ): Float {
        return maxOf(
            SCHEDULE_CARD_HEIGHT,
            2 * SCHEDULE_CARD_PADDING +
                    SCHEDULE_TITLE_TEXT_SIZE +
                    details.size * SCHEDULE_LINE_HEIGHT
        )
    }

    /**
     * Dessine une carte représentant une échéance
     * d'entretien du véhicule.
     *
     * @param canvas Surface de dessin de la page.
     * @param schedule Échéance à afficher.
     * @param details Informations détaillées de l'échéance.
     * @param startY Position verticale de la carte.
     * @param cardHeight Hauteur déjà calculée de la carte.
     * @return Position verticale disponible après la carte.
     */
    private fun drawMaintenanceScheduleCard(
        canvas: Canvas,
        schedule: MaintenanceSchedule,
        details: List<String>,
        startY: Float,
        cardHeight: Float
    ): Float {

        val scheduleStyle = getScheduleStyle(schedule.status)
        val statusColor = scheduleStyle.statusColor
        val backgroundColor = scheduleStyle.backgroundColor

        val rightX = PAGE_WIDTH - PAGE_MARGIN

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = backgroundColor
            style = Paint.Style.FILL
        }

        // Dessine le fond de la carte.
        canvas.drawRoundRect(
            PAGE_MARGIN,
            startY,
            rightX,
            startY + cardHeight,
            SCHEDULE_CARD_RADIUS,
            SCHEDULE_CARD_RADIUS,
            paint
        )

        // Dessine l'indicateur coloré du statut.
        paint.color = statusColor

        canvas.drawRoundRect(
            PAGE_MARGIN,
            startY,
            PAGE_MARGIN + SCHEDULE_STATUS_BAR_WIDTH,
            startY + cardHeight,
            2f,
            2f,
            paint
        )

        val contentX = PAGE_MARGIN + SCHEDULE_CARD_PADDING

        val titleY = startY +
                SCHEDULE_CARD_PADDING +
                SCHEDULE_TITLE_TEXT_SIZE

        // Dessine le type d'entretien.
        paint.apply {
            color = PdfColors.Primary
            textSize = SCHEDULE_TITLE_TEXT_SIZE
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.LEFT
        }

        canvas.drawText(
            schedule.type.toFrenchLabel(),
            contentX,
            titleY,
            paint
        )

        // Dessine le statut de l'échéance.
        paint.apply {
            color = statusColor
            textSize = SCHEDULE_TEXT_SIZE
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText(
            resources.getString(scheduleStyle.labelResId),
            rightX - SCHEDULE_CARD_PADDING,
            titleY,
            paint
        )

        // Prépare le style des informations détaillées.
        paint.apply {
            color = Color.DKGRAY
            textSize = SCHEDULE_TEXT_SIZE
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.LEFT
        }

        var currentY = titleY + SCHEDULE_LINE_HEIGHT

        // Dessine les informations de l'échéance.
        details.forEach { detail ->

            canvas.drawText(
                detail,
                contentX,
                currentY,
                paint
            )

            currentY += SCHEDULE_LINE_HEIGHT
        }

        return startY + cardHeight + SCHEDULE_CARD_SPACING
    }

    /**
     * Dessine le pied de page du rapport PDF
     * avec la date de génération et le numéro de page.
     *
     * @param canvas Surface de dessin de la page.
     * @param footerDateText Date de génération déjà formatée.
     * @param pageNumber Numéro de la page actuelle.
     */
    private fun drawFooter(
        canvas: Canvas,
        footerDateText: String,
        pageNumber: Int
    ) {

        val dividerY = CONTENT_BOTTOM +
                FOOTER_RESERVED_HEIGHT / 2f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PdfColors.FooterDivider
            strokeWidth = FOOTER_DIVIDER_HEIGHT
        }

        // Dessine la ligne de séparation.
        canvas.drawLine(
            PAGE_MARGIN,
            dividerY,
            PAGE_WIDTH - PAGE_MARGIN,
            dividerY,
            paint
        )

        val textY = dividerY + FOOTER_TEXT_SPACING

        paint.apply {
            color = PdfColors.FooterText
            textSize = FOOTER_TEXT_SIZE
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.LEFT
        }

        // Dessine la date de génération du rapport.
        canvas.drawText(
            footerDateText,
            PAGE_MARGIN,
            textY,
            paint
        )

        // Dessine le numéro de page.
        paint.textAlign = Paint.Align.RIGHT

        canvas.drawText(
            resources.getString(
                R.string.pdf_footer_page_number,
                pageNumber
            ),
            PAGE_WIDTH - PAGE_MARGIN,
            textY,
            paint
        )
    }
}