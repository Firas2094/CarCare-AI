package com.firas.carcareai.presentation.maintenanceattachment.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.firas.carcareai.R
import com.firas.carcareai.core.model.MaintenanceAttachment
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentError
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentUiState
import com.firas.carcareai.utils.formatAttachmentSize

/**
 * Affiche les pièces jointes d'un entretien.
 *
 * Ce composant ne dépend pas directement d'un ViewModel.
 * Il reçoit son état et transmet les actions via des callbacks.
 */
@Composable
fun MaintenanceAttachmentsSection(
    uiState: MaintenanceAttachmentUiState,
    onAddAttachment: () -> Unit,
    onOpenAttachment: (MaintenanceAttachment) -> Unit,
    onShareAttachment: (MaintenanceAttachment) -> Unit,
    onDeleteAttachment: (Long) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Document sélectionné pour confirmation de suppression.
    var attachmentToDelete by remember(uiState.maintenanceId) {
        mutableStateOf<MaintenanceAttachment?>(null)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Titre et nombre de documents.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.maintenance_attachments_title),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = pluralStringResource(
                    R.plurals.maintenance_attachments_count,
                    uiState.attachments.size,
                    uiState.attachments.size
                ),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Importation d'un nouveau document.
        Button(
            onClick = onAddAttachment,
            enabled = !uiState.isLoading && !uiState.isProcessing,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.maintenance_attachment_add)
            )
        }

        // Indicateur d'opération en cours.
        if (uiState.isProcessing) {

            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

            Text(
                text = stringResource(R.string.maintenance_attachment_processing),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Affichage des erreurs.
        uiState.error?.let { error ->

            MaintenanceAttachmentErrorContent(
                error = error,
                onDismiss = onDismissError
            )
        }

        // Affichage du contenu de la section.
        when {

            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }

            uiState.attachments.isEmpty() &&
                    uiState.error != MaintenanceAttachmentError.LOAD_FAILED -> {

                Text(
                    text = stringResource(R.string.maintenance_attachment_empty),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            else -> {
                uiState.attachments.forEach { attachment ->
                    key(attachment.id) {
                        MaintenanceAttachmentItem(
                            attachment = attachment,
                            enabled = !uiState.isProcessing,
                            onOpen = { onOpenAttachment(attachment) },
                            onShare = { onShareAttachment(attachment) },
                            onDelete = { attachmentToDelete = attachment }
                        )
                    }
                }
            }
        }
    }
    // Confirmation avant suppression définitive.
    attachmentToDelete?.let { attachment ->

        MaintenanceAttachmentDeleteDialog(
            attachment = attachment,
            onConfirm = {
                attachmentToDelete = null
                onDeleteAttachment(attachment.id)
            },
            onDismiss = {
                attachmentToDelete = null
            }
        )
    }
}

/**
 * Affiche les informations et les actions
 * disponibles pour une pièce jointe.
 */
@Composable
private fun MaintenanceAttachmentItem(
    attachment: MaintenanceAttachment,
    enabled: Boolean,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = attachment.fileName,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = formatAttachmentSize(context, attachment.sizeBytes),
                style = MaterialTheme.typography.bodySmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = onOpen,
                    enabled = enabled
                ) {

                    Text(
                        stringResource(R.string.maintenance_attachment_open)
                    )
                }

                TextButton(
                    onClick = onShare,
                    enabled = enabled
                ) {
                    Text(
                        stringResource(R.string.maintenance_attachment_share)
                    )
                }
                TextButton(
                    onClick = onDelete,
                    enabled = enabled
                ) {
                    Text(
                        text = stringResource(R.string.maintenance_attachment_delete),
                        color = if (enabled) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Demande confirmation avant la suppression
 * définitive d'une pièce jointe.
 */
@Composable
private fun MaintenanceAttachmentDeleteDialog(
    attachment: MaintenanceAttachment,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(R.string.maintenance_attachment_delete_title)
            )
        },
        text = {
            Text(
                stringResource(
                    R.string.maintenance_attachment_delete_message,
                    attachment.fileName
                )
            )
        },
        confirmButton = {

            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = stringResource(R.string.maintenance_attachment_delete),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    stringResource(R.string.maintenance_attachment_cancel)
                )
            }
        }
    )
}

/**
 * Affiche un message associé à une erreur
 * de gestion des pièces jointes.
 */
@Composable
private fun MaintenanceAttachmentErrorContent(
    error: MaintenanceAttachmentError,
    onDismiss: () -> Unit
) {

    val messageRes = when (error) {

        MaintenanceAttachmentError.LOAD_FAILED ->
            R.string.maintenance_attachment_error_load

        MaintenanceAttachmentError.IMPORT_FAILED ->
            R.string.maintenance_attachment_error_import

        MaintenanceAttachmentError.DELETE_FAILED ->
            R.string.maintenance_attachment_error_delete

        MaintenanceAttachmentError.OPEN_FAILED ->
            R.string.maintenance_attachment_error_open

        MaintenanceAttachmentError.SHARE_FAILED ->
            R.string.maintenance_attachment_error_share
    }

    Column {
        Text(
            text = stringResource(messageRes),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )

        TextButton(
            onClick = onDismiss
        ) {
            Text(
                stringResource(R.string.maintenance_attachment_dismiss_error)
            )
        }
    }
}
