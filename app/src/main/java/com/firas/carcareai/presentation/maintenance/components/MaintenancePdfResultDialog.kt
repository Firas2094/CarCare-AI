package com.firas.carcareai.presentation.maintenance.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.firas.carcareai.R

/**
 * Affiche le résultat d'un export PDF réussi.
 *
 * Permet à l'utilisateur d'ouvrir ou de partager
 * le document généré.
 *
 * @param onDismiss Callback de fermeture.
 * @param onOpenPdf Callback d'ouverture du document.
 * @param onSharePdf Callback de partage du document.
 */
@Composable
fun MaintenancePdfResultDialog(
    onDismiss: () -> Unit,
    onOpenPdf: () -> Boolean,
    onSharePdf: () -> Boolean
) {

    // Indique si une action sur le document a échoué.
    var hasActionError by remember { mutableStateOf(false) }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text(stringResource(R.string.pdf_export_success_title))
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(stringResource(R.string.pdf_export_success_message))

                OutlinedButton(
                    onClick = { hasActionError = !onOpenPdf() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.pdf_export_open))
                }

                OutlinedButton(
                    onClick = { hasActionError = !onSharePdf() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.pdf_export_share))
                }

                if (hasActionError) {
                    Text(
                        text = stringResource(R.string.pdf_export_action_error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.pdf_export_close))
            }
        }
    )
}