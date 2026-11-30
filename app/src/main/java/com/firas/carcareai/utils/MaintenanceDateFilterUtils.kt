package com.firas.carcareai.utils

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Convertit une date sélectionnée dans le DatePicker
 * en timestamp correspondant au début de la journée
 * dans le fuseau horaire local.
 */
fun datePickerToStartOfDay(
    selectedDateMillis: Long
): Long {
    return Instant.ofEpochMilli(selectedDateMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}

/**
 * Convertit une date sélectionnée dans le DatePicker
 * en timestamp correspondant à la dernière milliseconde
 * de la journée dans le fuseau horaire local.
 */
fun datePickerToEndOfDay(
    selectedDateMillis: Long
): Long {
    return Instant.ofEpochMilli(selectedDateMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .plusDays(1)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli() - 1L
}

/**
 * Convertit un timestamp local en date UTC
 * compatible avec le DatePicker de Material3.
 */
fun timestampToDatePickerMillis(
    timestamp: Long
): Long {
    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
}