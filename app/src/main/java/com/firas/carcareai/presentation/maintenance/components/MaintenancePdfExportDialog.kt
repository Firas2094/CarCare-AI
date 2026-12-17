package com.firas.carcareai.presentation.maintenance.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.firas.carcareai.R
import com.firas.carcareai.core.model.MaintenanceExportScope

/**
 * Affiche le dialogue de sélection du périmètre
 * du rapport d'entretien à exporter.
 *
 * @param onDismiss Callback de fermeture du dialogue.
 * @param onExport Callback de validation du mode d'export.
 */
@Composable
fun MaintenancePdfExportDialog(
    onDismiss: () -> Unit,
    onExport: (MaintenanceExportScope) -> Unit
) {

    // Sélectionne l'historique complet par défaut.
    var selectedScope by remember { mutableStateOf(MaintenanceExportScope.ALL) }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(stringResource(R.string.pdf_export_title))
        },

        text = {
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(text = stringResource(R.string.pdf_export_description)
                )

                MaintenancePdfExportOption(
                    title = stringResource(R.string.pdf_export_all),
                    description = stringResource(R.string.pdf_export_all_description),
                    selected = selectedScope == MaintenanceExportScope.ALL,
                    onClick = { selectedScope = MaintenanceExportScope.ALL }
                )

                MaintenancePdfExportOption(
                    title = stringResource(R.string.pdf_export_filtered),
                    description = stringResource(R.string.pdf_export_filtered_description),
                    selected = selectedScope == MaintenanceExportScope.FILTERED,
                    onClick = { selectedScope = MaintenanceExportScope.FILTERED }
                )
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    onExport(selectedScope)
                }
            ) {
                Text(stringResource(R.string.pdf_export_confirm))
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.pdf_export_cancel))
            }
        }
    )
}

/**
 * Affiche une option de sélection du mode d'export.
 *
 * Toute la ligne est cliquable pour faciliter la sélection.
 */
@Composable
private fun MaintenancePdfExportOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 8.dp),

        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        RadioButton(
            selected = selected,
            onClick = null
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}