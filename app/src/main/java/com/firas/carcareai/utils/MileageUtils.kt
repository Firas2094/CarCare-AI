package com.firas.carcareai.utils

import java.text.NumberFormat
import java.util.Locale

/**
 * Formate un kilométrage avec des séparateurs de milliers.
 *
 * @param mileage Kilométrage à formater.
 * @return Kilométrage formaté sans unité.
 */
fun formatMileage(mileage: Long): String {

    return NumberFormat
        .getIntegerInstance(Locale.FRANCE)
        .format(mileage)
}