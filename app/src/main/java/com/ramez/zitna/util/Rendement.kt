package com.ramez.zitna.util

import com.ramez.zitna.R

/** Verdict sur un rendement d'huilerie (litres pour 100 kg d'olives). */
enum class Rendement(val libelle: String, val conseil: String, val couleur: Int, val fond: Int) {
    EXCELLENT("Excellent", "Olives bien mûres et moulin efficace.", R.color.succes, R.drawable.bg_puce_succes),
    BON("Correct", "Dans la moyenne tunisienne (18 à 22 %).", R.color.or_fonce, R.drawable.bg_puce_or),
    FAIBLE("Faible", "Olives trop vertes, trop d'eau ou moulin à vérifier.", R.color.danger, R.drawable.bg_puce_danger),
    AUCUN("—", "Aucun passage au moulin pour l'instant.", R.color.gris, R.drawable.bg_puce_olive);

    companion object {
        fun de(pourcentage: Double): Rendement = when {
            pourcentage <= 0.0 -> AUCUN
            pourcentage >= 22.0 -> EXCELLENT
            pourcentage >= 18.0 -> BON
            else -> FAIBLE
        }
    }
}
