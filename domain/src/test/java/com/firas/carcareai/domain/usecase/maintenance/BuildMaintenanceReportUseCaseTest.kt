package com.firas.carcareai.domain.usecase.maintenance

import com.firas.carcareai.core.model.FuelType
import com.firas.carcareai.core.model.Maintenance
import com.firas.carcareai.core.model.MaintenanceSchedule
import com.firas.carcareai.core.model.MaintenanceStatus
import com.firas.carcareai.core.model.MaintenanceType
import com.firas.carcareai.core.model.Vehicle
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Vérifie la construction du rapport d'entretien
 * et la fiabilité des calculs financiers.
 */
class BuildMaintenanceReportUseCaseTest {

    private lateinit var useCase: BuildMaintenanceReportUseCase

    private val generatedAt = 1_800_000_000_000L

    private val vehicle = Vehicle(
        id = 1L,
        brand = "Volkswagen",
        model = "Polo",
        year = 2018,
        mileage = 95_000,
        fuelType = FuelType.DIESEL,
        licensePlate = "AB-123-CD"
    )

    private val maintenances = listOf(
        Maintenance(
            id = 1L,
            vehicleId = 1L,
            type = MaintenanceType.OIL_CHANGE,
            date = 1000L,
            mileage = 90_000,
            costCents = 8_000L
        ),
        Maintenance(
            id = 2L,
            vehicleId = 1L,
            type = MaintenanceType.BRAKES,
            date = 2000L,
            mileage = 92_000,
            costCents = 24_000L
        ),
        Maintenance(
            id = 3L,
            vehicleId = 1L,
            type = MaintenanceType.BATTERY,
            date = 3000L,
            mileage = 94_000,
            costCents = null
        )
    )

    private val schedules = listOf(
        MaintenanceSchedule(
            type = MaintenanceType.OIL_CHANGE,
            nextMaintenanceMileage = 100_000,
            remainingKm = 5_000,
            status = MaintenanceStatus.OK
        )
    )

    @Before
    fun setUp() {
        useCase = BuildMaintenanceReportUseCase()
    }

    /**
     * Vérifie la construction complète du rapport.
     */
    @Test
    fun `should build maintenance report correctly`() {
        val report = useCase(
            vehicle,
            maintenances,
            schedules,
            generatedAt
        )

        assertEquals(vehicle, report.vehicle)
        assertEquals(maintenances, report.maintenances)
        assertEquals(schedules, report.schedules)
        assertEquals(3, report.totalMaintenanceCount)
        assertEquals(32_000L, report.totalCostCents)
        assertEquals(16_000L, report.averageCostCents)
        assertEquals(generatedAt, report.generatedAt)
    }

    /**
     * Vérifie le calcul du coût total.
     */
    @Test
    fun `should calculate total maintenance cost`() {
        val report = useCase(
            vehicle,
            maintenances,
            schedules
        )

        assertEquals(32_000L, report.totalCostCents)
    }

    /**
     * Vérifie que les coûts non renseignés sont exclus
     * du calcul de la moyenne.
     */
    @Test
    fun `should exclude null costs from average`() {
        val report = useCase(
            vehicle,
            maintenances,
            schedules
        )

        assertEquals(3, report.totalMaintenanceCount)
        assertEquals(16_000L, report.averageCostCents)
    }

    /**
     * Vérifie la génération d'un rapport sans entretien.
     */
    @Test
    fun `should handle empty maintenance history`() {
        val report = useCase(
            vehicle,
            emptyList(),
            schedules
        )

        assertTrue(report.maintenances.isEmpty())
        assertEquals(0, report.totalMaintenanceCount)
        assertEquals(0L, report.totalCostCents)
        assertNull(report.averageCostCents)
        assertEquals(schedules, report.schedules)
    }

    /**
     * Vérifie le comportement lorsque tous les coûts
     * sont non renseignés.
     */
    @Test
    fun `should handle missing maintenance costs`() {
        val records = maintenances.map {
            it.copy(costCents = null)
        }

        val report = useCase(
            vehicle,
            records,
            schedules
        )

        assertEquals(3, report.totalMaintenanceCount)
        assertEquals(0L, report.totalCostCents)
        assertNull(report.averageCostCents)
    }

    /**
     * Vérifie qu'un coût nul en valeur est considéré
     * comme un coût renseigné.
     */
    @Test
    fun `should include zero cost in average`() {
        val records = listOf(
            maintenances[0],
            maintenances[1].copy(costCents = 0L)
        )

        val report = useCase(
            vehicle,
            records,
            schedules
        )

        assertEquals(8_000L, report.totalCostCents)
        assertEquals(4_000L, report.averageCostCents)
    }

    /**
     * Vérifie que les statistiques correspondent uniquement
     * aux entretiens sélectionnés pour l'export.
     */
    @Test
    fun `should calculate statistics from selected maintenances`() {
        val selectedMaintenances = listOf(maintenances[0])

        val report = useCase(
            vehicle,
            selectedMaintenances,
            schedules
        )

        assertEquals(selectedMaintenances, report.maintenances)
        assertEquals(1, report.totalMaintenanceCount)
        assertEquals(8_000L, report.totalCostCents)
        assertEquals(8_000L, report.averageCostCents)
        assertEquals(schedules, report.schedules)
    }

    /**
     * Vérifie que l'ordre des entretiens est conservé.
     */
    @Test
    fun `should preserve maintenance order`() {
        val sortedMaintenances = maintenances.reversed()

        val report = useCase(
            vehicle,
            sortedMaintenances,
            schedules
        )

        assertEquals(sortedMaintenances, report.maintenances)
    }

    /**
     * Vérifie qu'un entretien appartenant à un autre
     * véhicule est refusé.
     */
    @Test(expected = IllegalArgumentException::class)
    fun `should reject maintenance from another vehicle`() {
        val invalidMaintenances = listOf(
            maintenances[0].copy(vehicleId = 2L)
        )

        useCase(
            vehicle,
            invalidMaintenances,
            schedules
        )
    }

    /**
     * Vérifie la protection contre un dépassement
     * de capacité du type Long.
     */
    @Test(expected = ArithmeticException::class)
    fun `should detect total cost overflow`() {
        val records = listOf(
            maintenances[0].copy(costCents = Long.MAX_VALUE),
            maintenances[1].copy(costCents = 1L)
        )

        useCase(
            vehicle,
            records,
            schedules
        )
    }
}