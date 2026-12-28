package com.firas.carcareai.presentation.maintenanceattachment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.firas.carcareai.attachment.MaintenanceAttachmentUriProvider
import com.firas.carcareai.domain.usecase.maintenanceattachment.AddMaintenanceAttachmentUseCase
import com.firas.carcareai.domain.usecase.maintenanceattachment.DeleteMaintenanceAttachmentUseCase
import com.firas.carcareai.domain.usecase.maintenanceattachment.GetMaintenanceAttachmentByIdUseCase
import com.firas.carcareai.domain.usecase.maintenanceattachment.GetMaintenanceAttachmentsUseCase

/**
 * Factory responsable de la création du
 * MaintenanceAttachmentViewModel.
 *
 * Fournit les UseCases nécessaires à la gestion
 * des pièces jointes d'entretien.
 */
class MaintenanceAttachmentViewModelFactory(
    private val getMaintenanceAttachmentsUseCase: GetMaintenanceAttachmentsUseCase,
    private val addMaintenanceAttachmentUseCase: AddMaintenanceAttachmentUseCase,
    private val deleteMaintenanceAttachmentUseCase: DeleteMaintenanceAttachmentUseCase,
    private val getMaintenanceAttachmentByIdUseCase: GetMaintenanceAttachmentByIdUseCase,
    private val attachmentUriProvider: MaintenanceAttachmentUriProvider
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                MaintenanceAttachmentViewModel::class.java
            )
        ) {
            return MaintenanceAttachmentViewModel(
                getMaintenanceAttachmentsUseCase = getMaintenanceAttachmentsUseCase,
                addMaintenanceAttachmentUseCase = addMaintenanceAttachmentUseCase,
                deleteMaintenanceAttachmentUseCase = deleteMaintenanceAttachmentUseCase,
                getMaintenanceAttachmentByIdUseCase = getMaintenanceAttachmentByIdUseCase,
                attachmentUriProvider = attachmentUriProvider

            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}