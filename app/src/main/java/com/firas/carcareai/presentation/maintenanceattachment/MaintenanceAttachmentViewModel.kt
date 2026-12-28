package com.firas.carcareai.presentation.maintenanceattachment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firas.carcareai.domain.usecase.maintenanceattachment.AddMaintenanceAttachmentUseCase
import com.firas.carcareai.domain.usecase.maintenanceattachment.DeleteMaintenanceAttachmentUseCase
import com.firas.carcareai.domain.usecase.maintenanceattachment.GetMaintenanceAttachmentsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import android.net.Uri
import com.firas.carcareai.attachment.MaintenanceAttachmentUriProvider
import com.firas.carcareai.domain.usecase.maintenanceattachment.GetMaintenanceAttachmentByIdUseCase
import java.io.IOException

/**
 * ViewModel responsable de la gestion
 * des pièces jointes d'entretien.
 *
 * Observe les documents enregistrés et coordonne
 * les opérations d'ajout et de suppression.
 */
class MaintenanceAttachmentViewModel(
    private val getMaintenanceAttachmentsUseCase: GetMaintenanceAttachmentsUseCase,
    private val addMaintenanceAttachmentUseCase: AddMaintenanceAttachmentUseCase,
    private val deleteMaintenanceAttachmentUseCase: DeleteMaintenanceAttachmentUseCase,
    private val getMaintenanceAttachmentByIdUseCase: GetMaintenanceAttachmentByIdUseCase,
    private val attachmentUriProvider: MaintenanceAttachmentUriProvider
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(MaintenanceAttachmentUiState())

    val uiState: StateFlow<MaintenanceAttachmentUiState> =
        _uiState.asStateFlow()

    /**
     * Conserve le Job d'observation actif afin
     * d'éviter plusieurs collecteurs simultanés.
     */
    private var attachmentsJob: Job? = null

    /**
     * Observe les pièces jointes de l'entretien sélectionné.
     *
     * Annule l'observation précédente lors
     * d'un changement d'entretien.
     */
    fun loadAttachments(maintenanceId: Long) {

        if (_uiState.value.maintenanceId == maintenanceId &&
            attachmentsJob?.isActive == true
        ) {
            return
        }

        attachmentsJob?.cancel()

        _uiState.update { currentState ->
            currentState.copy(
                maintenanceId = maintenanceId,
                attachments = emptyList(),
                isLoading = true,
                error = null
            )
        }

        attachmentsJob = viewModelScope.launch {

            try {
                getMaintenanceAttachmentsUseCase(maintenanceId)
                    .collect { attachments ->

                        _uiState.update { currentState ->
                            currentState.copy(
                                attachments = attachments,
                                isLoading = false
                            )
                        }
                    }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        error = MaintenanceAttachmentError.LOAD_FAILED
                    )
                }
            }
        }
    }

    /**
     * Importe un document et l'associe à un entretien.
     *
     * L'ouverture et la lecture du flux sont effectuées
     * en arrière-plan.
     *
     * Le flux source est automatiquement fermé.
     *
     * @param maintenanceId Identifiant de l'entretien.
     * @param fileName Nom original du document.
     * @param mimeType Type MIME du document.
     * @param openInputStream Fonction ouvrant le flux source.
     */
    fun addAttachment(
        maintenanceId: Long,
        fileName: String,
        mimeType: String,
        openInputStream: () -> InputStream
    ) {

        if (_uiState.value.isProcessing ||
            _uiState.value.maintenanceId != maintenanceId
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isProcessing = true,
                error = null
            )
        }

        viewModelScope.launch {
            try {

                withContext(Dispatchers.IO) {

                    openInputStream().use { inputStream ->

                        addMaintenanceAttachmentUseCase(
                            maintenanceId = maintenanceId,
                            fileName = fileName,
                            mimeType = mimeType,
                            inputStream = inputStream
                        )
                    }
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                publishError(
                    maintenanceId,
                    MaintenanceAttachmentError.IMPORT_FAILED
                )

            } finally {
                _uiState.update {
                    it.copy(isProcessing = false)
                }
            }
        }
    }

    /**
     * Supprime une pièce jointe de l'entretien courant.
     */
    fun deleteAttachment(attachmentId: Long) {

        val currentState = _uiState.value
        val maintenanceId = currentState.maintenanceId ?: return

        if (currentState.isProcessing ||
            currentState.attachments.none { it.id == attachmentId }
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isProcessing = true,
                error = null
            )
        }

        viewModelScope.launch {

            try {
                deleteMaintenanceAttachmentUseCase(attachmentId)

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                publishError(
                    maintenanceId,
                    MaintenanceAttachmentError.DELETE_FAILED
                )

            } finally {
                _uiState.update {
                    it.copy(isProcessing = false)
                }
            }
        }
    }

    /**
     * Publie une erreur uniquement si elle concerne
     * l'entretien actuellement affiché.
     */
     fun publishError(
        maintenanceId: Long,
        error: MaintenanceAttachmentError
    ) {

        _uiState.update { currentState ->
            if (currentState.maintenanceId == maintenanceId) {
                currentState.copy(error = error)
            } else {
                currentState
            }
        }
    }

    /**
     * Réinitialise l'erreur après son affichage.
     */
    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    /**
     * Récupère une pièce jointe et génère son URI sécurisée.
     *
     * Vérifie que le document appartient à l'entretien concerné.
     */
    suspend fun getAttachmentUri(
        maintenanceId: Long,
        attachmentId: Long
    ): Uri {

        val attachment =
            getMaintenanceAttachmentByIdUseCase(attachmentId)
                ?: throw IOException("Pièce jointe introuvable.")

        require(attachment.maintenanceId == maintenanceId) {
            "La pièce jointe n'appartient pas à cet entretien."
        }

        return attachmentUriProvider.getUri(attachment)
    }
}