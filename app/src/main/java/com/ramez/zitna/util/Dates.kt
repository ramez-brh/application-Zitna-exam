package com.ramez.zitna.util

import java.util.Calendar

/** Les dates sont stockées au début du jour (minuit) pour pouvoir regrouper par jour. */
object Dates {

    fun debutJour(millis: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = millis
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun aujourdhui(): Long = debutJour(System.currentTimeMillis())

    fun joursAvant(n: Int): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = aujourdhui()
        c.add(Calendar.DAY_OF_YEAR, -n)
        return c.timeInMillis
    }

    /** « 2026–2027 » : une saison oléicole commence en automne. */
    fun saison(): String {
        val c = Calendar.getInstance()
        val annee = c.get(Calendar.YEAR)
        return if (c.get(Calendar.MONTH) >= Calendar.SEPTEMBER) "$annee–${annee + 1}" else "${annee - 1}–$annee"
    }
}
