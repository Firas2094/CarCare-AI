package com.firas.carcareai.presentation.maintenance.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.firas.carcareai.core.model.MaintenanceFilter
import com.firas.carcareai.core.model.MaintenanceSortOrder
import com.firas.carcareai.core.model.MaintenanceType
import com.firas.carcareai.utils.activeFilterCount

/**
 * Regroupe les composants de recherche, de filtrage
 * et de tri de l'historique des entretiens.
 *
 * Les critères sont fournis par le ViewModel
 * et les modifications sont transmises via les callbacks.
 *
 * @param filter Critères de filtrage actuels.
 * @param sortOrder Ordre de tri actuel.
 * @param totalCount Nombre total d'entretiens.
 * @param filteredCount Nombre d'entretiens correspondant aux critères.
 * @param onSearchQueryChanged Callback de recherche.
 * @param onTypeSelected Callback de sélection du type.
 * @param onDateRangeChanged Callback de modification de la période.
 * @param onCostRangeChanged Callback de modification des coûts.
 * @param onSortOrderSelected Callback de modification du tri.
 * @param onResetFilters Callback de réinitialisation des filtres.
 * @param modifier Modifier appliqué au composant.
 */
@Composable
fun MaintenanceFilterSection(
    filter: MaintenanceFilter,
    sortOrder: MaintenanceSortOrder,
    totalCount: Int,
    filteredCount: Int,
    onSearchQueryChanged: (String) -> Unit,
    onTypeSelected: (MaintenanceType?) -> Unit,
    onDateRangeChanged: (Long?, Long?) -> Unit,
    onCostRangeChanged: (Long?, Long?) -> Unit,
    onSortOrderSelected: (MaintenanceSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Contrôle l'affichage des filtres avancés.
    var expanded by rememberSaveable { mutableStateOf(false) }

    // Permet de recréer les composants possédant un état local lors de la réinitialisation.
    var resetVersion by rememberSaveable { mutableIntStateOf(0) }

    // Nombre de catégories de filtres actifs.
    val activeFilterCount = filter.activeFilterCount()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Barre de recherche par garage ou notes.
        OutlinedTextField(
            value = filter.searchQuery,
            onValueChange = onSearchQueryChanged,
            label = { Text("Rechercher un entretien") },
            placeholder = { Text("Garage ou notes") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (filter.searchQuery.isNotEmpty()) {

                    IconButton(onClick = { onSearchQueryChanged("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Effacer la recherche"
                        )
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Bouton d'ouverture et de fermeture des filtres avancés.
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = if (activeFilterCount > 0) {
                        "Filtres et tri ($activeFilterCount)"
                    } else {
                        "Filtres et tri"
                    }
                )

                Icon(
                    imageVector = if (expanded) {
                        Icons.Default.ExpandLess
                    } else {
                        Icons.Default.ExpandMore
                    },
                    contentDescription = null
                )
            }
        }

        // Affiche ou masque les filtres avec une animation de transition.
        AnimatedVisibility(
            visible = expanded
        ) {

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    MaintenanceTypeFilter(
                        selectedType = filter.type,
                        onTypeSelected = onTypeSelected,
                        modifier = Modifier.fillMaxWidth()
                    )

                    MaintenanceDateRangeFilter(
                        startDate = filter.startDate,
                        endDate = filter.endDate,
                        onDateRangeChanged = onDateRangeChanged
                    )

                    key(resetVersion) {

                        MaintenanceCostRangeFilter(
                            minCostCents = filter.minCostCents,
                            maxCostCents = filter.maxCostCents,
                            onCostRangeChanged = onCostRangeChanged
                        )
                    }

                    MaintenanceSortSelector(
                        selectedSortOrder = sortOrder,
                        onSortOrderSelected = onSortOrderSelected,
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextButton(
                        onClick = {
                            onResetFilters()
                            resetVersion++
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Réinitialiser les filtres")
                    }
                }
            }
        }

        // Affiche le nombre de résultats obtenus par rapport à l'historique complet.
        Text(
            text = "$filteredCount entretien(s) sur $totalCount",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}