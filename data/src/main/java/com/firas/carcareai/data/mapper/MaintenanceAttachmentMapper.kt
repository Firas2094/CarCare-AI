package com.firas.carcareai.data.mapper

import com.firas.carcareai.core.model.MaintenanceAttachment
import com.firas.carcareai.data.local.entity.MaintenanceAttachmentEntity

/**
 * Convertit une entité Room en modèle métier.
 */
fun MaintenanceAttachmentEntity.toDomain(): MaintenanceAttachment {
    return MaintenanceAttachment(
        id = id,
        maintenanceId = maintenanceId,
        fileName = fileName,
        storedFileName = storedFileName,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        createdAt = createdAt
    )
}

/**
 * Convertit un modèle métier en entité Room
 * afin de permettre sa persistance en base.
 */
fun MaintenanceAttachment.toEntity(): MaintenanceAttachmentEntity {
    return MaintenanceAttachmentEntity(
        id = id,
        maintenanceId = maintenanceId,
        fileName = fileName,
        storedFileName = storedFileName,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        createdAt = createdAt
    )
}