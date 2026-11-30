package com.firas.carcareai.presentation.maintenance.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.firas.carcareai.utils.datePickerToEndOfDay
import com.firas.carcareai.utils.datePickerToStartOfDay
import com.firas.carcareai.utils.formatDate
import com.firas.carcareai.utils.timestampToDatePickerMillis

/**
 * Affiche les champs permettant de filtrer
 * l'historique des entretiens par période.
 *
 * Les dates sont facultatives et les bornes inclusives.
 *
 * @param startDate Date minimale sélectionnée.
 * @param endDate Date maximale sélectionnée.
 * @param onDateRangeChanged Callback de modification de la période.
 * @param modifier Modifier appliqué au composant.
 */
@Composable
fun MaintenanceDateRangeFilter(
    startDate: Long?,
    endDate: Long?,
    onDateRangeChanged: (Long?, Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Contrôle l'ouverture du calendrier de début.
    var showStartDatePicker by remember {
        mutableStateOf(false)
    }

    // Contrôle l'ouverture du calendrier de fin.
    var showEndDatePicker by remember {
        mutableStateOf(false)
    }

    // Indique si la période sélectionnée est incohérente.
    val isInvalidRange = startDate != null && endDate != null && startDate > endDate

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Période",
            style = MaterialTheme.typography.titleSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showStartDatePicker = true },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = startDate?.let { formatDate(it) } ?: "Du")
            }


            OutlinedButton(
                onClick = { showEndDatePicker = true },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = endDate?.let { formatDate(it) } ?: "Au")
            }
        }

        // Affiche une erreur lorsque les bornes de la période sont incohérentes.
        if (isInvalidRange) {
            Text(
                text = "La date de début doit précéder la date de fin.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Permet de supprimer les deux bornes de filtrage.
        if (startDate != null || endDate != null) {
            TextButton(
                onClick = { onDateRangeChanged(null, null) }
            ) {
                Text("Effacer la période")
            }
        }

        // Calendrier de sélection de la date de début.
        if (showStartDatePicker) {

            MaintenanceDatePickerDialog(
                initialDate = startDate,
                onDismiss = { showStartDatePicker = false },
                onDateSelected = { selectedDate ->
                    onDateRangeChanged(
                        datePickerToStartOfDay(selectedDate),
                        endDate
                    )
                    showStartDatePicker = false
                }
            )
        }
        // Calendrier de sélection de la date de fin.
        if (showEndDatePicker) {

            MaintenanceDatePickerDialog(
                initialDate = endDate,
                onDismiss = { showEndDatePicker = false },
                onDateSelected = { selectedDate ->
                    onDateRangeChanged(
                        startDate,
                        datePickerToEndOfDay(selectedDate)
                    )

                    showEndDatePicker = false
                }
            )
        }
    }
}

/**
 * Affiche un calendrier Material3 réutilisable
 * permettant de sélectionner une date.
 *
 * @param initialDate Date initialement sélectionnée.
 * @param onDismiss Callback de fermeture du calendrier.
 * @param onDateSelected Callback de validation de la date.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaintenanceDatePickerDialog(
    initialDate: Long?,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    // Conserve l'état de sélection du calendrier.
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.let {
            timestampToDatePickerMillis(it)
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = datePickerState.selectedDateMillis != null,
                onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onDateSelected(it)
                    }
                }
            ) {
                Text("Valider")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Annuler")
            }
        }
    ) {
        DatePicker(
            state = datePickerState
        )
    }
}