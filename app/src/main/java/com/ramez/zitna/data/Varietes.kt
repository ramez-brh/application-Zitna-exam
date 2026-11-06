package com.ramez.zitna.data

import android.content.Context
import org.json.JSONObject

/** Catalogue des variétés tunisiennes, lu une seule fois depuis assets/varietes.json. */
object Varietes {

    private var cache: List<Variete>? = null

    fun toutes(context: Context): List<Variete> {
        cache?.let { return it }
        val texte = context.assets.open("varietes.json").bufferedReader().use { it.readText() }
        val tableau = JSONObject(texte).getJSONArray("varietes")
        val liste = ArrayList<Variete>()
        for (i in 0 until tableau.length()) {
            val o = tableau.getJSONObject(i)
            liste.add(
                Variete(
                    nom = o.getString("nom"),
                    region = o.getString("region"),
                    rendement = o.getString("rendement"),
                    maturite = o.getString("maturite"),
                    usage = o.getString("usage"),
                    description = o.getString("description"),
                    couleur = o.getString("couleur")
                )
            )
        }
        cache = liste
        return liste
    }

    fun noms(context: Context): List<String> = toutes(context).map { it.nom }

    fun parNom(context: Context, nom: String): Variete? = toutes(context).firstOrNull { it.nom == nom }
}
