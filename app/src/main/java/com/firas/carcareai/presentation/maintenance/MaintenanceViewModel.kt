package com.firas.carcareai.presentation.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.core.model.MaintenanceFilter
import com.firas.carcareai.core.model.MaintenanceSchedule
import com.firas.carcareai.core.model.MaintenanceSortOrder
import com.firas.carcareai.core.model.MaintenanceType
import com.firas.carcareai.domain.usecase.maintenance.AddMaintenanceUseCase
import com.firas.carcareai.domain.usecase.maintenance.CalculateMaintenanceScheduleUseCase
import com.firas.carcareai.domain.usecase.maintenance.DeleteMaintenanceUseCase
import com.firas.carcareai.domain.usecase.maintenance.FilterMaintenancesUseCase
import com.firas.carcareai.domain.usecase.maintenance.GetMaintenanceByIdUseCase
import com.firas.carcareai.domain.usecase.maintenance.GetMaintenancesByVehicleUseCase
import com.firas.carcareai.domain.usecase.maintenance.GetMaintenanceIntervalsUseCase
import com.firas.carcareai.domain.usecase.maintenance.UpdateMaintenanceUseCase
import com.firas.carcareai.domain.usecase.vehicle.GetVehicleByIdUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MaintenanceViewModel(
    private val getMaintenancesByVehicleUseCase: GetMaintenancesByVehicleUseCase,
    private val getMaintenanceByIdUseCase: GetMaintenanceByIdUseCase,
    private val addMaintenanceUseCase: AddMaintenanceUseCase,
    private val updateMaintenanceUseCase: UpdateMaintenanceUseCase,
    private val deleteMaintenanceUseCase: DeleteMaintenanceUseCase,
    private val calculateMaintenanceScheduleUseCase: CalculateMaintenanceScheduleUseCase,
    private val getVehicleByIdUseCase: GetVehicleByIdUseCase,
    private val getMaintenanceIntervalsUseCase: GetMaintenanceIntervalsUseCase,
    private val filterMaintenancesUseCase: FilterMaintenancesUseCase
) : ViewModel() {

    private val _maintenances =
        MutableStateFlow<List<Maintenance>>(emptyList())

    val maintenances: StateFlow<List<Maintenance>> = _maintenances

    private val _selectedMaintenance =
        MutableStateFlow<Maintenance?>(null)

    val selectedMaintenance: StateFlow<Maintenance?> =
        _selectedMaintenance

    private val _maintenanceSchedules =
        MutableStateFlow<List<MaintenanceSchedule>>(emptyList())

    val maintenanceSchedules: StateFlow<List<MaintenanceSchedule>> =
        _maintenanceSchedules

    private val _maintenanceFilter =
        MutableStateFlow(MaintenanceFilter())

    val maintenanceFilter: StateFlow<MaintenanceFilter> =
        _maintenanceFilter.asStateFlow()

    private val _maintenanceSortOrder =
        MutableStateFlow(MaintenanceSortOrder.DATE_DESC)

    val maintenanceSortOrder: StateFlow<MaintenanceSortOrder> =
        _maintenanceSortOrder.asStateFlow()


    val filteredMaintenances: StateFlow<List<Maintenance>> =
        combine(
            maintenances,
            maintenanceFilter,
            maintenanceSortOrder
        ) { maintenanceList, filter, sortOrder ->

            filterMaintenancesUseCase(
                maintenances = maintenanceList,
                filter = filter,
                sortOrder = sortOrder
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    /**
     * Conserve le Job actif pour éviter plusieurs collecteurs
     * lorsque l'utilisateur revient sur l'écran des entretiens.
     */
    private var maintenancesJob: Job? = null


    /**
     * Identifiant du dernier véhicule chargé.
     *
     * Permet de détecter un changement de véhicule
     * afin de réinitialiser les filtres de l'historique.
     */
    private var currentVehicleId: Long? = null

    /**
     * Charge les entretiens et les intervalles personnalisés
     * d'un véhicule, puis recalcule les échéances.
     */
    fun loadMaintenances(vehicleId: Long) {

        // Réinitialise les filtres uniquement
        // lors d'un changement de véhicule.
        if (currentVehicleId != vehicleId) {
            resetFilters()
            currentVehicleId = vehicleId
        }

        // Annule l'observation précédente.
        maintenancesJob?.cancel()

        _maintenances.value = emptyList()
        _maintenanceSchedules.value = emptyList()

        maintenancesJob = viewModelScope.launch {

            val vehicle = getVehicleByIdUseCase(vehicleId) ?: return@launch

            // Flow des entretiens enregistrés.
            val maintenancesFlow = getMaintenancesByVehicleUseCase(vehicleId)

            // Flow des intervalles personnalisés enregistrés.
            val intervalsFlow = getMaintenanceIntervalsUseCase(vehicleId)

            // Recalcule dès que l'une des deux sources change.
            combine(
                maintenancesFlow,
                intervalsFlow
            ) { maintenanceList, customIntervals ->

                val schedules =
                    calculateMaintenanceScheduleUseCase(
                        vehicle = vehicle,
                        maintenances = maintenanceList,
                        customIntervals = customIntervals
                    )

                maintenanceList to schedules

            }.collect { (maintenanceList, schedules) ->

                _maintenances.value = maintenanceList
                _maintenanceSchedules.value = schedules
            }
        }
    }

    /**
     * Charge un entretien par son identifiant.
     */
    fun loadMaintenance(id: Long) {
        viewModelScope.launch {
            _selectedMaintenance.value =
                getMaintenanceByIdUseCase(id)
        }
    }

    /**
     * Ajoute un entretien.
     */
    fun addMaintenance(maintenance: Maintenance) {
        viewModelScope.launch {
            addMaintenanceUseCase(maintenance)
        }
    }

    /**
     * Modifie un entretien existant.
     */
    fun updateMaintenance(maintenance: Maintenance) {
        viewModelScope.launch {
            updateMaintenanceUseCase(maintenance)
        }
    }

    /**
     * Supprime un entretien.
     */
    fun deleteMaintenance(maintenance: Maintenance) {
        viewModelScope.launch {
            deleteMaintenanceUseCase(maintenance)
        }
    }

    /**
     * Modifie le type d'entretien sélectionné.
     *
     * Une valeur null permet d'afficher tous les types.
     */
    fun updateMaintenanceType(type: MaintenanceType?) {
        _maintenanceFilter.update { currentFilter ->
            currentFilter.copy(type = type)
        }
    }

    /**
     * Modifie la période de filtrage des entretiens.
     *
     * Une borne null indique l'absence de limite.
     */
    fun updateDateRange(
        startDate: Long?,
        endDate: Long?
    ) {
        _maintenanceFilter.update { currentFilter ->
            currentFilter.copy(
                startDate = startDate,
                endDate = endDate
            )
        }
    }

    /**
     * Modifie la fourchette de coûts des entretiens.
     *
     * Les montants sont exprimés en centimes.
     * Une borne null indique l'absence de limite.
     */
    fun updateCostRange(
        minCostCents: Long?,
        maxCostCents: Long?
    ) {
        _maintenanceFilter.update { currentFilter ->
            currentFilter.copy(
                minCostCents = minCostCents,
                maxCostCents = maxCostCents
            )
        }
    }

    /**
     * Modifie le texte de recherche utilisé pour
     * filtrer les entretiens par garage ou notes.
     */
    fun updateSearchQuery(query: String) {
        _maintenanceFilter.update { currentFilter ->
            currentFilter.copy(searchQuery = query)
        }
    }

    /**
     * Modifie l'ordre de tri de l'historique.
     */
    fun updateSortOrder(sortOrder: MaintenanceSortOrder) {
        _maintenanceSortOrder.value = sortOrder
    }

    /**
     * Réinitialise les critères de filtrage
     * et restaure l'ordre de tri par défaut.
     */
    fun resetFilters() {
        _maintenanceFilter.value = MaintenanceFilter()
        _maintenanceSortOrder.value = MaintenanceSortOrder.DATE_DESC
    }
}