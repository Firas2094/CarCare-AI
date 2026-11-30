package com.firas.carcareai.domain.usecase.maintenance

import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.core.model.MaintenanceFilter
import com.firas.carcareai.core.model.MaintenanceSortOrder
import com.firas.carcareai.core.model.MaintenanceType
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Before
import org.junit.Test

class FilterMaintenancesUseCaseTest {

    private lateinit var useCase: FilterMaintenancesUseCase
    private lateinit var maintenances: List<Maintenance>

    @Before
    fun setUp() {
        useCase = FilterMaintenancesUseCase()

        maintenances = listOf(
            Maintenance(
                id = 1L,
                vehicleId = 1L,
                type = MaintenanceType.OIL_CHANGE,
                date = 1000L,
                mileage = 100_000,
                costCents = 8_000L,
                garageName = "Norauto",
                notes = "Changement huile moteur"
            ),
            Maintenance(
                id = 2L,
                vehicleId = 1L,
                type = MaintenanceType.BRAKES,
                date = 2000L,
                mileage = 110_000,
                costCents = 25_000L,
                garageName = "Feu Vert",
                notes = "Remplacement des plaquettes"
            ),
            Maintenance(
                id = 3L,
                vehicleId = 1L,
                type = MaintenanceType.TIRES,
                date = 3000L,
                mileage = 120_000,
                costCents = 32_000L,
                garageName = "Norauto"
            ),
            Maintenance(
                id = 4L,
                vehicleId = 1L,
                type = MaintenanceType.OIL_CHANGE,
                date = 4000L,
                mileage = 130_000,
                costCents = 9_500L,
                garageName = "Garage Renault"
            ),
            Maintenance(
                id = 5L,
                vehicleId = 1L,
                type = MaintenanceType.BATTERY,
                date = 5000L,
                mileage = 140_000,
                costCents = null
            ),
            Maintenance(
                id = 6L,
                vehicleId = 1L,
                type = MaintenanceType.OTHER,
                date = 6000L,
                mileage = 150_000,
                costCents = 0L
            )
        )
    }

    /**
     * Vérifie qu'une liste vide retourne
     * également une liste vide.
     */
    @Test
    fun `invoke returns empty list when maintenances are empty`() {
        val result = useCase(emptyList())

        assertTrue(result.isEmpty())
    }

