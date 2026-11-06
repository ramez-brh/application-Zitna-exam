package com.ramez.zitna.data

import android.content.Context

/** Préférences de l'exploitant (SharedPreferences « ZitnaPrefs »). */
class Reglages(context: Context) {

    private val prefs = context.getSharedPreferences("ZitnaPrefs", Context.MODE_PRIVATE)

    var onboardingFait: Boolean
        get() = prefs.getBoolean("ONBOARDING", false)
        set(v) = prefs.edit().putBoolean("ONBOARDING", v).apply()

    var prenom: String
        get() = prefs.getString("PRENOM", "") ?: ""
        set(v) = prefs.edit().putString("PRENOM", v).apply()

    var domaine: String
        get() = prefs.getString("DOMAINE", "") ?: ""
        set(v) = prefs.edit().putString("DOMAINE", v).apply()

    var objectifKg: Int
        get() = prefs.getInt("OBJECTIF_KG", 3000)
        set(v) = prefs.edit().putInt("OBJECTIF_KG", v).apply()

    /** Salaire d'un cueilleur pour une journée (DT). */
    var salaire: Float
        get() = prefs.getFloat("SALAIRE", 35f)
        set(v) = prefs.edit().putFloat("SALAIRE", v).apply()

    /** Prix du pressage à l'huilerie, par kg d'olives (DT). */
    var prixMaasra: Float
        get() = prefs.getFloat("PRIX_MAASRA", 0.2f)
        set(v) = prefs.edit().putFloat("PRIX_MAASRA", v).apply()

    var prixOlive: Float
        get() = prefs.getFloat("PRIX_OLIVE", 1.6f)
        set(v) = prefs.edit().putFloat("PRIX_OLIVE", v).apply()

    var prixHuile: Float
        get() = prefs.getFloat("PRIX_HUILE", 14f)
        set(v) = prefs.edit().putFloat("PRIX_HUILE", v).apply()

    /** Contenance d'une jarre (khabia) ou d'un bidon, en litres. */
    var capaciteJarre: Int
        get() = prefs.getInt("CAPACITE_JARRE", 20)
        set(v) = prefs.edit().putInt("CAPACITE_JARRE", v).apply()

    fun reinitialiser() {
        prefs.edit().clear().apply()
    }
}
