package com.firas.carcareai.presentation.maintenance.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.firas.carcareai.core.model.MaintenanceType
import com.firas.carcareai.core.model.toFrenchLabel

/**
 * Affiche un menu déroulant permettant de filtrer
 * l'historique par type d'entretien.
 *
 * Une valeur null correspond à tous les types.
 *
 * @param selectedType Type d'entretien actuellement sélectionné.
 * @param onTypeSelected Callback déclenché lors d'une sélection.
 * @param modifier Modifier appliqué au composant.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceTypeFilter(
    selectedType: MaintenanceType?,
    onTypeSelected: (MaintenanceType?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Indique si le menu déroulant est ouvert.
    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedType?.toFrenchLabel() ?: "Tous les types",
            onValueChange = {},
            readOnly = true,
            label = { Text("Type d'entretien") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            // Désactive le filtre par type.
            DropdownMenuItem(
                text = { Text("Tous les types") },
                onClick = {
                    onTypeSelected(null)
                    expanded = false
                }
            )
            // Affiche tous les types disponibles dans l'enum MaintenanceType.
            MaintenanceType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.toFrenchLabel()) },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}