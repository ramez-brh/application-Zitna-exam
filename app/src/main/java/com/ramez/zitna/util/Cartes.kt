package com.ramez.zitna.util

import android.view.View
import android.widget.TextView
import com.ramez.zitna.R
import com.ramez.zitna.data.Recolte

/** Remplit une carte « journée de cueillette » (item_recolte.xml), utilisée sur 2 écrans. */
object Cartes {

    fun recolte(vue: View, r: Recolte, avecParcelle: Boolean) {
        val details = "${r.cueilleurs} cueilleurs · ${r.caisses} caisses"
        vue.findViewById<TextView>(R.id.tvRecolteTitre).text = if (avecParcelle) r.parcelleNom else Format.date(r.date)
        vue.findViewById<TextView>(R.id.tvRecolteDetail).text =
            if (avecParcelle) "${Format.date(r.date)} · $details" else details
        vue.findViewById<TextView>(R.id.tvRecolteKg).text = Format.kg(r.kg)
        vue.findViewById<TextView>(R.id.tvRecolteCout).text = "− ${Format.dt(r.cout)}"
    }
}
