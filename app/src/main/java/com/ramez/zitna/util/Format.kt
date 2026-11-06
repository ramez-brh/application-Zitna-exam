package com.ramez.zitna.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/** Mise en forme française des nombres, montants et dates. */
object Format {

    private val fr = Locale.FRANCE

    fun kg(v: Double): String = String.format(fr, "%,.0f kg", v)

    fun litres(v: Double): String = String.format(fr, if (v < 100) "%,.1f L" else "%,.0f L", v)

    /** Montant en dinars : millimes visibles pour les petits montants. */
    fun dt(v: Double): String = String.format(fr, if (abs(v) < 100) "%,.2f DT" else "%,.0f DT", v)

    fun prixUnitaire(v: Double, unite: String): String = String.format(fr, "%.3f DT/%s", v, unite)

    fun pct(v: Double): String = String.format(fr, "%.1f %%", v)

    fun nombre(v: Double): String = String.format(fr, "%,.0f", v)

    fun date(millis: Long): String = SimpleDateFormat("EEE d MMM", fr).format(Date(millis))

    fun dateLongue(millis: Long): String = SimpleDateFormat("EEEE d MMMM yyyy", fr).format(Date(millis))

    fun jourCourt(millis: Long): String = SimpleDateFormat("d/MM", fr).format(Date(millis))

    /** Lit un nombre saisi au clavier : accepte la virgule comme séparateur décimal. */
    fun lire(texte: CharSequence?): Double =
        texte?.toString()?.trim()?.replace(',', '.')?.toDoubleOrNull() ?: 0.0

    /** Valeur à préremplir dans un champ (sans zéros inutiles). */
    fun champ(v: Double): String =
        if (v == Math.floor(v)) v.toLong().toString() else String.format(Locale.US, "%.3f", v).trimEnd('0').trimEnd('.')

    fun initiales(nom: String): String {
        val mots = nom.trim().split(" ").filter { it.isNotEmpty() }
        return when {
            mots.isEmpty() -> "Z"
            mots.size == 1 -> mots[0].take(2).uppercase(fr)
            else -> (mots[0].take(1) + mots[1].take(1)).uppercase(fr)
        }
    }
}
