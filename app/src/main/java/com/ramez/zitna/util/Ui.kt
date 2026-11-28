package com.ramez.zitna.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.ramez.zitna.HuilerieActivity
import com.ramez.zitna.MainActivity
import com.ramez.zitna.ParcellesActivity
import com.ramez.zitna.R
import com.ramez.zitna.StockActivity

/** Petits outils d'interface partagés par tous les écrans. */
object Ui {

    /** En-tête commun (layout entete.xml) : titre, sous-titre, bouton retour. */
    fun entete(a: Activity, titre: String, sousTitre: String? = null, retour: Boolean = true) {
        a.findViewById<TextView>(R.id.tvEnteteTitre).text = titre
        val tvSous = a.findViewById<TextView>(R.id.tvEnteteSousTitre)
        tvSous.text = sousTitre ?: ""
        tvSous.visibility = if (sousTitre.isNullOrEmpty()) View.GONE else View.VISIBLE
        val btn = a.findViewById<ImageButton>(R.id.btnRetour)
        btn.visibility = if (retour) View.VISIBLE else View.GONE
        btn.setOnClickListener { a.finish() }
    }

    /** Couleur d'une variété à partir de son nom de ressource (« v_chemlali »). */
    fun couleurVariete(context: Context, nomCouleur: String?): Int {
        val id = context.resources.getIdentifier(nomCouleur ?: "", "color", context.packageName)
        return ContextCompat.getColor(context, if (id != 0) id else R.color.olive)
    }

    /** Photo réelle d'une variété : « v_chemlali » -> res/drawable-nodpi/var_chemlali.jpg. */
    fun photoVariete(context: Context, nomCouleur: String?): Int {
        val nom = (nomCouleur ?: "").replace("v_", "var_")
        val id = context.resources.getIdentifier(nom, "drawable", context.packageName)
        return if (id != 0) id else R.drawable.amb_oliveraie
    }

    fun teinte(vue: View, couleur: Int) {
        vue.backgroundTintList = ColorStateList.valueOf(couleur)
    }

    // ------------------------------------------------------------ barre de navigation
    const val ACCUEIL = 0
    const val PARCELLES = 1
    const val HUILERIE = 2
    const val STOCK = 3

    /**
     * Barre du bas (layout barre_nav.xml). L'accueil reste toujours au fond de la pile :
     * depuis un autre onglet, on ferme l'écran courant pour ne pas empiler les activités.
     */
    fun navigation(a: Activity, actif: Int) {
        val onglets = listOf(R.id.navAccueil, R.id.navParcelles, R.id.navHuilerie, R.id.navStock)
        val icones = listOf(R.id.ivNavAccueil, R.id.ivNavParcelles, R.id.ivNavHuilerie, R.id.ivNavStock)
        val textes = listOf(R.id.tvNavAccueil, R.id.tvNavParcelles, R.id.tvNavHuilerie, R.id.tvNavStock)
        val cibles = listOf(MainActivity::class.java, ParcellesActivity::class.java, HuilerieActivity::class.java, StockActivity::class.java)

        for (i in onglets.indices) {
            val estActif = i == actif
            val couleur = ContextCompat.getColor(a, if (estActif) R.color.olive else R.color.gris_clair)
            a.findViewById<ImageView>(icones[i]).imageTintList = ColorStateList.valueOf(couleur)
            a.findViewById<TextView>(textes[i]).setTextColor(couleur)
            val icone = a.findViewById<ImageView>(icones[i])
            icone.setBackgroundResource(if (estActif) R.drawable.bg_nav_actif else 0)

            a.findViewById<LinearLayout>(onglets[i]).setOnClickListener {
                if (estActif) return@setOnClickListener
                val intent = Intent(a, cibles[i])
                if (i == ACCUEIL) intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                a.startActivity(intent)
                @Suppress("DEPRECATION")
                a.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                if (actif != ACCUEIL) a.finish()
            }
        }
    }
}
