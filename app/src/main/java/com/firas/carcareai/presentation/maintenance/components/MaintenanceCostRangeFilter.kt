package com.firas.carcareai.presentation.maintenance.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.firas.carcareai.utils.centsToEurosInput
import com.firas.carcareai.utils.eurosToCents
import com.firas.carcareai.utils.notifyCostRangeChanged

/**
 * Affiche les champs permettant de filtrer
 * l'historique des entretiens par fourchette de coûts.
 *
 * Les montants sont saisis en euros et transmis
 * sous forme de centimes.
 *
 * Seules les fourchettes valides sont transmises.
 *
 * @param minCostCents Montant minimum sélectionné.
 * @param maxCostCents Montant maximum sélectionné.
 * @param onCostRangeChanged Callback de modification des coûts.
 * @param modifier Modifier appliqué au composant.
 */
@Composable
fun MaintenanceCostRangeFilter(
    minCostCents: Long?,
    maxCostCents: Long?,
    onCostRangeChanged: (Long?, Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Texte saisi pour le montant minimum.
    var minCostInput by rememberSaveable {
        mutableStateOf(centsToEurosInput(minCostCents))
    }

    // Texte saisi pour le montant maximum.
    var maxCostInput by rememberSaveable {
        mutableStateOf(centsToEurosInput(maxCostCents))
    }

    // Synchronise les champs lorsque les critères sont modifiés depuis le ViewModel.
    LaunchedEffect(minCostCents, maxCostCents) {

        if (eurosToCents(minCostInput) != minCostCents) {
            minCostInput = centsToEurosInput(minCostCents)
        }

        if (eurosToCents(maxCostInput) != maxCostCents) {
            maxCostInput = centsToEurosInput(maxCostCents)
        }
    }

    // Conversion des montants saisis en centimes.
    val parsedMinCost = eurosToCents(minCostInput)
    val parsedMaxCost = eurosToCents(maxCostInput)

    // Vérifie la validité du montant minimum.
    val isMinCostInvalid = minCostInput.isNotBlank() && parsedMinCost == null

    // Vérifie la validité du montant maximum.
    val isMaxCostInvalid = maxCostInput.isNotBlank() && parsedMaxCost == null

    // Vérifie la cohérence de la fourchette.
    val isInvalidRange =
        parsedMinCost != null && parsedMaxCost != null && parsedMinCost > parsedMaxCost


    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Fourchette de coûts",
            style = MaterialTheme.typography.titleSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = minCostInput,
                onValueChange = { value ->
                    minCostInput = value

                    notifyCostRangeChanged(
                        minCostInput = value,
                        maxCostInput = maxCostInput,
                        onCostRangeChanged = onCostRangeChanged
                    )
                },
                label = { Text("Minimum") },
                suffix = { Text("€") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = isMinCostInvalid || isInvalidRange,
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = maxCostInput,
                onValueChange = { value ->

                    maxCostInput = value

                    notifyCostRangeChanged(
                        minCostInput = minCostInput,
                        maxCostInput = value,
                        onCostRangeChanged = onCostRangeChanged
                    )
                },
                label = { Text("Maximum") },
                suffix = { Text("€") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = isMaxCostInvalid || isInvalidRange,
                modifier = Modifier.weight(1f)
            )
        }

        // Affiche le message correspondant à l'erreur de validation détectée.
        when {

            isMinCostInvalid || isMaxCostInvalid -> {
                Text(
                    text = "Veuillez saisir un montant valide.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            isInvalidRange -> {
                Text(
                    text = "Le minimum ne doit pas dépasser le maximum.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Permet de supprimer les deux bornes financières.
        if (minCostInput.isNotEmpty() || maxCostInput.isNotEmpty()) {

            TextButton(
                onClick = {
                    minCostInput = ""
                    maxCostInput = ""

                    onCostRangeChanged(null, null)
                }
            ) {
                Text("Effacer les montants")
            }
        }
    }
}