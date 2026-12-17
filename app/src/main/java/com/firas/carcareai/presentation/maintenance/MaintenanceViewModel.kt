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
import android.util.Log
import com.firas.carcareai.core.model.MaintenanceExportScope
import com.firas.carcareai.domain.usecase.maintenance.BuildMaintenanceReportUseCase
import com.firas.carcareai.pdf.MaintenancePdfExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class MaintenanceViewModel(
    private val getMaintenancesByVehicleUseCase: GetMaintenancesByVehicleUseCase,
    private val getMaintenanceByIdUseCase: GetMaintenanceByIdUseCase,
    private val addMaintenanceUseCase: AddMaintenanceUseCase,
    private val updateMaintenanceUseCase: UpdateMaintenanceUseCase,
    private val deleteMaintenanceUseCase: DeleteMaintenanceUseCase,
    private val calculateMaintenanceScheduleUseCase: CalculateMaintenanceScheduleUseCase,
    private val getVehicleByIdUseCase: GetVehicleByIdUseCase,
    private val getMaintenanceIntervalsUseCase: GetMaintenanceIntervalsUseCase,
    private val filterMaintenancesUseCase: FilterMaintenancesUseCase,
    private val buildMaintenanceReportUseCase: BuildMaintenanceReportUseCase,
    private val maintenancePdfExporter: MaintenancePdfExporter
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

    private val _pdfExportState = MutableStateFlow<MaintenancePdfExportState>(
            MaintenancePdfExportState.Idle)

    val pdfExportState: StateFlow<MaintenancePdfExportState> =
        _pdfExportState.asStateFlow()

    private var pdfExportJob: Job? = null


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

            // Annule l'export associé au véhicule précédent.
            pdfExportJob?.cancel()
            pdfExportJob = null

            // Réinitialise l'état de l'export PDF.
            _pdfExportState.value =
                MaintenancePdfExportState.Idle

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

    /**
     * Génère et exporte un rapport d'entretien au format PDF.
     *
     * Selon le mode sélectionné, le rapport contient
     * l'historique complet ou uniquement les entretiens filtrés.
     *
     * Les échéances sont toujours calculées à partir
     * de l'historique complet du véhicule.
     *
     * @param vehicleId Identifiant du véhicule concerné.
     * @param scope Périmètre des entretiens à exporter.
     */
    fun exportMaintenanceReport(
        vehicleId: Long,
        scope: MaintenanceExportScope
    ) {

        // Empêche plusieurs générations simultanées.
        if (_pdfExportState.value == MaintenancePdfExportState.Loading) {
            return
        }

        // Vérifie que le véhicule correspond à l'écran actuel.
        if (currentVehicleId != vehicleId) {
            return
        }

        // Conserve les critères actifs au moment de l'export.
        val filter = maintenanceFilter.value
        val sortOrder = maintenanceSortOrder.value

        _pdfExportState.value = MaintenancePdfExportState.Loading

        pdfExportJob = viewModelScope.launch {

            try {

                // Récupère les informations actuelles du véhicule.
                val vehicle = checkNotNull(
                    getVehicleByIdUseCase(vehicleId)
                ) {
                    "Véhicule introuvable."
                }

                // Récupère les entretiens et les intervalles personnalisés.
                val (allMaintenances, customIntervals) = combine(
                    getMaintenancesByVehicleUseCase(vehicleId),
                    getMaintenanceIntervalsUseCase(vehicleId)
                ) { maintenances, intervals ->

                    maintenances to intervals

                }.first()

                // Prépare les données métier hors du thread principal.
                val report = withContext(Dispatchers.Default) {

                    // Calcule les échéances depuis l'historique complet.
                    val schedules = calculateMaintenanceScheduleUseCase(
                        vehicle = vehicle,
                        maintenances = allMaintenances,
                        customIntervals = customIntervals
                    )

                    // Sélectionne les entretiens selon le mode d'export.
                    val exportFilter = when (scope) {

                        MaintenanceExportScope.ALL ->
                            MaintenanceFilter()

                        MaintenanceExportScope.FILTERED ->
                            filter
                    }

                    val selectedMaintenances = filterMaintenancesUseCase(
                        maintenances = allMaintenances,
                        filter = exportFilter,
                        sortOrder = sortOrder
                    )

                    // Construit le rapport à partir des données sélectionnées.
                    buildMaintenanceReportUseCase(
                        vehicle = vehicle,
                        maintenances = selectedMaintenances,
                        schedules = schedules
                    )
                }

                // Génère le fichier PDF.
                val file = maintenancePdfExporter.export(report)

                // Informe l'interface de la réussite de l'export.
                _pdfExportState.value = MaintenancePdfExportState.Success(file)

            } catch (exception: CancellationException) {

                // Respecte le mécanisme d'annulation des coroutines.
                throw exception

            } catch (exception: Exception) {

                Log.e(
                    "MaintenanceViewModel",
                    "Erreur pendant l'export du rapport PDF.",
                    exception
                )

                _pdfExportState.value =
                    MaintenancePdfExportState.Error
            }
        }
    }

    /**
     * Réinitialise l'état de l'export PDF après son traitement
     * par l'interface utilisateur.
     *
     * Ne modifie pas l'état lorsqu'une génération est en cours.
     */
    fun resetPdfExportState() {

        if (_pdfExportState.value != MaintenancePdfExportState.Loading) {
            _pdfExportState.value = MaintenancePdfExportState.Idle
        }
    }
}