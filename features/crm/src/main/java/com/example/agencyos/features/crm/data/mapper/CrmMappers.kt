package com.example.agencyos.features.crm.data.mapper

import com.example.agencyos.core.database.entity.ActivityEntity
import com.example.agencyos.core.database.entity.ClientContactEntity
import com.example.agencyos.core.database.entity.ClientEntity
import com.example.agencyos.core.database.entity.CustomFieldEntity
import com.example.agencyos.core.database.entity.CustomFieldValueEntity
import com.example.agencyos.core.database.entity.TagEntity
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.model.ActivityType
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.ClientContact
import com.example.agencyos.features.crm.domain.model.CustomField
import com.example.agencyos.features.crm.domain.model.CustomFieldValue
import com.example.agencyos.features.crm.domain.model.LeadStage
import com.example.agencyos.features.crm.domain.model.Tag

fun ClientEntity.toDomain(leadSource: String? = null, estimatedValue: Double? = null, lostReason: String? = null): Client {
    return Client(
        id = id,
        companyId = companyId,
        name = name,
        website = website,
        gstNumber = gstNumber,
        panNumber = panNumber,
        status = LeadStage.fromString(status),
        createdAt = createdAt,
        updatedAt = updatedAt,
        leadSource = leadSource,
        estimatedValue = estimatedValue,
        lostReason = lostReason
    )
}

fun Client.toEntity(): ClientEntity {
    return ClientEntity(
        id = id,
        companyId = companyId,
        name = name,
        website = website,
        gstNumber = gstNumber,
        panNumber = panNumber,
        status = status.name,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

fun ClientContactEntity.toDomain(): ClientContact {
    return ClientContact(
        id = id,
        clientId = clientId,
        name = name,
        role = role,
        phone = phone,
        whatsapp = whatsapp,
        email = email,
        birthday = birthday,
        notes = notes,
        isActive = isActive
    )
}

fun ClientContact.toEntity(): ClientContactEntity {
    return ClientContactEntity(
        id = id,
        clientId = clientId,
        name = name,
        role = role,
        phone = phone,
        whatsapp = whatsapp,
        email = email,
        birthday = birthday,
        notes = notes,
        isActive = isActive
    )
}

fun ActivityEntity.toDomain(): Activity {
    return Activity(
        id = id,
        clientId = clientId,
        userId = userId,
        type = ActivityType.fromString(type),
        content = content,
        nextFollowUpDate = nextFollowUpDate,
        createdAt = createdAt
    )
}

fun Activity.toEntity(): ActivityEntity {
    return ActivityEntity(
        id = id,
        clientId = clientId,
        userId = userId,
        type = type.name,
        content = content,
        nextFollowUpDate = nextFollowUpDate,
        createdAt = createdAt
    )
}

fun TagEntity.toDomain(): Tag {
    return Tag(
        id = id,
        name = name,
        colorHex = colorHex
    )
}

fun Tag.toEntity(): TagEntity {
    return TagEntity(
        id = id,
        name = name,
        colorHex = colorHex
    )
}

fun CustomFieldEntity.toDomain(): CustomField {
    return CustomField(
        id = id,
        fieldName = fieldName,
        fieldType = fieldType,
        isRequired = isRequired
    )
}

fun CustomField.toEntity(): CustomFieldEntity {
    return CustomFieldEntity(
        id = id,
        fieldName = fieldName,
        fieldType = fieldType,
        isRequired = isRequired
    )
}

fun CustomFieldValueEntity.toDomain(): CustomFieldValue {
    return CustomFieldValue(
        id = id,
        clientId = clientId,
        fieldId = fieldId,
        fieldValue = fieldValue
    )
}

fun CustomFieldValue.toEntity(): CustomFieldValueEntity {
    return CustomFieldValueEntity(
        id = id,
        clientId = clientId,
        fieldId = fieldId,
        fieldValue = fieldValue
    )
}
