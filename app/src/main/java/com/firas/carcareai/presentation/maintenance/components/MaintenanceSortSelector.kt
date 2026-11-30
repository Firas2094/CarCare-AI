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
import com.firas.carcareai.core.model.MaintenanceSortOrder
import com.firas.carcareai.utils.toFrenchLabel

/**
 * Affiche un menu déroulant permettant de sélectionner
 * l'ordre de tri de l'historique des entretiens.
 *
 * @param selectedSortOrder Ordre de tri actuellement sélectionné.
 * @param onSortOrderSelected Callback déclenché lors d'une sélection.
 * @param modifier Modifier appliqué au composant.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceSortSelector(
    selectedSortOrder: MaintenanceSortOrder,
    onSortOrderSelected: (MaintenanceSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {

    // Indique si le menu déroulant est ouvert.
    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {

        OutlinedTextField(
            value = selectedSortOrder.toFrenchLabel(),
            onValueChange = {},
            readOnly = true,
            label = { Text("Trier par") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            // Affiche tous les modes de tri disponibles.
            MaintenanceSortOrder.entries.forEach { sortOrder ->
                DropdownMenuItem(
                    text = { Text(sortOrder.toFrenchLabel()) },
                    onClick = {
                        onSortOrderSelected(sortOrder)
                        expanded = false
                    }
                )
            }
        }
    }
}