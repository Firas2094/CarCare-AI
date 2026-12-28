package com.firas.carcareai.presentation.maintenanceattachment.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentError
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentUiState
import com.firas.carcareai.presentation.maintenanceattachment.MaintenanceAttachmentViewModel
import com.firas.carcareai.utils.getAttachmentDocumentInfo
import com.firas.carcareai.utils.openAttachmentInputStream
import com.firas.carcareai.utils.openMaintenanceAttachment
import com.firas.carcareai.utils.shareMaintenanceAttachment
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Connecte la section des pièces jointes au ViewModel.
 *
 * Gère la sélection native des documents Android
 * ainsi que les actions d'ouverture et de partage.
 */
@Composable
fun MaintenanceAttachmentsContent(
    maintenanceId: Long,
    viewModel: MaintenanceAttachmentViewModel,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    val applicationContext = context.applicationContext
    val coroutineScope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsState()

    // Observe les pièces jointes de l'entretien courant.
    LaunchedEffect(maintenanceId) {

        viewModel.loadAttachments(maintenanceId)
    }

    // Sélecteur natif de documents Android.
    val documentPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {

                coroutineScope.launch {

                    try {

                        val documentInfo =
                            getAttachmentDocumentInfo(
                                context = applicationContext,
                                uri = uri
                            )

                        viewModel.addAttachment(
                            maintenanceId = maintenanceId,
                            fileName = documentInfo.fileName,
                            mimeType = documentInfo.mimeType,
                            openInputStream = {

                                openAttachmentInputStream(
                                    context = applicationContext,
                                    uri = uri
                                )
                            }
                        )

                    } catch (exception: CancellationException) {

                        throw exception

                    } catch (exception: Exception) {

                        viewModel.publishError(
                            maintenanceId,
                            MaintenanceAttachmentError.IMPORT_FAILED
                        )
                    }
                }
            }
        }

    // Évite d'afficher les documents d'un ancien entretien
    // avant le chargement du nouvel entretien.
    val currentUiState =
        if (uiState.maintenanceId == maintenanceId) {
            uiState
        } else {
            MaintenanceAttachmentUiState(
                maintenanceId = maintenanceId,
                isProcessing = uiState.isProcessing
            )
        }

    MaintenanceAttachmentsSection(
        uiState = currentUiState,
        modifier = modifier,
        onAddAttachment = {

            // Limite la sélection aux formats pris en charge.
            documentPickerLauncher.launch(
                arrayOf(
                    "application/pdf",
                    "image/jpeg",
                    "image/png"
                )
            )
        },
        onOpenAttachment = { attachment ->

            coroutineScope.launch {

                try {

                    val uri = viewModel.getAttachmentUri(
                        maintenanceId = maintenanceId,
                        attachmentId = attachment.id
                    )

                    openMaintenanceAttachment(
                        context = context,
                        uri = uri,
                        mimeType = attachment.mimeType
                    )

                } catch (exception: CancellationException) {

                    throw exception

                } catch (exception: Exception) {

                    viewModel.publishError(
                        maintenanceId,
                        MaintenanceAttachmentError.OPEN_FAILED
                    )
                }
            }
        },
        onShareAttachment = { attachment ->

            coroutineScope.launch {

                try {

                    val uri = viewModel.getAttachmentUri(
                        maintenanceId = maintenanceId,
                        attachmentId = attachment.id
                    )

                    shareMaintenanceAttachment(
                        context = context,
                        uri = uri,
                        mimeType = attachment.mimeType
                    )

                } catch (exception: CancellationException) {

                    throw exception

                } catch (exception: Exception) {

                    viewModel.publishError(
                        maintenanceId,
                        MaintenanceAttachmentError.SHARE_FAILED
                    )
                }
            }
        },
        onDeleteAttachment = { attachmentId ->

            viewModel.deleteAttachment(attachmentId)
        },
        onDismissError = viewModel::clearError
    )
}