    /**
     * Sans filtre, tous les entretiens sont retournés
     * du plus récent au plus ancien.
     */
    @Test
    fun `invoke returns all maintenances sorted by descending date by default`() {
        val result = useCase(maintenances)

        assertEquals(
            listOf(6L, 5L, 4L, 3L, 2L, 1L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie le filtrage par type d'entretien.
     */
    @Test
    fun `invoke filters maintenances by type`() {
        val filter = MaintenanceFilter(
            type = MaintenanceType.OIL_CHANGE
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(4L, 1L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie que les bornes de dates sont inclusives.
     */
    @Test
    fun `invoke filters maintenances by inclusive date range`() {
        val filter = MaintenanceFilter(
            startDate = 2000L,
            endDate = 4000L
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(4L, 3L, 2L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie que les bornes de coûts sont inclusives.
     */
    @Test
    fun `invoke filters maintenances by inclusive cost range`() {
        val filter = MaintenanceFilter(
            minCostCents = 8_000L,
            maxCostCents = 25_000L
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(4L, 2L, 1L),
            result.map { it.id }
        )
    }


    /**
     * Un coût inconnu ne doit pas être inclus
     * lorsqu'un filtre financier est actif.
     */
    @Test
    fun `invoke excludes unknown costs when cost filter is active`() {
        val filter = MaintenanceFilter(
            minCostCents = 0L
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(6L, 4L, 3L, 2L, 1L),
            result.map { it.id }
        )
    }

    /**
     * Un entretien gratuit possède un coût valide.
     * Il ne doit pas être confondu avec un coût inconnu.
     */
    @Test
    fun `invoke includes zero cost when filtering free maintenances`() {
        val filter = MaintenanceFilter(
            minCostCents = 0L,
            maxCostCents = 0L
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(6L),
            result.map { it.id }
        )
    }

    /**
     * La recherche par garage est insensible à la casse
     * et ignore les espaces autour du texte saisi.
     */
    @Test
    fun `invoke searches garage name ignoring case and surrounding spaces`() {
        val filter = MaintenanceFilter(
            searchQuery = "  nOrAuTo  "
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(3L, 1L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie la recherche dans les notes d'entretien.
     */
    @Test
    fun `invoke searches maintenance notes`() {
        val filter = MaintenanceFilter(
            searchQuery = "PLAQUETTES"
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(2L),
            result.map { it.id }
        )
    }

    /**
     * Une recherche composée uniquement d'espaces
     * ne doit appliquer aucun filtre textuel.
     */
    @Test
    fun `invoke ignores blank search query`() {
        val filter = MaintenanceFilter(
            searchQuery = "   "
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(6L, 5L, 4L, 3L, 2L, 1L),
            result.map { it.id }
        )
    }


    /**
     * Vérifie que tous les critères sont cumulables.
     */
    @Test
    fun `invoke combines multiple filter criteria`() {
        val filter = MaintenanceFilter(
            type = MaintenanceType.OIL_CHANGE,
            startDate = 1000L,
            endDate = 4000L,
            minCostCents = 5_000L,
            maxCostCents = 9_000L,
            searchQuery = "Norauto"
        )

        val result = useCase(maintenances, filter)

        assertEquals(
            listOf(1L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie le comportement lorsqu'aucun entretien
     * ne correspond aux critères.
     */
    @Test
    fun `invoke returns empty list when no maintenance matches`() {
        val filter = MaintenanceFilter(
            type = MaintenanceType.TIMING_BELT
        )

        val result = useCase(maintenances, filter)

        assertTrue(result.isEmpty())
    }

    /**
     * Vérifie le tri du plus ancien au plus récent.
     */
    @Test
    fun `invoke sorts maintenances by ascending date`() {
        val result = useCase(
            maintenances = maintenances.reversed(),
            sortOrder = MaintenanceSortOrder.DATE_ASC
        )

        assertEquals(
            listOf(1L, 2L, 3L, 4L, 5L, 6L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie le tri du moins cher au plus cher.
     * Les coûts inconnus restent à la fin.
     */
    @Test
    fun `invoke sorts by ascending cost with unknown costs last`() {
        val result = useCase(
            maintenances = maintenances,
            sortOrder = MaintenanceSortOrder.COST_ASC
        )

        assertEquals(
            listOf(6L, 1L, 4L, 2L, 3L, 5L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie le tri du plus cher au moins cher.
     * Les coûts inconnus restent à la fin.
     */
    @Test
    fun `invoke sorts by descending cost with unknown costs last`() {
        val result = useCase(
            maintenances = maintenances,
            sortOrder = MaintenanceSortOrder.COST_DESC
        )

        assertEquals(
            listOf(3L, 2L, 4L, 1L, 6L, 5L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie le tri par kilométrage croissant.
     */
    @Test
    fun `invoke sorts maintenances by ascending mileage`() {
        val result = useCase(
            maintenances = maintenances.reversed(),
            sortOrder = MaintenanceSortOrder.MILEAGE_ASC
        )

        assertEquals(
            listOf(1L, 2L, 3L, 4L, 5L, 6L),
            result.map { it.id }
        )
    }

    /**
     * Vérifie le tri par kilométrage décroissant.
     */
    @Test
    fun `invoke sorts maintenances by descending mileage`() {
        val result = useCase(
            maintenances = maintenances,
            sortOrder = MaintenanceSortOrder.MILEAGE_DESC
        )

        assertEquals(
            listOf(6L, 5L, 4L, 3L, 2L, 1L),
            result.map { it.id }
        )
    }

    /**
     * Le filtrage et le tri ne doivent jamais modifier
     * la liste originale utilisée pour les échéances.
     */
    @Test
    fun `invoke does not modify original maintenance list`() {
        val originalList = maintenances.toMutableList()
        val snapshot = originalList.toList()

        useCase(
            maintenances = originalList,
            filter = MaintenanceFilter(
                type = MaintenanceType.OIL_CHANGE
            ),
            sortOrder = MaintenanceSortOrder.COST_DESC
        )

        assertEquals(snapshot, originalList)
    }
}