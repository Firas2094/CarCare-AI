package com.firas.carcareai.presentation.maintenance.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.firas.carcareai.R
import com.firas.carcareai.presentation.maintenance.MaintenancePdfExportState
import com.firas.carcareai.presentation.maintenance.MaintenanceViewModel
import com.firas.carcareai.utils.openPdf
import com.firas.carcareai.utils.sharePdf

/**
 * Gère l'ensemble du parcours d'export PDF.
 *
 * Responsabilités :
 * - Afficher le bouton d'export.
 * - Sélectionner le périmètre du rapport.
 * - Observer l'état de génération.
 * - Afficher le résultat ou une erreur.
 * - Permettre l'ouverture et le partage du document.
 *
 * @param vehicleId Identifiant du véhicule concerné.
 * @param viewModel ViewModel des entretiens.
 * @param modifier Modifier appliqué au bouton.
 */
@Composable
fun MaintenancePdfExportAction(
    vehicleId: Long,
    viewModel: MaintenanceViewModel,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    // Observe les changements d'état de la génération PDF.
    val exportState by viewModel.pdfExportState.collectAsState()

    // Contrôle l'affichage du dialogue de sélection.
    var showExportDialog by rememberSaveable(vehicleId) {
        mutableStateOf(false)
    }

    Button(
        onClick = { showExportDialog = true },
        enabled = exportState == MaintenancePdfExportState.Idle,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.pdf_export_button))
    }

    // Sélection du périmètre du rapport.
    if (showExportDialog &&
        exportState == MaintenancePdfExportState.Idle
    ) {

        MaintenancePdfExportDialog(
            onDismiss = { showExportDialog = false },
            onExport = { scope ->
                showExportDialog = false

                viewModel.exportMaintenanceReport(
                    vehicleId = vehicleId,
                    scope = scope
                )
            }
        )
    }

    // Affiche le dialogue correspondant à l'état actuel.
    when (val state = exportState) {

        MaintenancePdfExportState.Idle -> Unit

        MaintenancePdfExportState.Loading -> {
            MaintenancePdfLoadingDialog()
        }

        is MaintenancePdfExportState.Success -> {
            MaintenancePdfResultDialog(
                onDismiss = {
                    viewModel.resetPdfExportState()
                },
                onOpenPdf = {
                    openPdf(
                        context = context,
                        file = state.file
                    )
                },
                onSharePdf = {
                    sharePdf(
                        context = context,
                        file = state.file
                    )
                }
            )
        }

        MaintenancePdfExportState.Error -> {
            MaintenancePdfErrorDialog(
                onDismiss = {
                    viewModel.resetPdfExportState()
                }
            )
        }
    }
}

/**
 * Affiche un dialogue pendant la génération du rapport PDF.
 *
 * Empêche la fermeture accidentelle du dialogue
 * pendant que le document est en cours de création.
 */
@Composable
private fun MaintenancePdfLoadingDialog() {

    AlertDialog(

        onDismissRequest = {},

        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),

        title = {
            Text(stringResource(R.string.pdf_export_loading_title))
        },

        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp)
                )

                Text(stringResource(R.string.pdf_export_loading_message))
            }
        },

        confirmButton = {}
    )
}

/**
 * Affiche un message lorsqu'une erreur est survenue
 * pendant la génération du rapport PDF.
 *
 * @param onDismiss Callback de fermeture du dialogue.
 */
@Composable
private fun MaintenancePdfErrorDialog(
    onDismiss: () -> Unit
) {

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(stringResource(R.string.pdf_export_error_title))
        },

        text = {
            Text(stringResource(R.string.pdf_export_error_message))
        },

        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.pdf_export_close))
            }
        }
    )
}