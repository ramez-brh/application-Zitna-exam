package com.ramez.zitna

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Cartes
import com.ramez.zitna.util.Dates
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Rendement
import com.ramez.zitna.util.Ui
import com.ramez.zitna.vues.AnneauView
import com.ramez.zitna.vues.BarresView
import kotlin.math.abs
import kotlin.math.roundToInt

/** Tableau de bord de la saison : objectif, chiffres clés, graphique, actions rapides. */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private lateinit var db: ZitnaDb
    private lateinit var reglages: Reglages

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Log.d(TAG, "onCreate")
        db = ZitnaDb(this)
        reglages = Reglages(this)
        Ui.navigation(this, Ui.ACCUEIL)

        ouvrir(R.id.btnProfil, ProfilActivity::class.java)
        ouvrir(R.id.actRecolte, RecolteFormActivity::class.java)
        ouvrir(R.id.actPressage, PressageFormActivity::class.java)
        ouvrir(R.id.actSortie, SortieFormActivity::class.java)
        ouvrir(R.id.actSimulateur, SimulateurActivity::class.java)
        ouvrir(R.id.carteVarietes, VarietesActivity::class.java)
        ouvrir(R.id.tvToutVoir, ParcellesActivity::class.java)
        ouvrir(R.id.tuileHuile, HuilerieActivity::class.java)
        ouvrir(R.id.tuileRendement, HuilerieActivity::class.java)
        ouvrir(R.id.tuileStock, StockActivity::class.java)
        ouvrir(R.id.tuileSolde, ProfilActivity::class.java)
    }

    private fun ouvrir(idVue: Int, cible: Class<*>) {
        findViewById<View>(idVue).setOnClickListener { startActivity(Intent(this, cible)) }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume : on recharge les chiffres (ils ont pu changer sur un autre écran)")
        rafraichir()
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    private fun rafraichir() {
        val prenom = reglages.prenom.ifEmpty { "ami" }
        findViewById<TextView>(R.id.tvAvatar).text = Format.initiales(reglages.prenom.ifEmpty { "Zitna" })
        findViewById<TextView>(R.id.tvBonjour).text = "Saha, $prenom"
        findViewById<TextView>(R.id.tvDomaine).text = "${reglages.domaine.ifEmpty { "Mon domaine" }} · Saison ${Dates.saison()}"

        val b = db.bilan()

        // ----- objectif de récolte (anneau animé)
        val objectif = reglages.objectifKg.coerceAtLeast(1).toDouble()
        val progression = (b.kgRecoltes / objectif).toFloat()
        val anneau = findViewById<AnneauView>(R.id.anneau)
        anneau.texte = "${(progression * 100).roundToInt()} %"
        anneau.sousTexte = "de l'objectif"
        anneau.animer(progression)
        findViewById<TextView>(R.id.tvObjectif).text = "${Format.nombre(b.kgRecoltes)} / ${Format.kg(objectif)}"
        findViewById<TextView>(R.id.tvObjectifDetail).text =
            if (b.kgRecoltes >= objectif) "Objectif atteint, mabrouk !" else "Encore ${Format.kg(objectif - b.kgRecoltes)} à cueillir"
        val tvAttente = findViewById<TextView>(R.id.tvAttente)
        tvAttente.visibility = if (b.kgEnAttente > 0) View.VISIBLE else View.GONE
        tvAttente.text = "${Format.kg(b.kgEnAttente)} attendent le moulin"

        // ----- chiffres clés
        findViewById<TextView>(R.id.tvHuile).text = Format.litres(b.litresProduits)
        findViewById<TextView>(R.id.tvRendement).text = if (b.rendementMoyen > 0) Format.pct(b.rendementMoyen) else "—"
        val verdict = Rendement.de(b.rendementMoyen)
        val tvVerdict = findViewById<TextView>(R.id.tvVerdict)
        tvVerdict.text = verdict.libelle
        tvVerdict.setBackgroundResource(verdict.fond)
        tvVerdict.setTextColor(ContextCompat.getColor(this, verdict.couleur))
        findViewById<TextView>(R.id.tvStock).text = Format.litres(b.stock)
        val tvSolde = findViewById<TextView>(R.id.tvSolde)
        tvSolde.text = (if (b.solde >= 0) "+ " else "− ") + Format.dt(abs(b.solde))
        tvSolde.setTextColor(ContextCompat.getColor(this, if (b.solde >= 0) R.color.succes else R.color.danger))

        // ----- graphique des dernières journées
        val jours = db.kgParJour(7)
        findViewById<BarresView>(R.id.barres).definir(jours.map { Pair(Format.jourCourt(it.first), it.second.toFloat()) })
        findViewById<TextView>(R.id.tvTotalJours).text =
            if (jours.isEmpty()) "Pas encore de cueillette" else "${Format.kg(jours.sumOf { it.second })} en ${jours.size} jours"

        // ----- dernières cueillettes
        val conteneur = findViewById<LinearLayout>(R.id.listeRecentes)
        conteneur.removeAllViews()
        val recentes = db.recoltes(limite = 3)
        for (r in recentes) {
            val carte = layoutInflater.inflate(R.layout.item_recolte, conteneur, false)
            Cartes.recolte(carte, r, true)
            carte.setOnClickListener {
                startActivity(Intent(this, ParcelleDetailActivity::class.java).putExtra(ParcelleDetailActivity.EXTRA_ID, r.parcelleId))
            }
            conteneur.addView(carte)
        }
        findViewById<View>(R.id.tvAucuneRecolte).visibility = if (recentes.isEmpty()) View.VISIBLE else View.GONE
    }
}
