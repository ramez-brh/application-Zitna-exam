package com.ramez.zitna.data

/** Une parcelle d'oliviers (un champ, un « jnen »). */
data class Parcelle(
    val id: Long = 0,
    val nom: String,
    val variete: String,
    val arbres: Int,
    val lieu: String,
    val irriguee: Boolean
) {
    /** Estimation de production : ~30 kg par arbre irrigué, ~20 kg en culture sèche. */
    val estimationKg: Double
        get() = arbres * (if (irriguee) 30.0 else 20.0)
}

/** Une journée de cueillette sur une parcelle. */
data class Recolte(
    val id: Long = 0,
    val parcelleId: Long,
    val date: Long,
    val kg: Double,
    val caisses: Int,
    val cueilleurs: Int,
    val salaire: Double,
    val parcelleNom: String = ""
) {
    val cout: Double
        get() = cueilleurs * salaire
}

/** Un passage à l'huilerie (maâsra) : des kilos d'olives deviennent des litres d'huile. */
data class Pressage(
    val id: Long = 0,
    val date: Long,
    val huilerie: String,
    val kgOlives: Double,
    val litres: Double,
    val prixKg: Double
) {
    /** Rendement en % : litres obtenus pour 100 kg d'olives. */
    val rendement: Double
        get() = if (kgOlives > 0) litres / kgOlives * 100 else 0.0
    val cout: Double
        get() = kgOlives * prixKg
}

/** Une sortie d'huile du stock : vente, 3oula de la famille ou don. */
data class Sortie(
    val id: Long = 0,
    val date: Long,
    val type: String,
    val litres: Double,
    val prixLitre: Double,
    val note: String
) {
    val montant: Double
        get() = if (type == VENTE) litres * prixLitre else 0.0

    companion object {
        const val VENTE = "VENTE"
        const val AOULA = "AOULA"
        const val DON = "DON"
    }
}

/** Fiche d'une variété tunisienne (lue depuis assets/varietes.json). */
data class Variete(
    val nom: String,
    val region: String,
    val rendement: String,
    val maturite: String,
    val usage: String,
    val description: String,
    val couleur: String
)

/** Tous les chiffres de la saison, calculés en une fois par la base. */
data class Bilan(
    val kgRecoltes: Double,
    val coutCueillette: Double,
    val kgPresses: Double,
    val litresProduits: Double,
    val coutHuilerie: Double,
    val litresSortis: Double,
    val recettes: Double
) {
    val stock: Double
        get() = (litresProduits - litresSortis).coerceAtLeast(0.0)
    val rendementMoyen: Double
        get() = if (kgPresses > 0) litresProduits / kgPresses * 100 else 0.0
    val depenses: Double
        get() = coutCueillette + coutHuilerie
    val solde: Double
        get() = recettes - depenses
    val kgEnAttente: Double
        get() = (kgRecoltes - kgPresses).coerceAtLeast(0.0)
}
