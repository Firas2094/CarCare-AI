package com.firas.carcareai.utils

import com.firas.carcareai.core.model.FuelType

/**
 * Retourne le libellé français du type de carburant.
 *
 * @return Libellé français correspondant.
 */
fun FuelType.toFrenchLabel(): String {
    return when (this) {
        FuelType.GASOLINE -> "Essence"
        FuelType.DIESEL -> "Diesel"
        FuelType.HYBRID -> "Hybride"
        FuelType.ELECTRIC -> "Électrique"
        FuelType.LPG -> "GPL"
        FuelType.OTHER -> "Autre"
    }
}